# Central Account Specification

**Approved**: 2026-12-08 - user: "bora" (re-approval after the council review and the iPhone spike; first approval: "Bora, ta ok. Mas vamos manter em ingles. Seria account no caso...")

## Problem Statement

findraco hosts the only login, the user table and the OAuth authorization server, and Daruma runs
inside the same Java process (`findraco-api`). A findraco deploy or crash takes Daruma's API and every
login down with it, and each new app would need its own login wiring. Lucas wants one account that
opens every app, like a Google account opens Drive, Docs and Sheets (Roadmap A1, decided 2026-12-08).

## Goals

- [ ] One sign-in at the central account opens findraco and Daruma with no second password prompt.
- [ ] findraco, Daruma and the account service run as separate processes: stopping one leaves the
      other two serving requests.
- [ ] A new app joins by being registered as a client of the account service, with no login code of
      its own.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Separate git repositories | Decided 2026-12-08: one monorepo with three apps (account, daruma, findraco). |
| Off-the-shelf identity provider (Keycloak, Authentik, managed IdP) | Decided 2026-12-08: our own service extracted from findraco's auth. |
| Listing signed-in apps and Claude connectors with per-item revoke | User chose the minimal account page for v1. |
| Profile data (name, avatar) at the account | Each app keeps its own profile. |
| Migrating live sessions and connector grants | User chose: everyone signs in again once and reconnects the connectors once. |
| Two-factor auth, social login (Google sign-in) | Not requested. |
| Moving kaos (or other apps) onto the account | Separate feature; this one ships the mechanism with findraco and Daruma. |
| Account deletion | Not in the v1 account page; Daruma's own data export/deletion stays as is. |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Login in each app | The app redirects to the account; a live account session returns the user signed in without a prompt. Supersedes DARUMA-04 (Daruma's own login form). | User: "Redireciona p/ a conta". | y |
| Sign-out in an app | Signs out of everything in that browser, like Google: the account session and every app session tied to it end. Supersedes the first answer ("Sai só daquele app"), which rested on a wrong claim about Google. | User (council review): "Sai de tudo, igual Google". | y |
| Password change | Like other systems: the browser where it is changed stays signed in; every other account session, app session and connector grant ends; a warning says it disconnects Claude. | User: "Faz igual outros sistemas" (delegated). | y - user delegated |
| Daruma's database | Moves from the `daruma` schema in findraco's database to its own `daruma` database and role, during the cutover (VPS rule: one database per app). | User: "Banco próprio agora". | y |
| iPhone PWA | Daruma is installed as a PWA on iOS, where the PWA may not share cookies with Safari; a spike on the device settles ACCT-03 for the PWA before the tasks. | User: "iPhone (iOS)". | y |
| Session lost mid-form | Not handled beyond today's behaviour: 30-day sliding sessions make a 401 mid-form rare. | Council (UX) raised it; keeps scope. | n |
| Account page v1 | Sign in, create account, forgot password, reset password, change password, sign out everywhere. | User: "Mínimo". | y |
| Cutover | Accounts and passwords carry over; every existing app session and every Claude connector grant ends once; users sign in again and reconnect the connectors once. | User: "Entrar e reconectar 1x". | y |
| Account host and naming | `account.lcsmrt.com`; the app, its package and container are named `account`, in English. | User: "vamos manter em ingles. Seria account no caso, pois pensa que vou colocar em portfolio". | y |
| Account page language | pt-BR and en through the same i18n setup as findraco (en source, pt-BR, parity check). | Follows AD-024 so copy rules stay uniform. | y - user: "De resto pode seguir" |
| Account page look | Neutral, built on findraco's design-system primitives; no app branding. | It belongs to no single app. | y - user: "De resto pode seguir" |
| Sign-up rules | Unchanged from findraco today (same validation, e-mail rules, rate limit). | The feature moves sign-up, it does not redesign it. | y - user: "De resto pode seguir" |
| Session lengths | Unchanged: 15-minute access tokens, 30-day sliding sessions (STATE: sessions decision), for the account session and each app session. | Keeps the behaviour users know. | y - user: "De resto pode seguir" |
| Where users live | The account owns credentials and the canonical id, e-mail and name; each app keeps a local profile row keyed by the account id, updated at each sign-in (AD-037). | One owner for identity. | y - user: "De resto pode seguir" |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: One sign-in opens every app ⭐ MVP

