# Daruma v0 Tasks

**Approved**: 2026-12-03 - user: "Aprovo e pode começar"

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-v0/spec.md` (approved 2026-12-02)
**Design**: `.specs/features/daruma-v0/design.md` (the section "Decisions taken after the first draft" overrides older text)
**Status**: In Progress
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd frontend && pnpm lint; cd frontend && pnpm build; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --reporter=verbose
**Run unit**: cd frontend && pnpm exec vitest run --project=unit --reporter=verbose src/features/oauth

Backend proofs are lone Maven commands that select one test method: failsafe and surefire fail when the filter selects nothing (`failIfNoSpecifiedTests` is on by default for `-Dit.test`, set explicitly for `-Dtest`), so a renamed test reads red, never green.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills (closed tables), `frontend/scripts/testTable.ts`, `backend/pom.xml` (failsafe, JaCoCo). D15: the Daruma front is pt-BR only, with no Storybook in v0; every other findraco front rule applies.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Spike (T0) | none | Throwaway ITs on a scratch branch, discarded; the findings are the deliverable | - | - |
| Daruma pure logic (`NightClock`, `ScoreEngine`, `Rules`) | unit (`*Test`, no Spring, fixed `Clock`) | 1:1 to the spec's score, time and pause ACs and every listed edge; one golden set per rules version | `backend/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma endpoints, MCP tools, persistence, isolation | integration (`*IT`, extends `AbstractIntegrationTest`, Testcontainers) | One IT per rule asserting status and `urn:daruma:problem:<slug>`, and the rows in schema `daruma`; happy + edge + refusal per route or tool | `backend/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| `auth` changes (resource registry, Daruma sessions) | integration | Each resource and audience rule both ways; existing auth and MCP ITs unchanged | `backend/src/test/java/com/lcs/findraco/auth/*IT.java` | same as above |
| Product boundary | ArchUnit (`ArchitectureTest`) | Each new rule fails on a violation | `backend/src/test/java/com/lcs/findraco/ArchitectureTest.java` | `./mvnw -B -q test -Dtest=ArchitectureTest` |
| findraco harness lists (`PlanAuthorizationMatrixIT`, `OpenApiSnapshotIT`, `BoundedInputsIT`, `LogHygieneIT`) | integration (existing) | Updated in the task that adds the endpoint or request; never weakened | existing files | `./mvnw -B -q verify -Dit.test=<Class> -Dsurefire.skip=true` |
| daruma-web API client (`darumaApi.ts`) | unit through MSW | The 401 → refresh → retry test, the `Time-Zone` header, the idempotency key reused on retry | `daruma-web/src/api/clients/*.test.ts` | Run daruma |
| daruma-web service hooks | unit through MSW | One test per endpoint or mutation: method, URL, body, response mapping | `daruma-web/src/api/services/*.test.ts` | Run daruma |
| daruma-web containers and route guard | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules) | The container's own decisions: each spec AC of DARUMA-02, login, Conta | `daruma-web/src/**/*.test.tsx` | Run daruma |
| daruma-web presentational components | none (no Storybook in v0, D15) | - | - | - |
| findraco `OAuthConsentPage` / `OAuthConsentView` | flow + story per state (existing rows) | The bullets chosen by scope: findraco grant unchanged, Daruma grant | `frontend/src/features/oauth/*` | Run unit; `pnpm exec vitest run --project=storybook src/features/oauth` |
| SQL ops script, config, nginx, Dockerfile, compose, CI, copy, release bumps | none | build gate only | - | Build |

## Gate Check Commands

> Generated from codebase - confirm before Execute. Gate policy (user, 2026-10-19): per task only the tests of the files it touched; the whole suite once, at the end of each phase.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; findraco front: `cd frontend && pnpm exec vitest related --run <changed files>`; daruma-web: `cd daruma-web && pnpm exec vitest related --run <changed files>` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` (every phase that touched `backend/`); `cd frontend && pnpm lint && pnpm build && pnpm test` (Phase 7); `cd daruma-web && pnpm lint && pnpm build && pnpm test` (Phases 6 and 7) |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1 | T0 | Sonnet | Spike: four unverified framework behaviours; its answer can change the design. The orchestrator stops after B1 and takes any fallback to Lucas before B2. |
| B2 | 2-3 | T1-T6 | Sonnet | Second DataSource beside JPA, the authorization server's per-resource tokens and session audience (security), and the score engine's rules (core domain). |
| B3 | 4-5 | T7-T12 | Sonnet | Settled patterns: JDBC repositories, REST endpoints, the MCP chain and runner copied from `mcp`. |
| B4 | 6-7 | T13-T20 | Sonnet | Front scaffold and screens on findraco's patterns, infra and CI by template. |
| Verifier | - | after T20 | Opus | Author ≠ verifier, never the cheapest tier. |

Model rule (user, 2026-12-03): workers run on Sonnet; Opus only for the Verifier or a batch that turns out ambiguous, and then only after asking Lucas.

Manual steps for Lucas (M1-M5) are outside the commit flow and are listed under "Manual steps" below; no worker runs them.

### Phase 1: Spike

The four unverified points of design.md, answered before any production code.

```
T0
```

### Phase 2: Daruma foundation

The isolated schema, the boundary, and the pure rules.

```
T1 → T2
T3 → T4
```

### Phase 3: Identity

The issuer gains resources and the Daruma session.

```
T5 → T6
```

### Phase 4: Daruma API

```
T7 → T8 → T9
```

### Phase 5: Daruma MCP

```
T10 → T11 → T12
```

### Phase 6: Daruma PWA

```
T13 → T14 → T15 → T16
```

### Phase 7: Ship

```
T18 → T19 → T20
T17 → T20
```

---

## Task Breakdown

### T0: Spike the four unverified points

**What**: On a scratch branch `spike/daruma-t0` (never merged), answer with throwaway ITs: (1) a second programmatic `McpSyncServer` on its own `WebMvcStreamableServerTransportProvider` at `/daruma/mcp`, exposed only through a uniquely named `RouterFunction`, coexists with findraco's auto-configured `/mcp` (findraco's tools absent from Daruma's `tools/list` and vice versa; `McpSecurityIT` and `McpCaptureToolsIT` green); fallback: the MCP Java SDK used directly behind the same router function. (2) A `@Bean(defaultCandidate = false)` `DataSourceTransactionManager` beside the auto-configured DataSource leaves the JPA `transactionManager` bean in the context and findraco writes transactional. (3) The access-token customizer reads `OAuth2AuthorizationRequest` (with its `resource` additional parameter) from the `OAuth2Authorization` on both the `authorization_code` and the `refresh_token` grant, including findraco's `PublicClientRefreshAuthenticationProvider` path. (4) springdoc with a `GroupedOpenApi` for Daruma keeps findraco's `/v3/api-docs` document (what `OpenApiSnapshotIT` reads) and its customizers, with `/api/daruma/**` and `/api/account/**` excluded. Commit on the feature branch only the findings: a "Spike T0 results" section in design.md (per point: verdict, the exact API used, the fallback taken if any) and AD-031/AD-032 appended to `.specs/STATE.md` as design.md names them.
**Where**: `.specs/features/daruma-v0/design.md`
**Depends on**: None
**Reuses**: `support/AbstractMcpIntegrationTest`, `McpClient`, `OAuthClientFlow`, `auth/config/AuthorizationServerConfig`, `shared/openapi`
**Requirement**: DARUMA-01, DARUMA-04 (design risks R2, R3, R5)

**Done when**:

- [x] Each of the four points has a verdict backed by a throwaway IT run on the scratch branch
- [x] Any point that needs its fallback is written in design.md with the change it makes to T1, T5, T6 or T10; the orchestrator stops and shows it to Lucas before B2
- [x] findraco's full suite is green on the scratch branch with all four spike wirings in place

**Tests**: none (spike; its ITs are discarded with the scratch branch)
**Gate**: full - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` on the scratch branch

**Commit**: `docs(daruma-v0): record spike T0 results`

---

### T1: Daruma schema, role and persistence

**What**: The ops script `backend/scripts/daruma-roles.sql` (design "Database roles", plus a `rolsuper` report for the findraco role, R7); the same statements as a Testcontainers init script with a fixed test password; `daruma.shared.config`: `DarumaDataSourceProperties` (`app.daruma.datasource.*`), `darumaDataSource`, `darumaTransactionManager` (both `@Qualifier("daruma") @Bean(defaultCandidate = false)`, per T0), `darumaJdbc` `JdbcClient`, `DarumaMigrations` (Flyway on `classpath:db/daruma`, schema `daruma`, own history), `@DarumaTransactional`; `db/daruma/V1__create_daruma_schema.sql` (players, night_facts, pauses, indexes, as in design "Data Models"; the `night_facts` result check also allows `removida`, for T11); `FindracoApplication` scans both roots; `application.properties` and `application-test.properties` gain the Daruma datasource; `AbstractIntegrationTest.truncateAll()` also truncates schema `daruma`.
**Where**: `backend/src/main/java/com/lcs/daruma/shared/config/` (new package)
**Depends on**: Phase 1 complete
**Reuses**: `TestcontainersConfig`, `MigrationsIT` naming checks, `@ConfigurationProperties` record pattern (AD-021)
**Requirement**: DARUMA-04 (AC5, AC6)

**Done when**:

- [x] `DarumaIsolationIT`: role `daruma` gets `42501` on `SELECT` from `public.users`; `has_schema_privilege('daruma','public','USAGE')` is false; `daruma.flyway_schema_history` exists and holds V1; no foreign key from schema `daruma` to `public`; the context still holds the JPA `transactionManager` (R3)
- [x] `DarumaMigrationsIT`: schema `daruma` follows the constraint and index naming of `MigrationsIT`
- [x] Every existing IT still green (`truncateAll` change)
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): add the daruma schema, role and persistence`

---

### T2: Boundary rules in ArchitectureTest

**What**: `ArchitectureTest` imports both roots and adds: no class in `com.lcs.daruma..` depends on `com.lcs.findraco..` and the reverse (empty contract-package list); every `@Transactional` under `com.lcs.daruma` is `@DarumaTransactional` (R4); no `@McpTool` under `com.lcs.daruma` (R2); the feature-layout rules run on both roots.
**Where**: `backend/src/test/java/com/lcs/findraco/ArchitectureTest.java`
**Depends on**: T1
**Reuses**: existing ArchUnit rules and `DoNotIncludeTests`
**Requirement**: DARUMA-04 (AC7)

**Done when**:

- [x] Each new rule was seen red once with a planted violation, then the plant removed
- [x] Gate check passes

**Tests**: unit (ArchUnit)
**Gate**: quick

**Commit**: `test(arch): forbid dependencies between daruma and findraco`

---

### T3: NightClock

**What**: Pure `daruma.night.model.NightClock` over `(Instant now, ZoneId zone)`: `currentNight`, `gameToday` (04:00 rollover), `hasStarted`, `recordDeadline` and `recordOpen` (from 20:00 of N until its week closes: 23:59 of the Monday after that week's Sunday, D13), `folgaOpen` (until 23:30 of N, future nights included, D14), `weekOf` (ISO Monday-Sunday).
**Where**: `backend/src/main/java/com/lcs/daruma/night/model/NightClock.java`
**Depends on**: None
**Reuses**: -
**Requirement**: DARUMA-01 (AC2, AC3, AC5, AC5b, AC11), edge "04:00 rollover"

**Done when**:

- [x] `NightClockTest` with a fixed `Clock`: 19:59 / 20:00 / 23:30 / 23:31 / 02:00 / 03:59 / 04:00 boundaries, the week-close deadline (Monday 23:59 after the week) and the minute after, Sunday → Monday week edge
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): add night clock rules`

---

### T4: Score engine and rules

**What**: Pure `daruma.score.model`: `Rules` (record, `Rules.CURRENT`, the values in design), `ScoreInput`, `Score`, `ScoreEngine.score(input, rules)` with the algorithm of design "Score engine" (effective fact per night, XP, return bonus once per week, weekly +30 once at the goal (D12: no minimum, no 3-night bonus), none when the scaled goal is 0 or the week closed with a `sem registro` night, scaled goal `round(5 × unpaused / 7)` (D6), open unrecorded nights with their deadline (D13), HP over the 7 nights ending at `currentNight`, level curve `25·L·(L−1)` with `levelFloor`). `ScoreEngineGoldenTest` holds fixed fact sets keyed by `Rules.CURRENT.version`. The result `removida` (T11) counts as no fact.
**Where**: `backend/src/main/java/com/lcs/daruma/score/model/ScoreEngine.java`
**Depends on**: T3
**Reuses**: `NightClock.weekOf`
**Requirement**: DARUMA-03 (AC1-AC7), DARUMA-05 (AC3, AC4), DARUMA-01 (AC8, AC12), DARUMA-02 (AC5b), edge "rollover"

**Done when**:

- [x] `ScoreEngineTest`: one test per rule and edge named in Checks (C21, C24-C27, C43, C44, C49, C55), plus level 2 at 50, 5 at 500, 10 at 2,250
- [x] `ScoreEngineGoldenTest`: a rule change without a version bump fails it (C22)
- [x] Gate: phase 2 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma): add the score engine and rules v1`

---

### T5: Per-resource tokens in the authorization server

**What**: `app.oauth.resources` map and `app.oauth.default-resource` (design "Multi-resource authorization server"): `CimdRegisteredClientRepository` registers the union of scopes; an authorization-request validator maps absent `resource` to the default, unknown to `invalid_target`, scopes outside the resource to `invalid_scope`; the access-token customizer takes the audience and scopes from the grant's stored `OAuth2AuthorizationRequest` (per T0), on code and refresh grants, and refuses a token request naming another resource (`invalid_target`); metadata `scopes_supported` lists every scope. `MCP_RESOURCE` keeps its name; compose and `.env.example` gain `DARUMA_ORIGIN`.
**Where**: `backend/src/main/java/com/lcs/findraco/auth/config/AuthorizationServerConfig.java`
**Depends on**: Phase 2 complete
**Reuses**: `OAuthClientFlow`, `CimdRegisteredClientRepository`, `ReplayRevokingAuthorizationService`
**Requirement**: DARUMA-04 (AC1, AC2, AC9)

**Done when**:

- [x] `ResourceAudienceIT`: a Daruma-resource token carries `aud` `<DARUMA_ORIGIN>/mcp` and only `daruma.*` scopes, a findraco one today's audience and `findraco.mcp`, and both keep them after a refresh (C30); unknown resource → `invalid_target`, foreign scope → `invalid_scope`; a Daruma token on findraco `/mcp` and findraco `/api` → 401 (C31)
- [x] `AuthorizationServerIT`, `OAuthRefreshIT`, `McpSecurityIT` green unchanged
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(auth): issue tokens per resource`

---

### T6: Daruma sessions

**What**: `V36__add_session_audience.sql` (`user_sessions.audience`, default `findraco`, `ck_user_sessions_audience`); `SessionService` takes an audience and never refreshes one audience's row with the other's; `AccountSessionController` at `/api/account/session/daruma/{login,refresh,logout}` as a `PublicEndpoints` bean, login through `AuthenticationService` and its rate limits; RS256 access token signed with the issuer's `JWKSource` (`aud` `<DARUMA_ORIGIN>/api`, `scope` `daruma.read daruma.write`, 15 min); cookie `daruma_session` (`HttpOnly`, `Secure`, `SameSite=Strict`, host-only, `Path=/api/account/session/daruma`). springdoc: findraco's document excludes `/api/daruma/**` and `/api/account/**`, a `daruma` group feeds `backend/daruma-openapi.json` and its snapshot IT (per T0: findraco's document drops Daruma's handlers with default-document-only `OperationCustomizer` and `OpenApiCustomizer` beans matching the mapping path, never `springdoc.paths-to-exclude`, which is global and empties the group; see design "Spike T0 results"). `PlanAuthorizationMatrixIT` lists the three routes in `NOT_ROLE_SCOPED`.
**Where**: `backend/src/main/java/com/lcs/findraco/auth/controller/AccountSessionController.java`
**Depends on**: T5
**Reuses**: `SessionService`, `SessionCookies`, `AuthenticationService`, `OAuthSigningKeyConfig`, `OpenApiSnapshotIT`
**Requirement**: DARUMA-04 (AC4, AC9)

**Done when**:

- [x] `DarumaSessionIT`: login, refresh with rotation, logout; a findraco session cookie or row refreshes no Daruma session and the reverse; cookie attributes as above; wrong password counts toward the login rate limit (C34)
- [x] `SessionIT`, `AuthenticationIT`, `OpenApiSnapshotIT` green with `backend/openapi.json` unchanged
- [x] Gate: phase 3 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: integration
**Gate**: build

**Commit**: `feat(auth): add daruma sessions with their own audience`

---

### T7: Daruma API chain and the character read

**What**: `daruma.shared.security`: `@Order(3)` stateless chain for `/api/daruma/**`, decoder `NimbusJwtDecoder.withJwkSource` + issuer + audience `<origin>/api`, `GET` needs `daruma.read`, writes `daruma.write`, 401 body `urn:daruma:problem:unauthenticated`; `@CurrentPlayer PlayerRef(issuer, subject)` resolver; `daruma.shared.error`: `DarumaProblemAdvice` (`basePackages = "com.lcs.daruma"`, highest precedence), `DarumaProblemType`. `PlayerRepository`, `NightFactRepository` and `PauseRepository` (reads), `ScoreService`, `CharacterController` `GET /api/daruma/character` → `CharacterResponse` (design "Response shapes", `Time-Zone` header else stored zone else `America/Sao_Paulo`; a player with no row gets the empty character and nothing is written). `ScorePerformanceIT` seeds 3,650 facts. `daruma-openapi.json` regenerated; `PlanAuthorizationMatrixIT` updated.
**Where**: `backend/src/main/java/com/lcs/daruma/score/controller/CharacterController.java`
**Depends on**: Phase 3 complete
**Reuses**: `mcp/config/McpSecurityConfig` (copied, not imported), `ProblemMatchers`
**Requirement**: DARUMA-02 (AC1-AC3 server side), DARUMA-03 (AC7, AC8), DARUMA-04 (AC2), DARUMA-01 (AC7), edge "no fact at all"

**Done when**:

- [x] `CharacterIT`: C8, C28, C52, plus the week's seven states, `done`/`goal`, `openNights` with deadlines and Finanças `scored=false`
- [x] `ResourceAudienceIT#findracoTokensAreRefusedByDaruma` covers `/api/daruma/character` with a findraco HMAC token and a findraco MCP token (401)
- [x] `ScorePerformanceIT` (C29)
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): add the api chain and the character endpoint`

---

### T8: Record a night (REST)

**What**: `NightService.record(PlayerRef, RecordNightCommand, Instant now)` with the rules of design "Night recording": night resolution, start and window refusals, folga deadline, one folga per week on effective facts excluding the night recorded, paused night refused ("Essa noite está em pausa."), player row created on first write and locked `FOR UPDATE`, idempotency key returns the stored fact, XP gained = after − before, `players.max_level` raised. `NightController` `POST /api/daruma/nights` (`{result, night?, idempotencyKey?}`, `Time-Zone` header, source `pwa`). Refusals are `DarumaExceptions` with the spec's Portuguese messages as `detail`. `LogHygieneIT` gains a Daruma record; `BoundedInputsIT` gains its request; `daruma-openapi.json` regenerated; `PlanAuthorizationMatrixIT` updated.
**Where**: `backend/src/main/java/com/lcs/daruma/night/service/NightService.java`
**Depends on**: T7
**Reuses**: `NightClock`, `ScoreEngine`, `RequestLogFilter` (gains the `JwtAuthenticationToken` subject fallback)
**Requirement**: DARUMA-01 (AC1-AC8, AC11), DARUMA-03 (AC3), DARUMA-04 (AC8), edges "timezone", "idempotency"

**Done when**:

- [x] `NightRecordIT`: C1, C3, C4, C5, C7, C9, C10, C23, C50, C51, C53
- [x] `LogHygieneIT#darumaRecordLogsNoFactContent` (C39)
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): record a night`

---

### T9: Export and delete

**What**: `daruma.account`: `GET /api/daruma/export` (every fact with `rulesVersion`, `timeZone`, `schemaVersion`, and every pause), `DELETE /api/daruma/data` with `{confirmation: "APAGAR"}` (anything else 422) deleting the player row, which cascades. `daruma-openapi.json` regenerated; `PlanAuthorizationMatrixIT` updated.
**Where**: `backend/src/main/java/com/lcs/daruma/account/service/DarumaAccountService.java`
**Depends on**: T8
**Reuses**: `PlayerRepository`, `NightFactRepository`, `PauseRepository`
**Requirement**: DARUMA-06 (AC1, AC2)

**Done when**:

- [x] `DarumaAccountIT`: C46, C47; a wrong confirmation is 422 and deletes nothing
- [x] Gate: phase 4 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): export and delete daruma data`

---

### T10: Daruma MCP server, chain and metadata

**What**: `daruma.mcp.config`: the second MCP server as T0 settled it, at `/daruma/mcp`, through a uniquely named `RouterFunction`; its ordered chain for `/daruma/mcp` and `/daruma/.well-known/oauth-protected-resource` (audience `<origin>/mcp`, 401 with `WWW-Authenticate: Bearer resource_metadata=..., scope="daruma.read daruma.write"`); the protected-resource metadata controller; `DarumaToolScopeFilter` (64 KB bound, re-readable body, scope per tool from the tool table, 403 `insufficient_scope` step-up shape); `DarumaToolRunner` (caller from JWT, rate limit, one log line without arguments, error results carrying the spec's message); the `ver_personagem` tool returning the character plus a template `narracao`.
**Where**: `backend/src/main/java/com/lcs/daruma/mcp/config/DarumaMcpServerConfig.java`
**Depends on**: Phase 4 complete
**Reuses**: `mcp/config/McpSecurityConfig`, `mcp/service/McpToolRunner` (copied), `AbstractMcpIntegrationTest`, `McpClient`
**Requirement**: DARUMA-04 (AC2, AC3, AC9), DARUMA-01 (AC9)

**Done when**:

- [x] `DarumaProtectedResourceMetadataIT` (C33); a call without a token gets the 401 challenge above
- [x] `ResourceAudienceIT#findracoTokensAreRefusedByDaruma` also covers `/daruma/mcp` (C32)
- [x] Daruma's `tools/list` holds only Daruma tools and findraco's only findraco's; every findraco MCP IT green unchanged
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): add the daruma mcp server`

---

### T11: registrar_noite and remover_folga tools

**What**: `registrar_noite` (`resultado`, `noite?`, `chave?`; description asks for a fresh UUID per intent, reused on retry; source `mcp`) through `NightService.record`, returning `RecordNightResponse` fields plus a fixed-template `narracao`. Every Daruma tool reply that carries the character lists the open unrecorded nights and the deadline, in the structured result and the narration ("2 noites sem registro (sex 11, sáb 12) · prazo seg 14/12 23h59"). Folga removal (DARUMA-01 AC5b, see Notes): `remover_folga` (`noite`) records a superseding fact with result `removida` while the effective fact is a folga and its 23:30 has not passed, else refused with "Folga só pode ser desmarcada até 23h30 da própria noite."; the result check of `night_facts` already allows `removida` in V1 (T1), and the engine reads it as no fact (T4).
**Where**: `backend/src/main/java/com/lcs/daruma/mcp/tool/DarumaNightTools.java`
**Depends on**: T10
**Reuses**: `NightService`, `DarumaToolRunner`
**Requirement**: DARUMA-01 (AC1, AC5b, AC9, AC10, AC12)

**Done when**:

- [x] `DarumaMcpToolsIT`: C6, C11, C56; a retried call with the same `chave` returns the same result
- [x] `DarumaToolScopeIT`: C12
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): add the night tools`

---

### T12: Pauses

**What**: `PauseService.plan(player, first, last, now)` (first ≥ tomorrow by `gameToday`, `last ≥ first`, no overlap, 422 with the spec's and design's messages), `cancel` (not started → delete; started → `last_night = currentNight`), `list`; MCP tools `planejar_pausa`, `cancelar_pausa`, `listar_pausas` with template narration.
**Where**: `backend/src/main/java/com/lcs/daruma/pause/service/PauseService.java`
**Depends on**: T11
**Reuses**: `PauseRepository`, `NightClock`, `DarumaToolRunner`
**Requirement**: DARUMA-05 (AC1, AC2, AC5)

**Done when**:

- [x] `PauseIT`: C41, C42, C45; an overlapping pause is refused
- [x] Gate: phase 5 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): plan and cancel pauses`

---

### T13: daruma-web scaffold

**What**: New workspace package `daruma-web/` (added to `pnpm-workspace.yaml`): `package.json` (`0.1.0-beta.1`, scripts `dev`, `build`, `lint`, `test` = `vitest run`), Vite + React + TS + Tailwind with Daruma's own tokens, font and colours (D2), `vite-plugin-pwa` manifest with Daruma's name and icon, ESLint as a trimmed copy of findraco's code-style rules (`noInlineConfig`, `ban-ts-comment`), Vitest jsdom with the MSW harness (`src/test/server.ts`, `setupUnit.ts`, unhandled-request guard, `renderWithProviders.tsx`), `src/copy/pt-BR.ts`, `src/app/` providers and router (`/entrar`, `/`, `/conta`) with the version shown, dev proxy for `/api`.
**Where**: `daruma-web/package.json` (new package)
**Depends on**: Phase 5 complete
**Reuses**: `frontend/vite.config.ts`, `frontend/eslint.config.js`, `frontend/src/test/*` (copied and trimmed, nothing imported across)
**Requirement**: DARUMA-02 (AC8)

**Done when**:

- [x] `cd daruma-web && pnpm lint && pnpm build` green; `pnpm test` runs with no test file failing
- [x] No file imports from `frontend/`

**Tests**: none (config and shell, build gate)
**Gate**: quick

**Commit**: `feat(daruma-web): scaffold the daruma pwa`

---

### T14: API client and sign-in

**What**: `src/api/clients/darumaApi.ts` (bearer in memory, `Time-Zone` header, 401 → `POST /api/account/session/daruma/refresh` under a Web Lock → retry once, start-up refresh hint), `src/api/dtos.ts` from `backend/daruma-openapi.json`, `useSessionService` (login, refresh, logout) with MSW handler factories, `features/auth/LoginPage` (container) + `LoginView`, `app/routing/RequireSession` sending an anonymous visitor to `/entrar` before any data request.
**Where**: `daruma-web/src/api/clients/darumaApi.ts`
**Depends on**: T13
**Reuses**: `frontend/src/api/clients/findracoApi.ts`, `accessToken.ts`, `AuthProvider` (copied and trimmed)
**Requirement**: DARUMA-02 (AC7), DARUMA-04 (AC4)

**Done when**:

- [x] `darumaApi.test.ts`: the 401 → refresh → retry test and the `Time-Zone` header
- [x] `LoginPage.test.tsx`: C35, wrong password shows its copy; `RequireSession.test.tsx`: C19
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the api client and sign-in`

---

### T15: Character screen

**What**: `useCharacterService` (`GET /api/daruma/character`, `POST /api/daruma/nights` with an idempotency key kept until the request succeeds) with MSW factories; `features/character/CharacterPage` (container) with `CharacterView`, `WeekNights`, `RecordButtons`: level, XP into level, HP, focus "sono · Corpo", Finanças "em breve", seven nights with their five states (no red/green failure coding), "N/5" (no minimum, D6), the open unrecorded nights with their deadline, buttons `fiz`/`falhei`/`folga` for `defaultNight`, "Noite de <dd/mm> registrada", already-registered state with change, "Sem conexão — nada foi registrado." with buttons enabled. Everything rendered from `CharacterResponse`; no counting in the browser.
**Where**: `daruma-web/src/features/character/CharacterPage.tsx`
**Depends on**: T14
**Reuses**: `renderWithProviders`, handler factories from T14
**Requirement**: DARUMA-02 (AC1-AC6, AC5b), edge "no fact at all"

**Done when**:

- [x] `useCharacterService.test.ts`: one test per endpoint (method, URL, body, mapping); the retry reuses the key
- [x] `CharacterPage.test.tsx`: C13-C18, C57
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the character screen`

---

### T16: Conta screen

**What**: `useAccountService` (export, delete) with MSW factories; `features/account/AccountPage` (container) + `AccountView`: "Exportar meus dados" downloads the JSON; "Apagar meus dados" enabled only after typing APAGAR, then signs out to `/entrar`.
**Where**: `daruma-web/src/features/account/AccountPage.tsx`
**Depends on**: T15
**Reuses**: `darumaApi`, handler factories
**Requirement**: DARUMA-06 (AC1, AC2; Conta screen per design Q5)

**Done when**:

- [x] `useAccountService.test.ts`: one test per endpoint
- [x] `AccountPage.test.tsx`: C48
- [x] Gate: phase 6 build - `cd daruma-web && pnpm lint && pnpm build && pnpm test` green

**Tests**: unit, flow
**Gate**: build

**Commit**: `feat(daruma-web): add the account screen`

---

### T17: Consent bullets by scope

**What**: `OAuthConsentView` chooses its bullets from the requested scopes: `findraco.mcp` keeps today's text, `daruma.*` lists what the Daruma connector does (read the character, record nights and pauses); en and pt-BR keys. Stories per state; flow case in `OAuthConsentPage.test.tsx`.
**Where**: `frontend/src/features/oauth/OAuthConsentView.tsx`
**Depends on**: Phase 6 complete
**Reuses**: existing consent stories and flow test
**Requirement**: DARUMA-04 (AC1, AC9; design R9)

**Done when**:

- [x] `OAuthConsentPage.test.tsx`: C54 (both grants' bullets) and C58 (one `scope` field per scope); `DarumaConsentPostIT` posts the same shape to the server (C58)
- [x] Stories: findraco grant, Daruma grant; a11y clean
- [x] Gate check passes

**Tests**: flow, story per state
**Gate**: quick

**Commit**: `feat(oauth): describe a daruma grant on the consent page`

---

### T18: nginx, Dockerfile, compose and DEPLOY.md

**What**: `daruma-web/nginx.conf` (PWA, `/api/daruma/` and `/api/account/` proxied, `/mcp` → `/daruma/mcp` with findraco's streaming settings, both well-known URLs → `/daruma/.well-known/oauth-protected-resource`, nothing else) and `daruma-web/Dockerfile`; `frontend/nginx.conf` answers 404 on `/api/daruma/` and `/api/account/`; `docker-compose.yml` gains `daruma-web` (`${DARUMA_WEB_PORT:-5001}:80`) and the API's `DARUMA_ORIGIN`, `DARUMA_DATASOURCE_USERNAME`, `DARUMA_DATASOURCE_PASSWORD` with `:?` guards; `DEPLOY.md` gains a Daruma section with M1-M3.
**Where**: `daruma-web/nginx.conf`
**Depends on**: Phase 6 complete
**Reuses**: `frontend/nginx.conf`, `frontend/Dockerfile`
**Requirement**: DARUMA-04 (AC3, AC9), DARUMA-02 (AC8)

**Done when**:

- [x] `docker compose config` valid; `docker build daruma-web` succeeds; `nginx -t` passes in the built image (worker: `docker compose config` valid and both images' frozen installs reproduced; orchestrator 2026-12-04: `docker build` of daruma-web and frontend succeeded and `nginx -t` passed in both images)
- [x] Gate check passes

**Tests**: none (infra, build gate)
**Gate**: quick

**Commit**: `build(daruma-web): add the nginx container and compose service`

---

### T19: CI

**What**: `ci.yml`: `changes` gains `daruma` (`daruma-web/**`; the catch-all marks all three); a `daruma-web` job (install, lint, build, test); `deploy` needs it with the same `success|skipped` rule.
**Where**: `.github/workflows/ci.yml`
**Depends on**: T18
**Reuses**: the `frontend` job
**Requirement**: DARUMA-04 (AC9)

**Done when**:

- [x] `actionlint` (or `python3 -c "import yaml"` parse) clean; the job's steps run locally in the same order
- [x] Gate check passes

**Tests**: none (CI config, build gate)
**Gate**: quick

**Commit**: `ci: build and test daruma-web`

---

### T20: Release

**What**: `chore(release): 1.0.0-beta.48` in `frontend/package.json` for the consent change; daruma-web ships at `0.1.0-beta.1` (T13). Phase 7 build gate.
**Where**: `frontend/package.json`
**Depends on**: T17, T19
**Reuses**: -
**Requirement**: -

**Done when**:

- [x] Phase 7 build gate green: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; `cd frontend && pnpm lint && pnpm build && pnpm test`; `cd daruma-web && pnpm lint && pnpm build && pnpm test` (worker: frontend and daruma-web ran in full; backend ran as the Build line, `verify -DskipITs`, green, because the host has no Docker daemon for the Testcontainers ITs, and B4 touched nothing under `backend/`)

**Tests**: none
**Gate**: build

**Commit**: `chore(release): 1.0.0-beta.48`

---

## Notes

- **Folga removal (DARUMA-01 AC5b).** design.md ("Decisions taken after the first draft") now settles it: T11 adds a superseding fact `removida` through an MCP tool `remover_folga`, which keeps facts immutable. The PWA records only the default night, so planning and removing a future folga is MCP-only in v0.
- The PWA records only `defaultNight`; a past night inside its window is corrected through Claude.

---

## Manual steps (Lucas, outside the commit flow)

No worker runs these. Each needs Lucas on the VPS, the DNS panel or claude.ai.

- **M1 - Database role (after the VPS migration of 2026-12-05/06 and its backup, before the first deploy with Daruma):** run `backend/scripts/daruma-roles.sql` as superuser on the production Postgres with a new `daruma_password`; read the `rolsuper` line it prints for the findraco role (R7); set `DARUMA_ORIGIN=https://daruma.lcsmrt.com`, `DARUMA_DATASOURCE_USERNAME=daruma`, `DARUMA_DATASOURCE_PASSWORD` in Portainer.
- **M2 - DNS and TLS:** an `A`/`CNAME` record for `daruma.lcsmrt.com`; the VPS TLS terminator routes it to port 5001 with a certificate. Before the merge that deploys T18, or the deploy's `daruma-web` has no host.
- **M3 - Deploy:** the push, PR and merge of the feature branch (each needs your go-ahead); after deploy, `https://daruma.lcsmrt.com/.well-known/oauth-protected-resource` answers JSON and `findraco.lcsmrt.com` still signs in.
- **M4 - Claude connector:** in claude.ai, add a custom connector with URL `https://daruma.lcsmrt.com/mcp`; approve the consent on findraco's issuer; ask "como está meu personagem?" and record one night.
- **M5 - Phone UAT:** install the PWA from `daruma.lcsmrt.com`, sign in, tap `fiz`; confirm it looks like its own product (C20) and that the character answers under 200 ms (C29's production half). Plan the holiday pause (15/12) through Claude on or before 14/12: a pause must start tomorrow or later.

---

## Checks

**C1** - `registrar_noite`/`POST /nights` stores one fact with owner, night, result, recorded-at, timezone and schema version (DARUMA-01, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnImmutableFact' -Dsurefire.skip=true

**C2** - Without a night date, after 20:00 of day N the night is N, and at 02:00 of the next day it is still N (DARUMA-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightClockTest#nightWithoutDateIsTheLatestStarted' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - `fiz`/`falhei` for a future night or for today before 20:00 is refused with "Essa noite ainda não começou." and no row is stored (DARUMA-01, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#notStartedNightIsRefused' -Dsurefire.skip=true

**C4** - A second fact for a night scores and the first row is still stored (DARUMA-01, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupersedesAndKeepsBoth' -Dsurefire.skip=true

**C5** - A folga after 23:30 of its night is refused with "Folga só vale marcada até 23h30 da própria noite." (DARUMA-01, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadlineIsRefused' -Dsurefire.skip=true

**C6** - A folga for a future night is accepted, can be removed until 23:30 of that night, and not after (DARUMA-01, AC 5b)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIsAcceptedAndRemovableUntilItsDeadline' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aFolgaCanBeRemovedUntilExactly2330OfItsNight' -Dsurefire.skip=true

**C7** - A second folga in the same week is refused with "Já existe uma folga nesta semana.", and re-marking the same night is not (DARUMA-01, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#secondFolgaInAWeekIsRefused' -Dsurefire.skip=true

**C8** - A night with no fact reads `sem registro`, never `falhei` (DARUMA-01, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#nightWithoutFactIsSemRegistro' -Dsurefire.skip=true

**C9** - A night recorded at 23:00 of the Monday after its week scores exactly as one recorded at bedtime (DARUMA-01, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#lateRecordScoresLikeOnTime' -Dsurefire.skip=true

**C10** - Recording or correcting a night after 23:59 of the Monday after its week is refused with "O prazo dessa noite acabou." and the night is unchanged (DARUMA-01, AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordAfterWindowIsRefused' -Dsurefire.skip=true

**C11** - `registrar_noite` returns night, result, XP gained, level, HP, week progress and the template narration for those values (DARUMA-01, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoiteReturnsScoreAndTemplateNarration' -Dsurefire.skip=true

**C12** - `registrar_noite` with a token without `daruma.write` answers HTTP 403 `insufficient_scope` and stores no row (DARUMA-01, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWithoutWriteScopeIs403AndStoresNothing' -Dsurefire.skip=true

**C13** - The signed-in screen shows level, XP toward the next level, HP, "sono · Corpo" and the seven nights with their states (DARUMA-02, AC 1)
Proof: run daruma | ✓ CharacterPage > shows the character and the seven nights of the week

**C14** - The screen shows "N/5" and no minimum (DARUMA-02, AC 2)
Proof: run daruma | ✓ CharacterPage > shows week progress over 5

**C15** - Finanças shows "em breve" and no score (DARUMA-02, AC 3)
Proof: run daruma | ✓ CharacterPage > shows Finanças as em breve without a score

**C16** - Tapping `fiz` posts it for the default night and shows "Noite de <dd/mm> registrada" (DARUMA-02, AC 4)
Proof: run daruma | ✓ CharacterPage > records the default night and confirms it

**C17** - A default night that already has a fact shows as registered and offers to change it (DARUMA-02, AC 5)
Proof: run daruma | ✓ CharacterPage > offers to change a night already registered

**C18** - With the API unreachable the screen shows "Sem conexão — nada foi registrado." and the buttons stay enabled (DARUMA-02, AC 6)
Proof: run daruma | ✓ CharacterPage > keeps the buttons enabled when the API is unreachable

**C19** - An anonymous visitor lands on `/entrar` and no Daruma data request is sent (DARUMA-02, AC 7)
Proof: run daruma | ✓ RequireSession > sends an anonymous visitor to sign-in without requesting data

**C20** - The installed PWA shows Daruma's own name, icon and colours on `daruma.lcsmrt.com`, nothing of findraco's (DARUMA-02, AC 8)
Proof: walk - the PWA at daruma.lcsmrt.com (or the local preview) shows the Daruma name, icon and palette on /entrar and /, with no findraco logo, font or colour

**C21** - XP, level, HP and week progress come from the facts and the rules passed in (DARUMA-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#scoreIsDerivedFromFactsAndRules' -Dsurefire.failIfNoSpecifiedTests=true

**C22** - Rules with another version and XP per fiz recompute a different score from the same facts; a rule change without a version bump fails the golden set (DARUMA-03, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineGoldenTest#newRulesVersionRecomputesFromFacts' -Dsurefire.failIfNoSpecifiedTests=true

**C23** - A correction that lowers XP below the last level reached keeps showing that level (DARUMA-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionThatLowersXpKeepsTheLevel' -Dsurefire.skip=true

**C24** - The first `fiz` within 2 nights after a `falhei` adds +10, once per week (DARUMA-03, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#returnBonusOncePerWeek' -Dsurefire.failIfNoSpecifiedTests=true

**C25** - A week that reaches 5 `fiz` adds +30 once, and a week with 3 or 4 adds nothing (DARUMA-03, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#weeklyBonusThirtyOnceAtFive' -Dsurefire.failIfNoSpecifiedTests=true

**C26** - A week that closes (Monday 23:59) with a night `sem registro` gets no weekly bonus and keeps its nightly XP (DARUMA-03, AC 5a)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#closedSemRegistroNightVoidsWeeklyBonus' -Dsurefire.failIfNoSpecifiedTests=true

**C27** - A correction that drops a week below its goal removes that week's bonus (DARUMA-03, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#correctionBelowGoalRemovesBonus' -Dsurefire.failIfNoSpecifiedTests=true

**C28** - The character and the record responses carry `rulesVersion` (DARUMA-03, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#scoreResponsesCarryRulesVersion' -Dsurefire.skip=true

**C29** - With 3,650 facts the character endpoint answers under 200 ms at p95 over 50 calls (DARUMA-03, AC 8; the production number is M5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ScorePerformanceIT#tenYearsOfFactsAnswerUnder200msAtP95' -Dsurefire.skip=true

**C30** - A Daruma-resource token carries Daruma's audience and only `daruma.*` scopes, a findraco token findraco's, and both keep them after a refresh (DARUMA-04, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#tokenAudienceAndScopesFollowTheResource' -Dsurefire.skip=true

**C31** - A Daruma token on findraco's `/mcp` and `/api` answers 401 (DARUMA-04, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#darumaTokensAreRefusedByFindraco' -Dsurefire.skip=true

**C32** - findraco's HMAC session token and findraco MCP token on `/api/daruma` and `/daruma/mcp` answer 401 (DARUMA-04, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#findracoTokensAreRefusedByDaruma' -Dsurefire.skip=true

**C33** - Daruma's protected-resource metadata names `<origin>/mcp`, the issuer and `daruma.read`/`daruma.write` (DARUMA-04, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaProtectedResourceMetadataIT#metadataNamesDarumaResourceAndIssuer' -Dsurefire.skip=true

**C34** - A Daruma session never refreshes from a findraco cookie or row and the reverse; its cookie is host-only, `daruma_session`, on its own path (DARUMA-04, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#sessionsDoNotCrossProducts' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#cookieIsHostOnlyOnItsOwnPathAndNeverSentToFindracoRoutes' -Dsurefire.skip=true

**C35** - The Daruma login screen signs in through `/api/account/session/daruma/login` and opens the character (DARUMA-04, AC 4)
Proof: run daruma | ✓ LoginPage > signs in through the Daruma session and opens the character

**C36** - A player is stored by (issuer, subject) with no foreign key to findraco's users (DARUMA-04, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#playerIsIssuerAndSubjectWithNoForeignKey' -Dsurefire.skip=true

**C37** - Role `daruma` cannot read findraco's schema, and schema `daruma` has its own migration history (DARUMA-04, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#darumaRoleCannotReadFindracoAndHasItsOwnHistory' -Dsurefire.skip=true

**C38** - The build fails when a Daruma class depends on a findraco class or the reverse (DARUMA-04, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDependOnEachOther' -Dsurefire.failIfNoSpecifiedTests=true

**C39** - Recording a night logs route, status, duration and user id, and no result or narration (DARUMA-04, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsNoFactContent' -Dsurefire.skip=true

**C40** - findraco's web login, session, authorization server and MCP connector tests pass unchanged (DARUMA-04, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AuthenticationIT,SessionIT,AuthorizationServerIT,OAuthRefreshIT,McpSecurityIT,McpCaptureToolsIT' -Dsurefire.skip=true

**C41** - `planejar_pausa` from tomorrow stores the pause and its nights read `pausa` (DARUMA-05, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#plannedPauseMarksNightsPausa' -Dsurefire.skip=true

**C42** - A pause starting today or earlier is refused with "Pausa precisa começar a partir de amanhã." (DARUMA-05, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#pauseStartingTodayIsRefused' -Dsurefire.skip=true

**C43** - A paused night neither counts toward the goal nor reduces HP (DARUMA-05, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedNightNeitherCountsNorCostsHp' -Dsurefire.failIfNoSpecifiedTests=true

**C44** - A week with paused nights scales its goal to `round(5 × unpaused / 7)`; a week whose scaled goal is 0 gets no bonus (DARUMA-05, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedWeekScalesGoals' -Dsurefire.failIfNoSpecifiedTests=true

**C45** - Cancelling a pause before it starts removes it; cancelling a started one ends it at the current night (DARUMA-05, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#cancelRemovesFutureAndEndsStartedPause' -Dsurefire.skip=true

**C46** - Export returns every fact and pause of the player, each fact with rules version and timezone (DARUMA-06, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsFactsAndPausesWithVersionAndZone' -Dsurefire.skip=true

**C47** - Confirmed deletion removes every Daruma row of the player and leaves the account and every `public` row count unchanged (DARUMA-06, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDarumaRowsOnly' -Dsurefire.skip=true

**C48** - On Conta, delete stays disabled until APAGAR is typed, then deletes and signs out (DARUMA-06, AC 2; spec assumption "Export and delete")
Proof: run daruma | ✓ AccountPage > deletes only after typing APAGAR

**C49** - A night left unrecorded past the 04:00 rollover stays `sem registro` and costs no HP or XP (edge case "rollover")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#semRegistroCostsNothing' -Dsurefire.failIfNoSpecifiedTests=true

**C50** - A night is judged in the timezone stored on its fact, not the player's current one (edge case "timezone differs")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#nightIsJudgedInTheFactsZone' -Dsurefire.skip=true

**C51** - A retry with the same idempotency key stores one fact and returns the same result (edge case "idempotency")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKeyStoresOneFact' -Dsurefire.skip=true

**C52** - With no fact at all the character is level 1, 0 XP, 100 HP and seven `sem registro` nights, and nothing is written (edge case "no fact")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevelOneWithFullHp' -Dsurefire.skip=true

**C53** - Recording on a paused night is refused with "Essa noite está em pausa." (spec assumption "Recording on a paused night", DARUMA-05)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordOnPausedNightIsRefused' -Dsurefire.skip=true

**C54** - The consent page lists Daruma's access for a `daruma.*` grant and today's bullets for a findraco grant (DARUMA-04, AC 1 and AC 9; design R9)
Proof: run unit | ✓ OAuthConsentPage > lists what a findraco grant allows
Proof: run unit | ✓ OAuthConsentPage > lists what a Daruma grant allows

**C55** - While a week is open, its started unpaused nights `sem registro` are listed with the deadline 23:59 of the Monday after the week; a closed week lists none (DARUMA-01 AC 12, DARUMA-02 AC 5b; engine)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#openWeekListsUnrecordedNightsWithDeadline' -Dsurefire.failIfNoSpecifiedTests=true

**C56** - A Daruma tool reply with open unrecorded nights lists them and the deadline in the structured result and in the narration (DARUMA-01, AC 12)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#replyListsOpenUnrecordedNightsAndDeadline' -Dsurefire.skip=true

**C57** - The screen shows the open unrecorded nights and the deadline to record them (DARUMA-02, AC 5b)
Proof: run daruma | ✓ CharacterPage > shows the nights without a record and the deadline

**C58** - Claude connects to Daruma through the real consent page: the form posts each Daruma scope as its own `scope` field, and a grant posted that way yields a code and a Daruma-audience token with both scopes (DARUMA-04, AC 1; the consent loop fixed in dedacefc)
Proof: run unit | ✓ OAuthConsentPage > posts each Daruma scope as its own field
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaConsentPostIT' -Dsurefire.skip=true

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** none
**Dispatched:** B1 (T0) done (a154457a); B2 (T1-T6) done (7ab02824); B3 (T7-T12) done (12a8f83e); B4 (T13-T20) done (see git log); Verifier round 1 done: FAIL, F1-F6 (verification.md); fix round 1 - 2026-12-04 - sonnet worker
**Walked:** 2026-12-04 - Lucas, on his phone, at https://daruma.lcsmrt.com (deployed from this branch on the new VPS): signed in and saw the character screen. His reaction is in `.specs/features/daruma-visual/context.md`. Claude connector (M4): Lucas connected Claude to https://daruma.lcsmrt.com/mcp after fix dedacefc (2026-12-04).

---

## Phase Execution Map

Phases run in sequence, and tasks within a phase run in order:

```
Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phase 6 → Phase 7

Phase 1:  T0
Phase 2:  T1 ------→ T2
          T3 ------→ T4
Phase 3:  T5 ------→ T6
Phase 4:  T7 ------→ T8 ------→ T9
Phase 5:  T10 -----→ T11 -----→ T12
Phase 6:  T13 -----→ T14 -----→ T15 -----→ T16
Phase 7:  T18 -----→ T19 -----→ T20
          T17 -----→ T20
```

Execution is strictly sequential - there is no intra-phase parallelism. A single agent (or batch worker) works one task at a time, in order: B1 = T0; B2 = T1-T6; B3 = T7-T12; B4 = T13-T20.
