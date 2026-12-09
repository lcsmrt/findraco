# Central Account Design

**Spec**: `.specs/features/central-account/spec.md`
**Status**: Approved 2026-12-08 - user: "bora"

---

## Architecture Overview

Three apps in one monorepo, each an API and a web container. `account` is the OpenID Provider
(Spring Authorization Server, extracted from findraco's `auth`). findraco and Daruma are
**full BFFs**: each API is a confidential OIDC client of `account` and the browser holds only an
HttpOnly session cookie of its own app - no token ever reaches the browser (AD-036). Web and API of
each app share one origin (nginx proxies the API paths), so there is no credentialed CORS. The MCP
endpoints stay stateless resource servers that accept `account`-issued JWTs for their own audience.

```mermaid
flowchart LR
  subgraph Browser
    FW[findraco-web]
    DW[daruma-web]
    AW[account-web]
  end
  FW -- __Host- session cookie --> FA[findraco-api BFF]
  DW -- __Host- session cookie --> DA[daruma-api BFF]
  AW -- __Host- session cookie --> AA[account-api OP]
  FA -- code, refresh, back-channel logout --> AA
  DA -- code, refresh, back-channel logout --> AA
  Claude[Claude connector] -- OAuth CIMD --> AA
  Claude -- Bearer aud=findraco --> FA
  Claude -- Bearer aud=daruma --> DA
  AA --- ADB[(account DB)]
  FA --- FDB[(findraco DB)]
  DA --- DDB[(daruma DB)]
```

First sign-in, then the silent second app:

```mermaid
sequenceDiagram
  participant B as Browser
  participant F as findraco-api
  participant A as account
  participant D as daruma-api
  B->>F: GET /api/findraco/sign-in?return=/plans
  F->>A: health probe (cached 10 s)
  F-->>B: 302 account /oauth2/authorize (PKCE, state, nonce)
  B->>A: authorize - no account session
  A-->>B: sign-in page "to continue to findraco"
  B->>A: credentials (+CSRF)
  A-->>B: 302 F /login/oauth2/code/account?code
  B->>F: callback
  F->>A: token (code, verifier, client secret)
  A-->>F: id_token (sid), access, refresh
  F->>F: upsert local user, open session, store tokens + sid
  F-->>B: 302 /plans, Set-Cookie __Host-session
  B->>D: GET /api/daruma/sign-in
  D-->>B: 302 account /oauth2/authorize
  B->>A: authorize - account session live
  A-->>B: 302 D callback?code (no prompt)
  B->>D: callback, session opened
```

Sign-out (ACCT-14, ACCT-15), like Google: the app's "Sign out" ends its own session and sends the
browser to `account`'s RP-initiated logout; `account` ends that browser's account session, sends an
OIDC back-channel logout (logout token with `sid`) to every app holding a session from it, and
shows its signed-out page.

## Repository layout

```
account/api   account/web       (new)
findraco/api  findraco/web      (from backend/ minus com.lcs.daruma, and frontend/)
daruma/api    daruma/web        (com.lcs.daruma + db/daruma out of backend/, and daruma-web/)
libs/bff-session                (Java: OIDC client + server session + back-channel logout)
pom.xml                         (parent: Spotless, Error Prone, enforcer, -Xlint, versions)
deploy/<app>/compose.yml        (one Portainer stack per app)
```

Every app keeps its own `openapi.json`, Flyway history, ArchUnit test, Dockerfile and CI job.
`ArchitectureTest` in each API forbids imports of another app's root package (ACCT-24). Docker
builds take the repo root as context. CI's change filter maps `libs/**` and the root `pom.xml` to
both findraco and daruma, and each app deploys by redeploying only its own stack (ACCT-10).

---

## Code Reuse Analysis

| Existing | Location | Becomes |
| -------- | -------- | ------- |
| Authorization server, CIMD client repository, per-resource audiences, replay-revoking authorization service, signing key | `findraco/auth/config/AuthorizationServerConfig`, `auth/service/Cimd*`, `ReplayRevoking*`, `OAuthSigningKeyConfig` | Move to `account/api`. Replay revocation stays for public clients (Claude) only. |
| Login, rate-limited login provider, password reset, e-mail | `AuthenticationService`, `OAuthLoginAuthenticationProvider`, `PasswordResetService`, `EmailService` | Move to `account/api`. |
| Sign-up | `user/service/UserService.register`, `CreateUserRequest` | Move to `account/api` (ACCT-11). |
| Login, forgot and reset pages | `frontend` auth feature | Move to `account/web`. |
| Daruma's resource-server chain and `PlayerRef(issuer, subject)` | `daruma/shared/security` | Stays for `/mcp`; the session chain serves `/api`. |
| findraco's `users` table and `User` entity | `user/` | Stays as the local profile; password column dropped in phase 2. |
| Sessions table, refresh rotation, `SessionAudience`, Daruma session route | `UserSession`, `SessionService`, `DarumaSessionService`, `AccountSessionController` | Unused after the switch; dropped in phase 2. |

---

## Components

### account-api

- **Purpose**: the OpenID Provider and the account pages' API.
- **Location**: `account/api`, package `com.lcs.account`.
- **Interfaces**: OIDC discovery, `/oauth2/authorize`, `/oauth2/token`, `/oauth2/revoke`,
  `/oauth2/jwks`, `/connect/logout` (RP-initiated); `POST /api/account/sign-in`, `/sign-up`,
  `/forgot-password`, `/reset-password`, `/password`, `/sign-out`; `GET /api/account/me`,
  `GET /api/account/client?client_id` (display name for "to continue to X").
- **Clients**: `findraco` and `daruma` from config - confidential, `client_secret_basic`, exact
  redirect URIs and post-logout URIs, PKCE, no consent screen, **refresh tokens reused (not
  rotated)**, refresh TTL 30 days, access TTL 15 minutes, back-channel logout URI. Claude through
  CIMD with consent and rotation + replay revocation, as today.
- **Session**: Spring Session JDBC, cookie `__Host-ASESSION` (HttpOnly, Secure, SameSite=Lax),
  30-day sliding; CSRF on every state-changing route including sign-in; `frame-ancestors 'none'`.
- **Back-channel logout sender**: on sign-out, finds the app authorizations carrying that browser's
  `sid` and POSTs a signed logout token to each client's back-channel URI; a failed POST is retried
  on the next app refresh, which `invalid_grant` ends anyway (authorizations are deleted first).
- **Password change (ACCT-13)**: keeps the current account session; deletes every other account
  session of the user and every `oauth2_authorization` of the user (apps and connectors), sending
  back-channel logouts.
- **Users**: `id` taken from a sequence advanced past the copied ids (`setval` in the cutover).

### libs/bff-session

- **Purpose**: one implementation of "this API is a BFF" for findraco and Daruma.
- **Provides**: `oauth2Login` against `account` with PKCE and static provider endpoints (no
  discovery at startup, so an app starts while `account` is down - ACCT-08/09); resource server with
  a lazily fetched JWKS; JIT hook `LocalUserProvisioner`; Spring Session JDBC with cookie
  `__Host-<APP>SESSION`, 30-day sliding; CSRF token stored in the session and sent to the SPA by
  `GET /api/<app>/session`; `GET /api/<app>/sign-in?return=` (relative path only - rejects `//`,
  `/\`, a scheme or an absolute URL); `POST /api/<app>/sign-out` (ends the session, redirects to
  `account`'s logout); back-channel logout receiver (Spring Security `oidcLogout().backChannel()`).
- **Token refresh**: single-flight per session - one refresh at a time; concurrent requests wait
  for its result. `invalid_grant` ends the session (401); a network failure or 5xx keeps it.
- **Account health**: the sign-in route checks `account`'s health (cached 10 s) and shows the app's
  own "account unavailable" page instead of redirecting to a dead host.
- **Unauthenticated API call**: 401, never a 302; the SPA navigates to the sign-in route.

### findraco-api

- `/api/**` on the BFF session; `@CurrentUser` from the session's local user id; `/mcp` resource
  server with issuer `account` and audience `findraco`; `auth/` and sign-up leave; `user/` keeps
  profile, language and time zone. `LocalUserProvisioner` upserts `users` by `id = sub`.

### daruma-api

- Its own Spring Boot app (`DarumaApplication`), container, database `daruma` and role;
  `/api/**` on the BFF session; `@CurrentPlayer` builds `PlayerRef(accountIssuer, sub)`; `/mcp` with
  issuer `account`. `LocalUserProvisioner` finds or creates the player by `(issuer, subject)`.

### account-web, findraco-web, daruma-web

- **account-web**: sign-in, sign-up, forgot, reset, change password (with the Claude warning,
  ACCT-25), signed-out page; names the calling app and returns to it (ACCT-26); reset ends with
  "return to the app" (ACCT-27). React, i18n en/pt-BR with parity check, neutral look.
- **findraco-web / daruma-web**: drop the login/reset pages, the in-memory token and the refresh
  interceptor; the API client sends cookies and the CSRF header; on 401 the window goes to the
  sign-in route with the current path; "change password" links to `account`; "sign out" posts to
  the app's sign-out. nginx proxies `/login/oauth2/`, `/logout/connect/back-channel/` and the
  sign-in route to the API; the PWA service worker never serves those paths from cache.

---

## Data Models

**account DB** (new database and role): `users(id, email, name, password_hash, created_at)` with
findraco's ids; `password_reset_tokens`; `oauth2_authorization`, `oauth2_authorization_consent`;
`spring_session*`.

**findraco DB**: `users` keeps its columns until phase 2, then loses `password_hash`;
`user_sessions` and the OAuth tables dropped in phase 2; `spring_session*` added.

**daruma DB** (new database and role): the `daruma` schema restored from findraco's database;
`players.issuer` rewritten to the configured account issuer by the cutover script, not a Flyway
migration with a fixed URL; `spring_session*` added.

## Cutover - expand, then contract

Each step deploys on its own and rolls back by redeploying the previous images; nothing is dropped
before phase 2.

| Step | Change | Rollback |
| ---- | ------ | -------- |
| 0 | Manual `pg_dump` of the whole cluster, restore tested on a scratch database. | - |
| 1 | Move `backend/` to `findraco/api`, `frontend/` to `findraco/web`, `daruma-web/` to `daruma/web`; no behaviour change. | Previous image. |
| 2 | Daruma becomes its own process, still on findraco's current auth and the `daruma` schema. | Previous images. |
| 3 | `account` deployed, unused. | Remove its stack. |
| 4 | Freeze: stop findraco-api and daruma-api. Script copies `users` to `account` (counts and password hashes compared), advances the sequence, dumps the `daruma` schema into the `daruma` database (row counts compared), rewrites `players.issuer`. Deploy findraco and Daruma on the BFF. Reconnect the connectors. | Redeploy step-3 images: findraco's old tables and the `daruma` schema are untouched. |
| 5 (phase 2, days later) | Migrations drop `password_hash`, `user_sessions`, the OAuth tables from findraco and the `daruma` schema from findraco's database. | Restore from step 0's dump. |

The script of step 4 is versioned and rehearsed against a copy of production before the real run.
`players.subject` today is findraco's user id as a string (`DarumaAccessTokens` sets
`subject(String.valueOf(userId))`), and `sub` at `account` is the same id, so ownership holds
(ACCT-22).

---

## Error Handling Strategy

| Scenario | Handling | User sees |
| -------- | -------- | --------- |
| No app session | 401 from the API | Window goes to sign-in, then back to the page |
| `return` not a relative path | Refused, falls back to the app's home | App home |
| Redirect or post-logout URI not registered | `account` refuses, no redirect | Account error page (ACCT-05) |
| `account` down at sign-in | Health probe fails | App's "account unavailable, try again" page |
| `account` down during a session | Refresh gets no answer | Nothing; the session continues |
| Grant revoked (password change, sign-out elsewhere) | Back-channel logout, or `invalid_grant` on refresh | Sent to sign-in |
| Concurrent requests at expiry | Single-flight refresh | Nothing |
| Wrong credentials / rate limit | Same problems as today | Same copy as today (ACCT-04) |
| CSRF token missing | 403 | Generic error; SPA always sends it |

---

## Verification

Besides the unit and IT table: one end-to-end suite in CI starts `account` and one app with a
Postgres and drives a browser through: first sign-in, silent second sign-in, concurrent requests
across the 15-minute expiry, sign-out reaching the other app, password change, `account` stopped
while signed in and at sign-in. Per-app ITs use a helper that opens a session directly; the
end-to-end suite covers what that helper skips (redirect URIs, cookies, CSRF, refresh).

**iPhone spike - passed (2026-12-08).** A throwaway app on `sso-teste.lcsmrt.com` and a fake
account on `account.lcsmrt.com`, installed as a PWA on Lucas's iPhone: signing in from the PWA went
through the account and came back signed in inside the PWA; with the account session created in
Safari, the PWA signed in silently ("uma leve piscadinha"), so the PWA shares Safari's cookies on his
iOS. Repeated several times, same result. The first attempt on `daruma.lcsmrt.com/spike` never
reached the server: Daruma's service worker answered the navigation - the denylist in daruma-web is
required, not optional.

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| ------- | -------- | ------ | ---------- |
| iOS PWA may not share cookies with Safari or return from the redirect | Daruma PWA | One sign-in fails on the daily app | Spike passed on Lucas's iPhone; the end-to-end suite runs in WebKit too. |
| Concurrent refresh read as replay | `ReplayRevokingAuthorizationService` | Random sign-outs | Reused refresh tokens for confidential clients + single-flight refresh. |
| Sibling subdomains can plant cookies on `.lcsmrt.com` | all apps | CSRF double-submit bypass, session fixation | `__Host-` cookies; CSRF token in the session. |
| Startup depends on `account` | `issuer-uri` discovery | ACCT-08/09 broken on restart | Static endpoints, lazy JWKS. |
| Spring AS refresh TTL defaults to 60 min | `account` client settings | 30-day session dies in an hour | Explicit TTLs per client. |
| Copied ids collide with new sign-ups | `account` users sequence | Sign-up fails | `setval` in the cutover script, checked. |
| Every findraco and Daruma IT authenticates with bearer | test helpers | Mass breakage | Session helper swapped in one task before the chain changes. |
| Cutover is destructive | migrations | No way back | Expand/contract table above, dump in step 0. |
| `/mcp` JWT outlives a password change | resource servers | Up to the access TTL | Accepted; 15 minutes stated. |
| Path move breaks CI, Docker, docs, skills | repo-wide | Broken builds | Step 1 alone, with the gate. |
| Service worker caches the callback | daruma-web `sw.js` | Sign-in loops | Denylist the auth paths. |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Browser session | Full BFF, server session per app (AD-036) | User choice; no token in the browser. |
| Sign-out | Signs out of the browser's account session and every app from it (RP-initiated + back-channel logout) | User: "Sai de tudo, igual Google". |
| Session store | Spring Session JDBC per app | Survives restarts, deletable per user. |
| Refresh for first-party clients | Reused, single-flight | Rotation buys nothing for a confidential client (RFC 9700 4.14.2) and breaks concurrency. |
| Users | `account` owns identity; apps keep a local row by `sub` (AD-037) | findraco needs names and e-mails in ~40 classes. |
| Daruma data | Own database (AD-038) | User choice; VPS rule. |
| Deploy | One Portainer stack per app | ACCT-10. |
| Shared Java | `libs/bff-session` only | Two real consumers. |