**User Story**: As a user, I want to sign in once at the account so that findraco and Daruma open
already signed in.

**Why P1**: It is the point of the feature.

**Acceptance Criteria**:

1. WHEN a user with no app session opens findraco or Daruma THEN the app SHALL redirect to the
   account's sign-in page.
2. WHEN the user signs in at the account THEN the account SHALL return them to the app and page
   they started from, signed in.
3. WHILE the account session is live, WHEN the user opens another app with no session THEN that app
   SHALL sign them in with no password prompt.
4. IF the credentials are wrong THEN the account SHALL show the same error findraco shows today and
   SHALL NOT reveal whether the e-mail exists.
5. IF a return address is not a registered app address THEN the account SHALL refuse the request
   and SHALL NOT redirect there.
6. The apps SHALL hold no password and no sign-in form of their own.

**Independent Test**: Sign in at findraco, then open Daruma in the same browser: it opens signed in.

---

### P1: Separate processes ⭐ MVP

**User Story**: As the operator, I want each app in its own process so that one app's failure or
deploy does not take the others down.

**Why P1**: The runtime coupling is the other half of the problem.

**Acceptance Criteria**:

1. The monorepo SHALL hold three deployable apps - account, findraco, daruma - each with its own
   container, CI job and deploy step.
2. WHILE the findraco API is stopped, Daruma SHALL keep serving its API and its MCP endpoint to an
   already signed-in user.
3. WHILE findraco or Daruma is stopped, the account SHALL keep signing users in to the other app.
4. WHEN a push changes only one app THEN CI SHALL build, test and deploy only that app.
5. Daruma's code SHALL import nothing from findraco or account, and findraco's nothing from Daruma
   (architecture test).

**Independent Test**: Stop `findraco-api`; Daruma's week view and `ver_semana` over MCP still answer.

---

### P1: Account page ⭐ MVP

**User Story**: As a user, I want one place to create my account and manage my password.

**Acceptance Criteria**:

1. WHEN a visitor uses "create account" at the account THEN the account SHALL register them with
   findraco's current sign-up rules and sign them in.
2. WHEN a user uses "forgot password" THEN the account SHALL send the reset e-mail findraco sends
   today, with its link pointing to the account.
3. WHEN a user changes their password THEN the account SHALL keep the current browser's account
   session and SHALL end every other account session, every app session and every connector grant
   of that user.
4. WHEN a user uses "sign out" on the account page THEN the account SHALL end that browser's account
   session and every app session opened from it.
5. WHEN a user signs out inside findraco or Daruma THEN the app SHALL send them to the account's
   sign-out, which SHALL end that browser's account session and every app session opened from it,
   and SHALL show the account's signed-out page.
6. The apps SHALL link to the account page for password changes instead of offering their own.
7. WHEN a user is about to change their password THEN the account SHALL warn that it disconnects
   Claude's connectors before confirming.
8. WHEN a user reaches the account from an app THEN the sign-in, create-account and change-password
   pages SHALL name that app ("to continue to Daruma") and SHALL return the user to it when done.
9. WHEN a password reset completes from an e-mail link THEN the account SHALL show a page telling the
   user to return to the app, signed in at the account.

**Independent Test**: Change the password at the account; findraco and Daruma ask to sign in again.

---

### P1: Claude connectors through the account ⭐ MVP

**User Story**: As a user, I want the findraco and Daruma connectors in Claude to keep working,
authorised by the account.

**Acceptance Criteria**:

1. WHEN Claude connects to findraco's or Daruma's MCP endpoint THEN the endpoint SHALL point it to
   the account as authorization server (protected-resource metadata).
2. The account SHALL keep today's connector rules: client registration only through allowlisted
   Client ID Metadata Documents, no Dynamic Client Registration, per-resource audiences and scopes.
3. IF a token's audience is the other app THEN the MCP endpoint SHALL reject it with 401.
4. WHEN the user approves a connector at the account THEN the connector SHALL reach that app's MCP
   tools with the same scopes as today.

**Independent Test**: Reconnect the Daruma connector in Claude; `ver_semana` answers.

---

### P1: Cutover

**User Story**: As a user, I want my existing account and data to work after the change.

**Acceptance Criteria**:

1. WHEN the account goes live THEN every existing user SHALL sign in with their current e-mail and
   password.
2. WHEN the account goes live THEN every findraco plan and Daruma record SHALL belong to the same
   user as before.
