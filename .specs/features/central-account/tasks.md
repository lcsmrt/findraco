# Central Account Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/central-account/spec.md` (approved 2026-12-08)
**Design**: `.specs/features/central-account/design.md` (approved 2026-12-08)
**Status**: Approved
**Approved**: 2026-12-08 - user: "Sim fi vai agora ate o deploy"
**Build**: ./scripts/build-gate.sh
**Run account-web**: cd account/web && pnpm exec vitest run --project=unit --reporter=verbose
**Run findraco-web**: cd findraco/web && pnpm exec vitest run --project=unit --reporter=verbose
**Run daruma-web**: cd daruma/web && pnpm exec vitest run --project=unit --reporter=verbose

**Proofs:**

- Backend proofs are lone Maven commands selecting one test method in the exact
  `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, run from the app's `api` directory with its
  `./mvnw` (each `<app>/api` can run the wrapper after T1/T2).
- End-to-end proofs are lone Playwright commands in `e2e/` with `-g "<test name>"`; the suite starts
  its own stack (T19) and exits non-zero when the filter selects nothing (`--pass-with-no-tests` off).
- A worker that renames a test, or finds the reporter prints another shape, updates its check in the
  same commit.

**Constraints:**

- Machine limits: 7.5 GB RAM. One test runner at a time (Maven, Vitest, Playwright).
- Never push, never deploy, never touch the VPS. The cutover (design table, steps 0-4) runs only on the
  user's explicit go-ahead, step by step.
- Phase-2 contract drops (design step 5) are **not** in this feature: they ship days after the cutover
  (Roadmap A2).
- No `@SuppressWarnings`, `eslint-disable` or `@ts-*` bypass (CLAUDE.md).

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, the matrices of `daruma-forca-progressao` and `daruma-treino-registro`. Lean testing (user preference): only behaviour that would really break, no duplicated coverage.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure logic (return-path validation, refresh outcome classification) | unit (`*Test`, no Spring) | Every branch the Checks assign | `<app>/api/src/test/java/**/*Test.java`, `libs/bff-session/src/test/java/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Endpoints, OAuth/OIDC flows, security chains, migrations | integration (`*IT`, Testcontainers Postgres, fakes at external boundaries) | One IT per rule the Checks assign; status and problem `type` | `<app>/api/src/test/java/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Architecture | ArchUnit (existing pattern) | Cross-app imports forbidden | `<app>/api/.../ArchitectureTest.java` | `./mvnw -B -q test -Dtest='ArchitectureTest'` |
| Contract snapshot | integration (existing) | Regenerated in every task that changes a contract | `OpenApiSnapshotIT`, `DarumaOpenApiSnapshotIT` | `-Dopenapi.update=true` |
| Web business rules (`features/*/utils/`) | unit | The Checks' criteria | `<app>/web/src/**/*.test.ts` | Run `<app>-web` |
| Web containers (pages) | flow (MSW only, no `vi.mock` of our modules) | The page's decisions the Checks assign | `<app>/web/src/**/*Page.test.tsx` | Run `<app>-web` |
| Web presentational components | story per state (a11y error mode) | States the Checks name | `<app>/web/src/**/*.stories.tsx` | `pnpm exec vitest run --project=storybook` |
| Cross-app flows (redirects, cookies, CSRF, refresh, logout) | end-to-end (Playwright, Chromium + WebKit, real stack) | Every flow in the design's Verification section | `e2e/tests/*.spec.ts` | `cd e2e && pnpm exec playwright test -g "<name>"` |
| Cutover script | integration (script against a seeded Postgres) | Copy, counts, hashes, sequence, issuer rewrite | `deploy/cutover/test/*` | `cd deploy/cutover && ./test.sh` |
| Moves, Docker, compose, CI, docs, copy, versions | none | Build gate | - | Build |

## Gate Check Commands

> Gate policy (user): per task, only the tests of the files it touched (quick). The whole suite of the touched apps runs once, at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd <app>/api && ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; web: `cd <app>/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | `./mvnw -B verify` for the touched APIs, `pnpm lint && pnpm build && pnpm test` for the touched webs; phase 8 adds `cd e2e && pnpm exec playwright test` |

---

## Execution Plan

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1, 2 | T1-T5 | Sonnet | Mechanical moves and the Daruma process split |
| B2 | 3, 4 | T6-T12 | Opus | The OpenID Provider and its pages: security core |
| B3 | 5, 6 | T13-T17 | Opus | The BFF library and findraco's switch |
| B4 | 7, 8 | T18-T22 | Opus | Daruma's switch, end-to-end suite, cutover script |
| Verifier | - | after T22 | Opus | Author ≠ verifier |

### Phase 1: Layout

**Tier**: mechanical

```
T1 → T2
```

### Phase 2: Daruma as its own process

**Tier**: mechanical

```
T3 → T4 → T5
```

### Phase 3: Account API

**Tier**: core

```
T6 → T7 → T8 → T9
```

### Phase 4: Account web and deploy

**Tier**: core

```
T10 → T11 → T12
```

### Phase 5: BFF library

**Tier**: core

```
T13
```

### Phase 6: findraco on the account

**Tier**: core

```
T14 → T15 → T16 → T17
```

### Phase 7: Daruma on the account

**Tier**: core

```
T18 → T19
```

### Phase 8: End to end and cutover

**Tier**: core

```
T20 → T21 → T22
```

---

## Task Breakdown

### T1: Move the apps into `<app>/api` and `<app>/web`

**What**: `git mv backend findraco/api`, `frontend findraco/web`, `daruma-web daruma/web`; update every path reference (pnpm workspace, Dockerfiles, `docker-compose.yml`, `.github/workflows/ci.yml`, `CLAUDE.md`, `AGENTS.md`, `DEPLOY.md`, `.specs/codebase/*`, `.claude/skills/*`); no behaviour change.
**Where**: repository layout (mechanical, repo-wide)
**Depends on**: None
**Requirement**: ACCT-07

**Done when**:

- [x] `git grep -n "backend/\|frontend/\|daruma-web/"` finds only history or prose that names the old layout on purpose
- [x] Build passes and the existing suites pass from the new paths

**Tests**: none
**Gate**: quick
**Commit**: `refactor: move apps into <app>/api and <app>/web`

---

### T2: Parent `pom.xml` with the shared build standard

**What**: Root `pom.xml` (packaging `pom`) owning Spotless, Error Prone, enforcer, `-Xlint:all` + `failOnWarning`, failsafe and dependency versions; `findraco/api` inherits it; the Maven wrapper runs from the root and from each `<app>/api`.
**Where**: `pom.xml`, `findraco/api/pom.xml`
**Depends on**: T1
**Requirement**: ACCT-07

**Done when**:

- [x] `./mvnw -B verify` at the root runs findraco's full suite green
- [x] `findraco/api/pom.xml` declares no plugin the parent already configures

**Tests**: none
**Gate**: build
**Commit**: `build: parent pom with the shared build standard`

---

### T3: `daruma/api` as its own Spring Boot app

**What**: Move `com.lcs.daruma`, `db/daruma` and Daruma's tests into `daruma/api` with `DarumaApplication`; findraco's `scanBasePackages` drops Daruma; Daruma still validates tokens issued by findraco's current authorization server (issuer and JWKS from config) and keeps the `daruma` schema.
**Where**: `daruma/api` (new module), `findraco/api` (Daruma removed)
**Depends on**: None (previous phase complete)
**Reuses**: `DarumaJwtDecoders`, `AbstractDarumaIT`, `DarumaOpenApiSnapshotIT`
**Requirement**: ACCT-07, ACCT-08

**Done when**:

- [x] Both APIs build and their suites pass on their own
- [x] `DarumaOpenApiSnapshotIT` unchanged

**Tests**: integration
**Gate**: quick
**Commit**: `refactor(daruma): own Spring Boot app`

---

### T4: Cross-app import rules

**What**: `ArchitectureTest` in each API forbids importing another app's root package (`com.lcs.findraco`, `com.lcs.daruma`, `com.lcs.account`).
**Where**: `findraco/api/.../ArchitectureTest.java`, `daruma/api/.../ArchitectureTest.java`
**Depends on**: T3
**Requirement**: ACCT-24

**Done when**:

- [x] A planted cross-import makes the test fail (checked once, not committed)

**Tests**: unit
**Gate**: quick
**Commit**: `test: forbid imports across apps`

---

### T5: Per-app compose, Docker and CI

**What**: `deploy/findraco/compose.yml` and `deploy/daruma/compose.yml` (one Portainer stack each, `daruma-api` container, daruma-web nginx routes `/api/daruma` and `/mcp` to `daruma-api` and `/api/account` to `findraco-api` until phase 7); Docker builds from the repo root; CI change filter maps `libs/**` and the root `pom.xml` to every Java app and runs a `daruma-api` job; each app's deploy step redeploys only its own stack (stack id per app).
**Where**: `deploy/`, `.github/workflows/ci.yml`, `daruma/web/nginx.conf`, Dockerfiles
**Depends on**: T4
**Requirement**: ACCT-07, ACCT-10

**Done when**:

- [x] `docker compose -f deploy/<app>/compose.yml config` is valid for both
- [x] CI's change step, fed a diff touching only `daruma/`, outputs `findraco=false daruma=true` (dry-run documented in the commit)
- [x] Build passes

**Tests**: none
**Gate**: build
**Commit**: `ci: one stack and one deploy per app`

---

### T6: `account/api` skeleton and schema

**What**: Module `account/api` (`com.lcs.account`) on the parent pom; Flyway: `users` (ids from a sequence), `password_reset_tokens`, `oauth2_authorization`, `oauth2_authorization_consent`, Spring Session JDBC tables; `app.*` config records; ArchitectureTest with the cross-app rule; empty OpenAPI snapshot.
**Where**: `account/api`
**Depends on**: None (previous phase complete)
**Reuses**: findraco's `user` entity shape, migration conventions, `shared.error` problem format
**Requirement**: ACCT-07, ACCT-21

**Done when**:

- [x] App starts in an IT on Testcontainers Postgres and migrations apply

**Tests**: integration
**Gate**: quick
**Commit**: `feat(account): service skeleton and schema`

---

### T7: Authorization server in `account`

**What**: Move the Authorization Server, CIMD client repository, resource registry, signing key and replay-revoking service from findraco; first-party `findraco` and `daruma` clients from config (confidential, exact redirect and post-logout URIs, PKCE, no consent, refresh reused, refresh TTL 30 d, access 15 min, `sid` in the ID token); replay revocation for public clients only; client display name endpoint.
**Where**: `account/api/.../oauth/`
**Depends on**: T6
**Reuses**: `AuthorizationServerConfig`, `CimdRegisteredClientRepository`, `ReplayRevokingAuthorizationService`, `OAuthSigningKeyConfig`, their ITs
**Requirement**: ACCT-03, ACCT-05, ACCT-18, ACCT-19, ACCT-20

**Done when**:

- [x] The moved CIMD and audience ITs pass in `account`
- [x] New ITs: unregistered redirect refused; concurrent first-party refresh with one token both succeed; refresh token of one client refused for the other

**Tests**: integration
**Gate**: quick
**Commit**: `feat(account): authorization server with first-party clients`

---

### T8: Account endpoints

**What**: `/api/account/sign-in`, `/sign-up`, `/forgot-password`, `/reset-password`, `/password`, `/me` on a Spring Session JDBC session (`__Host-ASESSION`, 30-day sliding), CSRF on every state change including sign-in, today's rate limits and problem types, `frame-ancestors 'none'`; password change keeps the current session and ends the user's other sessions and every authorization.
**Where**: `account/api/.../account/`
**Depends on**: T7
**Reuses**: `AuthenticationService`, `OAuthLoginAuthenticationProvider`, `PasswordResetService`, `EmailService`, `UserService.register`
**Requirement**: ACCT-04, ACCT-11, ACCT-12, ACCT-13

**Done when**:

- [x] ITs for each Check below assigned to T8
- [x] OpenAPI snapshot regenerated

**Tests**: integration
**Gate**: quick
**Commit**: `feat(account): sign-in, sign-up, reset and password change`

---

### T9: Sign-out and back-channel logout sender

**What**: `/connect/logout` (RP-initiated, registered post-logout URIs only) and `/api/account/sign-out`: end that browser's account session, delete the app authorizations carrying its `sid`, POST a signed logout token to each client's back-channel URI.
**Where**: `account/api/.../logout/`
**Depends on**: T8
**Requirement**: ACCT-14, ACCT-15

**Done when**:

- [x] IT with a fake client endpoint receives a valid logout token naming the `sid`
- [x] Account build gate green

**Tests**: integration
**Gate**: build
**Commit**: `feat(account): sign-out with back-channel logout`

---

### T10: `account/web` scaffold and sign-in page

**What**: React app with findraco's toolchain (lint rules, i18n en/pt-BR parity, Storybook, test table), primitives copied from findraco, neutral theme; sign-in page names the calling app from the client endpoint and returns to it.
**Where**: `account/web`
**Depends on**: None (previous phase complete)
**Reuses**: `findraco/web` login page, primitives, eslint and vitest config
**Requirement**: ACCT-26

**Done when**:

- [x] Sign-in flow test and stories green

**Tests**: unit
**Gate**: quick
**Commit**: `feat(account-web): sign-in page`

---

### T11: Account pages

**What**: Sign-up, forgot password, reset (ends with "return to the app"), change password (Claude warning before confirming), signed-out page; each returns to the calling app when one is named.
**Where**: `account/web/src/features/`
**Depends on**: T10
**Requirement**: ACCT-11, ACCT-12, ACCT-25, ACCT-26, ACCT-27

**Done when**:

- [x] Flow tests for the Checks assigned to T11

**Tests**: unit
**Gate**: quick
**Commit**: `feat(account-web): account pages`

---

### T12: Account deploy

**What**: Dockerfiles, nginx (same-origin `/api/account`, `/oauth2`, `/connect`, `/.well-known`), `deploy/account/compose.yml` with its own database and role, Traefik host `account.lcsmrt.com`, CI jobs and deploy step.
**Where**: `account/api/Dockerfile`, `account/web/`, `deploy/account/`, `.github/workflows/ci.yml`
**Depends on**: T11
**Requirement**: ACCT-07, ACCT-09, ACCT-10

**Done when**:

- [x] `docker compose -f deploy/account/compose.yml up` locally serves the sign-in page and discovery
- [x] Account api and web build gates green

**Tests**: none
**Gate**: build
**Commit**: `ci(account): container, stack and deploy`

---

### T13: `libs/bff-session`

**What**: Library: `oauth2Login` with PKCE and static provider endpoints, lazy JWKS; Spring Session JDBC with `__Host-<APP>SESSION`; CSRF token in the session exposed by `GET /api/<app>/session`; `GET /api/<app>/sign-in?return=` (relative paths only) with a cached account health probe and an "account unavailable" page; `POST /api/<app>/sign-out` → account logout; back-channel logout receiver; single-flight refresh (`invalid_grant` ends, network/5xx keeps); `LocalUserProvisioner` hook; 401 for unauthenticated API calls.
**Where**: `libs/bff-session`
**Depends on**: None (previous phase complete)
**Requirement**: ACCT-01, ACCT-02, ACCT-05, ACCT-08, ACCT-09

**Done when**:

- [x] Unit tests for return-path validation and refresh outcome; IT with a fake OP for single-flight refresh, back-channel logout and account-down sign-in
- [x] Library build gate green

**Tests**: integration
**Gate**: build
**Commit**: `feat(bff-session): shared BFF session library`

---

### T14: findraco IT session helper

**What**: Replace the bearer-token IT helper with one that opens a findraco session directly (session repository + CSRF), still passing against today's chain where possible; no assertion changes.
**Where**: `findraco/api/src/test/java/.../support/`
**Depends on**: None (previous phase complete)
**Requirement**: ACCT-06

**Done when**:

- [x] Same test count before and after; helper ready for T15

**Tests**: integration
**Gate**: quick
**Commit**: `test(findraco): session-based IT helper`

---

### T15: findraco API on the BFF session

**What**: Adopt `bff-session`; `@CurrentUser` from the session; `LocalUserProvisioner` upserts `users` by `id = sub`; `/mcp` resource server with issuer `account`, audience `findraco`; protected-resource metadata points to `account`; OpenAPI regenerated with cookie auth.
**Where**: `findraco/api/.../shared/security/`, `user/service/`
**Depends on**: T14
**Requirement**: ACCT-01, ACCT-06, ACCT-17, ACCT-19, ACCT-22

**Done when**:

- [x] Full findraco IT suite green on the session helper; MCP ITs green with account-issued tokens

**Tests**: integration
**Gate**: quick
**Commit**: `feat(findraco): BFF session against the account`

---

### T16: Remove findraco's own auth

**What**: Delete the authorization server, login, sign-up, reset and session code and routes from findraco (tables stay until phase 2).
**Where**: `findraco/api/.../auth/`, `user/` (sign-up)
**Depends on**: T15
**Requirement**: ACCT-06

**Done when**:

- [x] No sign-in or password route left in findraco's OpenAPI; suite green

**Tests**: integration
**Gate**: quick
**Commit**: `refactor(findraco): drop the local auth`

---

### T17: findraco web on the account

**What**: Remove login/forgot/reset pages, the in-memory token and refresh interceptor; API client sends cookies and the CSRF header; 401 → sign-in route with the current path; "change password" links to the account; "sign out" posts to the app's sign-out; nginx proxies `/login/oauth2/`, `/logout/connect/back-channel/`, `/api/findraco/sign-in`; prerelease bump.
**Where**: `findraco/web/src/app/`, `src/api/`, `nginx.conf`, `package.json`
**Depends on**: T16
**Requirement**: ACCT-01, ACCT-06, ACCT-15, ACCT-16

**Done when**:

- [x] Flow tests for the Checks assigned to T17
- [x] findraco api and web build gates green

**Tests**: unit
**Gate**: build
**Commit**: `feat(findraco-web): sign in through the account`

---

### T18: Daruma API on the BFF session and its own database

**What**: Session-based IT helper; adopt `bff-session`; `@CurrentPlayer` from the session (`PlayerRef(accountIssuer, sub)`); provisioner finds or creates the player; `/mcp` with issuer `account`; DataSource on the `daruma` database; OpenAPI regenerated.
**Where**: `daruma/api/.../shared/security/`, config
**Depends on**: None (previous phase complete)
**Requirement**: ACCT-01, ACCT-06, ACCT-08, ACCT-17, ACCT-19, ACCT-22

**Done when**:

- [x] Daruma IT suite green on the session helper; MCP ITs green with account tokens

**Tests**: integration
**Gate**: quick
**Commit**: `feat(daruma): BFF session against the account`

---

### T19: Daruma web on the account

**What**: Same changes as T17 for daruma-web, plus the service worker denylist for every auth path; nginx routes `/api/account` no longer to findraco; release bump.
**Where**: `daruma/web/src/`, `vite.config.ts` (PWA), `nginx.conf`, `package.json`
**Depends on**: T18
**Requirement**: ACCT-01, ACCT-06, ACCT-15, ACCT-16

**Done when**:

- [x] Flow tests for the Checks assigned to T19; SW config test denies the auth paths
- [x] Daruma api and web build gates green

**Tests**: unit
**Gate**: build
**Commit**: `feat(daruma-web): sign in through the account`

---

### T20: End-to-end suite

**What**: `e2e/` Playwright package (Chromium + WebKit) that starts Postgres, account, findraco and daruma from the compose files and runs the flows of the design's Verification section; CI job on changes to any app or lib.
**Where**: `e2e/`, `.github/workflows/ci.yml`
**Depends on**: None (previous phase complete)
**Requirement**: ACCT-01..ACCT-05, ACCT-08, ACCT-09, ACCT-13..ACCT-15

**Done when**:

- [x] Every e2e Check below passes locally

**Tests**: e2e
**Gate**: quick
**Commit**: `test(e2e): cross-app sign-in flows`

---

### T21: Cutover script

**What**: Versioned script for design step 4: copy `users` to `account` (row count and password-hash comparison), `setval` past the max id, dump the `daruma` schema into the `daruma` database (row counts per table), rewrite `players.issuer` to the configured issuer; refuses to run unless findraco-api and daruma-api are stopped; test against a seeded Postgres.
**Where**: `deploy/cutover/`
**Depends on**: T20
**Requirement**: ACCT-21, ACCT-22, ACCT-23

**Done when**:

- [x] `deploy/cutover/test.sh` green

**Tests**: integration
**Gate**: quick
**Commit**: `feat(deploy): cutover script with verification`

---

### T22: Runbook and roadmap

**What**: `DEPLOY.md` cutover runbook (steps 0-4 with rollback per step, connector reconnection), Roadmap A1 shipped and A2 (phase-2 drops) added, `base/infra/decisoes.md` stale Daruma line removed.
**Where**: `DEPLOY.md`, `.specs/daruma/ROADMAP.md`
**Depends on**: T21
**Requirement**: ACCT-21, ACCT-23

**Done when**:

- [x] Full build gate and the whole e2e suite green

**Tests**: none
**Gate**: build
**Commit**: `docs: cutover runbook`

---

## Checks

**C1** - A request to findraco or Daruma with no session gets 401 and the sign-in route redirects to the account's `/oauth2/authorize` with PKCE (ACCT-01, AC 1)
Proof: cd e2e && pnpm exec playwright test -g "no session redirects to the account"

**C2** - After signing in at the account the user lands on the path they started from, signed in (ACCT-02, AC 2)
Proof: cd e2e && pnpm exec playwright test -g "sign-in returns to the starting page"

**C3** - With a live account session, opening the second app signs in with no form shown (ACCT-03, AC 3)
Proof: cd e2e && pnpm exec playwright test -g "second app signs in silently"

**C4** - Wrong credentials answer the same problem type for an unknown e-mail and a wrong password (ACCT-04, AC 4)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='SignInIT#wrongPasswordAndUnknownEmailAnswerTheSameProblem' -Dsurefire.skip=true

**C5** - An unregistered redirect URI is refused with no redirect (ACCT-05, AC 5)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='AuthorizationIT#unregisteredRedirectUriIsRefusedWithoutRedirect' -Dsurefire.skip=true

**C6** - The app's `return` accepts only a relative path; `//`, `/\`, schemes and absolute URLs fall back to home (ACCT-05, AC 5)
Proof: cd libs/bff-session && ./mvnw -B -q test -Dtest='ReturnPathTest#onlyRelativePathsAreAccepted'

**C7** - findraco exposes no sign-in, sign-up or password route (ACCT-06, AC 6)
Proof: cd findraco/api && ./mvnw -B -q verify -Dit.test='OpenApiSnapshotIT#contractHasNoCredentialRoutes' -Dsurefire.skip=true

**C8** - Daruma exposes no sign-in, sign-up or password route (ACCT-06, AC 6)
Proof: cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaOpenApiSnapshotIT#contractHasNoCredentialRoutes' -Dsurefire.skip=true

**C9** - account, findraco and daruma each build as their own app and container (ACCT-07, AC 1)
Proof: cd e2e && pnpm exec playwright test -g "three apps answer on their own hosts"

**C10** - With findraco-api stopped, Daruma's API and MCP still answer a signed-in user (ACCT-08, AC 2)
Proof: cd e2e && pnpm exec playwright test -g "daruma serves with findraco stopped"

**C11** - With findraco-api stopped, the account still signs the user in to Daruma (ACCT-09, AC 3)
Proof: cd e2e && pnpm exec playwright test -g "account signs in to daruma with findraco stopped"

**C12** - An app starts while the account is down (static endpoints, lazy JWKS) (ACCT-09, AC 3)
Proof: cd libs/bff-session && ./mvnw -B -q verify -Dit.test='BffStartupIT#startsWithTheProviderDown' -Dsurefire.skip=true

**C13** - CI's change filter selects only the changed app, and `libs/**` selects every Java app (ACCT-10, AC 4)
Proof: bash .github/scripts/test-changes.sh

**C14** - Code of one app imports nothing from another (ACCT-24, AC 5)
Proof: cd daruma/api && ./mvnw -B -q test -Dtest='ArchitectureTest#importsNothingFromOtherApps'

**C15** - Sign-up registers with today's rules and opens an account session (ACCT-11, AC 1)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='SignUpIT#registersWithTodaysRulesAndSignsIn' -Dsurefire.skip=true

**C16** - Forgot password sends the reset e-mail with a link on the account host (ACCT-12, AC 2)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='PasswordResetIT#resetMailLinksToTheAccount' -Dsurefire.skip=true

**C17** - A password change keeps the current account session and ends the user's other sessions and every authorization, connectors included (ACCT-13, AC 3)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='PasswordChangeIT#keepsThisSessionAndEndsEverythingElse' -Dsurefire.skip=true

**C18** - After a password change, the other app's session ends at its next request (ACCT-13, AC 3)
Proof: cd e2e && pnpm exec playwright test -g "password change signs the apps out"

**C19** - "Sign out" on the account page ends that browser's account session and both app sessions (ACCT-14, AC 4)
Proof: cd e2e && pnpm exec playwright test -g "account sign-out ends both apps"

**C20** - "Sign out" in Daruma ends Daruma, the account and findraco in that browser and shows the signed-out page (ACCT-15, AC 5)
Proof: cd e2e && pnpm exec playwright test -g "app sign-out signs out of everything"

**C21** - Back-channel logout ends the app session named by its `sid` (ACCT-15, AC 5)
Proof: cd libs/bff-session && ./mvnw -B -q verify -Dit.test='BackChannelLogoutIT#logoutTokenEndsTheSessionWithThatSid' -Dsurefire.skip=true

**C22** - findraco's "change password" links to the account page (ACCT-16, AC 6)
Proof: run findraco-web | ✓ AccountMenu > change password links to the account

**C23** - Daruma's "change password" links to the account page (ACCT-16, AC 6)
Proof: run daruma-web | ✓ AccountPage > change password links to the account

**C24** - The MCP protected-resource metadata of both apps names the account as authorization server (ACCT-17, AC 1)
Proof: cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaMcpServerIT#resourceMetadataNamesTheAccount' -Dsurefire.skip=true

**C25** - A connector client registers only through an allowlisted CIMD document; DCR stays off (ACCT-18, AC 2)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='CimdClientIT#onlyAllowlistedMetadataDocumentsRegister' -Dsurefire.skip=true

**C26** - A token for findraco's audience gets 401 on Daruma's MCP (ACCT-19, AC 3)
Proof: cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaMcpServerIT#tokenForAnotherAudienceIsRejected' -Dsurefire.skip=true

**C27** - An approved connector reaches Daruma's MCP tools with today's scopes (ACCT-20, AC 4)
Proof: cd daruma/api && ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#accountTokenReachesToolsWithTodaysScopes' -Dsurefire.skip=true

**C28** - After the cutover script, every copied user signs in with the same password hash and the next sign-up gets a fresh id (ACCT-21, AC 1)
Proof: cd deploy/cutover && ./test.sh users

**C29** - After the cutover script, each Daruma table has the same row count in the new database and `players.issuer` is the account issuer (ACCT-22, AC 2)
Proof: cd deploy/cutover && ./test.sh daruma

**C30** - A findraco user signing in through the account sees the same plans as before (`users.id = sub`) (ACCT-22, AC 2)
Proof: cd findraco/api && ./mvnw -B -q verify -Dit.test='LocalUserProvisioningIT#existingUserKeepsTheirPlans' -Dsurefire.skip=true

**C31** - No pre-cutover session or authorization is valid after the switch (ACCT-23, AC 3)
Proof: cd deploy/cutover && ./test.sh sessions

**C32** - The password-change page warns that it disconnects Claude before confirming (ACCT-25, AC 7)
Proof: run account-web | ✓ ChangePasswordPage > warns that claude disconnects before confirming

**C33** - Sign-in names the calling app and returns to it (ACCT-26, AC 8)
Proof: run account-web | ✓ SignInPage > names the calling app

**C34** - A completed reset shows "return to the app" (ACCT-27, AC 9)
Proof: run account-web | ✓ ResetPasswordPage > ends with return to the app

**C35** - With the account down, an app keeps a live session and shows its "account unavailable" page at sign-in (edge case)
Proof: cd e2e && pnpm exec playwright test -g "account down keeps sessions and explains sign-in"

**C36** - Concurrent requests across the 15-minute expiry keep the session (edge case, design)
Proof: cd libs/bff-session && ./mvnw -B -q verify -Dit.test='TokenRefreshIT#concurrentRequestsRefreshOnce' -Dsurefire.skip=true

**C37** - A refresh token of one app is refused for the other (edge case)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='AuthorizationIT#refreshTokenOfAnotherClientIsRefused' -Dsurefire.skip=true

**C38** - Sign-in over today's rate limit answers 429 (edge case)
Proof: cd account/api && ./mvnw -B -q verify -Dit.test='SignInIT#overTheRateLimitAnswers429' -Dsurefire.skip=true

**C39** - Daruma's service worker never answers the auth paths (edge case, iOS PWA)
Proof: run daruma-web | ✓ pwaConfig > auth paths bypass the service worker

**C40** - Cancelling at the account's sign-in creates no app session (edge case)
Proof: cd e2e && pnpm exec playwright test -g "cancelled sign-in opens no session"

**C41** - findraco imports nothing from another app (ACCT-24, AC 5)
Proof: cd findraco/api && ./mvnw -B -q test -Dtest='ArchitectureTest#importsNothingFromOtherApps'

**C42** - findraco's MCP protected-resource metadata names the account as authorization server (ACCT-17, AC 1)
Proof: cd findraco/api && ./mvnw -B -q verify -Dit.test='McpSecurityIT#protectedResourceMetadata' -Dsurefire.skip=true

**C43** - A token for Daruma's audience gets 401 on findraco's MCP (ACCT-19, AC 3)
Proof: cd findraco/api && ./mvnw -B -q verify -Dit.test='McpSecurityIT#tokenForDarumasAudienceIsRejected' -Dsurefire.skip=true

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** B2 added an account consent page for Claude connectors and a signed-in account page (needed by ACCT-18/ACCT-14); the reset e-mail follows the page language. User authorized the whole run through deploy: "Sim fi vai agora ate o deploy" (2026-12-08).
**Dispatched:** B1 (T1-T5, sonnet) 2026-12-08 at f2aacfd2; B1 returned (fac8285a..e0cf2fa1); B2 (T6-T12, opus) 2026-12-08 at e0cf2fa1; B2 returned (29bdea0a..b22bc1ba); B3 (T13-T17, opus) 2026-12-09 at b22bc1ba; B3 returned (d2bb61ac..c87376ec); B4 (T18-T22, opus) 2026-12-09 at c87376ec; B4 returned (1126d869..dabbecba); Verifier (opus) 2026-12-09 at dabbecba; Verifier returned (8800dc98); fixes 63d70122, 1f821e07; round 2 proofs
**Walked:** none

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phase 6 → Phase 7 → Phase 8

Phase 1:  T1 → T2
Phase 2:  T3 → T4 → T5
Phase 3:  T6 → T7 → T8 → T9
Phase 4:  T10 → T11 → T12
Phase 5:  T13
Phase 6:  T14 → T15 → T16 → T17
Phase 7:  T18 → T19
Phase 8:  T20 → T21 → T22
```