3. WHEN the account goes live THEN every pre-existing app session and connector grant SHALL be
   invalid, and the apps SHALL send the user to sign in.

---

## Edge Cases

- IF the account is down THEN an app with a live session SHALL keep serving it, and an app needing
  a sign-in SHALL show its own "account unavailable, try again" page before redirecting, instead of
  a proxy error.
- WHILE Daruma runs as an installed PWA on iOS, WHEN the user signs in THEN the PWA SHALL end signed
  in (ACCT-03 on the device).
- IF the user cancels the sign-in at the account THEN the account SHALL stay on its sign-in page with
  no app session created.
- IF a refresh token from one app is presented by another THEN the account SHALL refuse it.
- WHEN sign-in attempts exceed today's rate limit THEN the account SHALL answer 429 as findraco does
  today.

## Implicit-requirement sweep

| Dimension | Resolution |
| --------- | ---------- |
| Input validation & bounds | Unchanged sign-up/sign-in rules (ACCT-11). |
| Failure / partial-failure | Account down (edge case); app down (ACCT-08, ACCT-09). |
| Idempotency / retry | Refresh rotation and replay revocation kept as today (STATE: sessions). |
| Auth boundaries & rate limits | Return-address allowlist (ACCT-05), audiences (ACCT-19), rate limits kept. |
| Concurrency / ordering | N/A because rotation semantics are carried over unchanged. |
| Data lifecycle / expiry | Session lengths kept; cutover ends old sessions (ACCT-23). |
| Observability | Each app logs as today; the account logs sign-in failures as findraco does. |
| External-dependency failure | Account unavailable page (edge case). |
| State-transition integrity | Password change ends sessions and grants (ACCT-13). |

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| ACCT-01 | P1: One sign-in - redirect | Design | Pending |
| ACCT-02 | P1: One sign-in - return to origin | Design | Pending |
| ACCT-03 | P1: One sign-in - silent second app | Design | Pending |
| ACCT-04 | P1: One sign-in - wrong credentials | Design | Pending |
| ACCT-05 | P1: One sign-in - return allowlist | Design | Pending |
| ACCT-06 | P1: One sign-in - no app login | Design | Pending |
| ACCT-07 | P1: Processes - three apps | Design | Pending |
| ACCT-08 | P1: Processes - Daruma without findraco | Design | Pending |
| ACCT-09 | P1: Processes - account without an app | Design | Pending |
| ACCT-10 | P1: Processes - CI per app | Design | Pending |
| ACCT-11 | P1: Account page - create account | Design | Pending |
| ACCT-12 | P1: Account page - forgot password | Design | Pending |
| ACCT-13 | P1: Account page - password change ends sessions | Design | Pending |
| ACCT-14 | P1: Account page - sign out everywhere | Design | Pending |
| ACCT-15 | P1: Account page - app sign-out signs out of everything | Design | Pending |
| ACCT-16 | P1: Account page - apps link to account | Design | Pending |
| ACCT-17 | P1: Connectors - metadata points to account | Design | Pending |
| ACCT-18 | P1: Connectors - CIMD rules kept | Design | Pending |
| ACCT-19 | P1: Connectors - audience isolation | Design | Pending |
| ACCT-20 | P1: Connectors - same scopes | Design | Pending |
| ACCT-21 | P1: Cutover - credentials kept | Design | Pending |
| ACCT-22 | P1: Cutover - data ownership kept | Design | Pending |
| ACCT-23 | P1: Cutover - old sessions invalid | Design | Pending |
| ACCT-24 | P1: Processes - no cross imports | Design | Pending |
| ACCT-25 | P1: Account page - password-change warning | Design | Pending |
| ACCT-26 | P1: Account page - names and returns to the app | Design | Pending |
| ACCT-27 | P1: Account page - reset ends with return message | Design | Pending |

**Coverage:** 27 total, 0 mapped to tasks.

## Sources

- `.specs/daruma/ROADMAP.md` A1 - the decision and its layout.
- `.specs/STATE.md` - sessions, CIMD authorization server, per-resource audiences, Daruma inside the
  deployable (the decisions this feature supersedes or carries over).

## Success Criteria

- [ ] Signing in once opens both apps in the same browser.
- [ ] `docker stop findraco-api` leaves Daruma and the account working.
- [ ] Both Claude connectors work after one reconnection.
