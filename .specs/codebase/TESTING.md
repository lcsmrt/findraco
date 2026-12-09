# Testing Infrastructure

**Analyzed:** 2026-07-05
**Updated:** 2026-10-30 (backend-standards BST-21: backend sections follow the `backend-testing` skill; BST-01: `*IT` on a Testcontainers Postgres, CI runs `./mvnw -B verify`)
**Prior:** 2026-07-17 (test-foundation feature, T1–T21 — see `.specs/features/test-foundation/`)
**Frontend:** 2026-10-20, recalibrated by the test-calibration feature (testing model AD-015, superseding AD-012; `.specs/features/test-calibration/`). The closed test table lives in the `frontend-testing` skill and, as code, in `findraco/web/scripts/testTable.ts`.

## Test Frameworks

**Backend (backend):**

- Unit (`*Test`, surefire, `mvn test`): JUnit 5 + AssertJ via `spring-boot-starter-test`. Plain unit tests for entity rules and pure logic: no Spring context, no mocks.
- Integration (`*IT`, failsafe, `mvn verify`): JUnit 5 + `spring-boot-starter-test`. Runs on a throwaway `postgres:16-alpine` Testcontainers instance (one per JVM, `@ServiceConnection`), full Flyway migration chain from an empty database, real MockMvc HTTP requests, real JWTs via the production `JwtService` (not `@WithMockUser` for security-sensitive tests). No Mockito anywhere (`ArchitectureTest.noTestUsesMockito`); external boundaries get fakes (fixed `Clock`, `RecordingMailSender`).
- Coverage: JaCoCo — global report always generated; a `check` rule gates branch coverage ≥0.80 on the invariant-bearing classes listed in Coverage Targets below. No global minimum.
- Structure: `ArchitectureTest` (ArchUnit) holds every structural rule of the backend.
- E2E: none (out of scope — MockMvc-driven integration tests substitute for HTTP-level E2E).

**Frontend (frontend):** Vitest with four projects, run from `findraco/web/` with pnpm. What gets which test, and how much, is the closed test table in the `frontend-testing` skill: a code kind recognised by path and file name maps to a test kind and an amount, and a module matching no row gets no test.

- `unit` (jsdom): business rules, service hooks, the API client, URL params, shared hooks (`renderHook`), and flow tests of containers. An MSW server starts for every test file with **no default handlers**; each test adds what it needs with `server.use(...)`. A request without a handler is recorded and thrown in `afterEach`, naming method and URL (MSW's `onUnhandledRequest: "error"` alone would let code that swallows the error pass).
- `storybook` (Chromium via Playwright, `@storybook/addon-vitest`): a story runs as a test only when it shows a state the component handles in its own code or holds a `play` for the component's own interaction; every other story, and every `base/` primitive's story file, carries the `!test` tag and stays in the catalog only. The a11y addon runs in error mode (`a11y: { test: "error" }` in `.storybook/preview.tsx`), so a violation fails a running story.
- `tooling` (Node): the local ESLint rules (`eslint/rules/*.test.ts`, `RuleTester` on Vitest's `describe`/`it`), the sibling gate's own test (`scripts/check-siblings.test.ts`) and the ESLint config test (`eslint.config.test.ts`, `ESLint#calculateConfigForFile` per layer path). (STD-02 onward.)
- `critical` (jsdom, like `unit`): the five critical modules' own tests (`<module>.test.ts`, `<module>.*.test.ts`), the only run with coverage.
- Coverage: `@vitest/coverage-v8` over the five critical modules only (`criticalModules` in `scripts/testTable.ts`), each held to 90% branches on its own; no other module has a threshold and there is no global number. It runs only in the `critical` project, so an unrelated test that loads a critical module partly never measures it.
- E2E: Playwright (installed), 3–5 smoke journeys against the real backend and a disposable database; blocked by the local Docker database (STD-14).

## Test Organization

**Backend:**

- Location: `findraco/api/src/test/java/com/lcs/findraco/`, mirroring the main packages (`plan/`, `transaction/`, `category/`, `auth/`, `shared/`, ...); `*Test` and `*IT` files sit in the package of the class or feature they test.
- Harness (`support/`, test infrastructure, not app code): `AbstractIntegrationTest` (base class of every `*IT`: `@SpringBootTest(MOCK)`, MockMvc, truncation before each test, the disposable-database guard), `TestcontainersConfig` (the container, database `findraco_test`), `DisposableDatabaseGuard`, `TestAuthHelper` (real-JWT bearer tokens), `Fixtures` (plan, member, transaction and category builders through real repositories), `ProblemMatchers` (status, media type and problem slug), `CapturedLogs`, and the mail fake `RecordingMailSender` + `InMemoryMailConfig`.
- Which test a piece of code gets is decided by the closed table in the `backend-testing` skill; the role matrix (`plan/PlanAuthorizationMatrixIT`) has a row per plan-scoped endpoint and fails on an endpoint without one.
- Test config: `src/test/resources/application-test.properties` (fixed JWT secret, generous rate limits, no scheduled series job). The datasource comes from the container; the suite needs no `findraco/api/.env`.

**Frontend:**

- Everything is a sibling of its subject: `xxx.test.ts` beside a logic module or hook, `Xxx.test.tsx` beside a screen or container (integration), `Xxx.stories.tsx` beside a presentational component.
- `src/test/`: harness only (`server.ts`, `setupUnit.ts`, `unhandledRequests.ts`, `renderWithProviders.tsx`, `scenarios.ts`).
- `src/api/services/xxx.handlers.ts`: typed MSW handler factories per endpoint (`dashboardHandlers.trend(trend)`), beside the service they mirror. Only tests and stories may import them or `@/test/*` (lint `no-restricted-imports`).
- **Sibling gate** (`findraco/web/scripts/check-siblings.ts`): fails naming the file when (a) a module the test table requires a test for has no sibling `.test.ts` (a critical module, or a module in a unit row of `scripts/testTable.ts` that holds logic), (b) a component file that is neither a container nor under a `base/` folder has no sibling `.stories.tsx`, or (c) a container renders HTML elements of its own. Container detection and the markup rule live in the `component-creation` skill.

## Testing Patterns

### Unit Tests

**Backend:** plain JUnit 5, no Spring context, no mocks, fast. Covers the entity rules (`Transaction`, `RecurrenceDefinition`, `Category`) and the pure-logic classes (`SplitResolver`, `CategorySpendingAssembler`, `CategoryUsageCalculator`, the series generator and regenerator, the CSV parsers, `PlanAuthorization`, the rate limiter, the password policy).

**Frontend:** the unit rows of the test table: business rules (form schema and mappers in `xxxForm.ts`, pure computation under a `utils/` folder), service hooks through MSW with the real `findracoApi` (method, URL, params/body and response mapping asserted; one test crosses the 401 → refresh → retry interceptor), URL params, and shared hooks through `renderHook`. Feature hooks have no test of their own; their container's flow covers them. Tests are derived from the spec's ACs and their names cite the AC. No test asserts library behaviour.

### Integration Tests

**Backend — Approach:** `*IT` classes extend `AbstractIntegrationTest`, drive the app through real HTTP requests via MockMvc against the container Postgres (real commits — **not** `@Transactional` rollback; state is reset via a fast `TRUNCATE ... RESTART IDENTITY CASCADE` `@BeforeEach`, deliberately, because rollback-wrapping would hide flush-order bugs like the one found during series-edit, CONCERNS.md L-007). Real JWTs via `TestAuthHelper`, not mocked auth, for anything security-sensitive. Fixtures seed data directly through repositories (fast, clear setup) rather than driving every precondition through the API.

`truncateAll()` wipes every table (except `flyway_schema_history`) before each test. `DisposableDatabaseGuard` fails the run unless the connected database is the container's `findraco_test`; never widen it to a shared database.

**Frontend — Approach:** integration tests in the `unit` project render the real screen through `renderWithProviders` (`QueryClientProvider` with retries off, `MemoryRouter`, and the real context objects with explicit values, e.g. `<PlanContext.Provider value={…}>`), with only the network simulated by MSW. Named scenarios (`signedInMember({ role: "VIEWER" })`) group handler factories and expose everything the test relies on as parameters. Flow tests never `vi.mock` our own modules. A flow test asserts only container decisions: one happy submit with the full payload that reaches the network, an API failure, cancel, permission, and what happens after saving; a pure function's input and output belong to its unit test. Once E2E journeys exist, a happy path a journey covers gets no flow test.

### E2E Tests

Backend: none, by design (see Test Frameworks above). Frontend: Playwright smoke journeys (sign in, add a transaction, see it on the Overview, switch plans) once the local Docker database exists; they never run against a shared database.

## Local Environment Setup — JDK 25 and Docker

The backend builds on JDK 25 (the enforcer pins it). Install one (for example at `~/.jdks/jdk-25.0.5+8`) and put it in `JAVA_HOME` for every Maven call and for the pre-commit hook: `JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`. Error Prone needs the `jdk.compiler` exports already in `findraco/api/.mvn/jvm.config`.

### Docker for Testcontainers

`./mvnw verify` needs a running Docker daemon and nothing else: no tunnel, no `findraco/api/.env`. Without Docker, every `*IT` errors at context startup (`Could not find a valid Docker environment`); nothing skips. CI uses the GitHub runner's Docker at the default socket.

Docker Desktop on Linux puts its socket at `~/.docker/desktop/docker.sock`, not `/var/run/docker.sock`, so two user-level files (never in the repo) point Testcontainers at it:

```bash
# ~/.testcontainers.properties — where the daemon is
docker.host=unix:///home/<you>/.docker/desktop/docker.sock

# ~/.mavenrc (read by the Maven the wrapper runs) — Ryuk mounts the socket path inside the Desktop VM
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
```

`TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE` is an environment variable only; Testcontainers does not read it from the properties file. A Docker Engine (no Desktop) at `/var/run/docker.sock` needs neither file.

## Test Execution

**Backend:**

```bash
cd findraco/api
./mvnw test          # *Test (surefire), no Docker needed
./mvnw verify         # unit + integration (*Test + *IT on the container) + jacoco:check — needs Docker
./mvnw verify -Dit.test=OpenApiSnapshotIT -Dopenapi.update=true   # rewrite findraco/api/openapi.json after a contract change
```

`OpenApiSnapshotIT` compares the generated `/v3/api-docs` (keys sorted, no server URL, no app version) with the
committed `findraco/api/openapi.json` and fails with the diff. Every change to a request or response regenerates the
file in the same commit.

**Frontend:**

```bash
cd findraco/web
pnpm test                                               # full suite: sibling gate, unit, tooling and storybook, then critical with coverage
pnpm exec vitest related --run <files>                  # per task: the tests that import the changed files
pnpm exec vitest run --project=unit --project=tooling   # quick: unit, flows, tooling
pnpm exec vitest run --project=storybook                # stories that run as tests (Chromium, headless)
pnpm test:coverage                                      # critical modules' coverage alone
```

`pnpm test` runs `node scripts/check-siblings.ts && vitest run --project=unit --project=tooling --project=storybook && vitest run --project=critical --coverage`. Workers: a quarter of the cores locally, a fixed 2 on CI (`process.env.CI`).

## Coverage Targets

**Current:**
- Backend: global JaCoCo report generated on every `mvn verify` (no global minimum). A `check` rule gates branch coverage ≥0.80 on exactly the invariant-bearing classes named in `findraco/api/pom.xml` (the split resolver, the spending assembler, the item share allocator and `PlanAuthorization`). Weakening coverage on any of them fails `mvn verify`; no other class is gated.
- Frontend: 90% branch coverage per module on exactly five critical modules: `utils/money.ts`, `components/input/currencyDigits.ts`, `transactionForm.ts`, `categoryForm.ts`, `api/clients/findracoApi.ts` (an error there writes wrong data or drops the session unnoticed). No other module is gated, and there is no global number.

**Goals:** extend the JaCoCo floor to additional invariant classes as they're identified.
**Enforcement:** backend — `jacoco:check` bound to the `verify` phase (hard gate, fails the build). Frontend — the Vitest coverage threshold fails `pnpm test` and the CI `frontend` job.

## Test Coverage Matrix

| Code Layer | Test Type | Location Pattern | Run Command | Amount |
| --- | --- | --- | --- | --- |
| Backend entity rules and pure logic | unit (present) | `findraco/api/src/test/**/*Test.java` | `./mvnw test` | — |
| Backend endpoint with a rule or guard | integration, one `*IT` per rule asserting status and problem `type` | `findraco/api/src/test/**/*IT.java` | `./mvnw verify` | one per rule |
| Backend endpoint × role | role matrix (`PlanAuthorizationMatrixIT`) | `findraco/api/src/test/**/plan/PlanAuthorizationMatrixIT.java` | `./mvnw verify` | a row per plan-scoped endpoint |
| Backend migrations | integration (present) | `findraco/api/src/test/**/MigrationsIT.java` | `./mvnw verify` | — |
| Frontend business rules (`*Form.ts`, `*Forms.ts`, `utils/**`) | unit (sibling gate; 90% branches on the critical modules only) | `findraco/web/src/**/*.test.ts` | `pnpm exec vitest run --project=unit` | one case per rule the spec states, plus the edges it names |
| Frontend URL params (`*Params.ts`) | unit (sibling gate) | `findraco/web/src/**/*.test.ts` | `pnpm exec vitest run --project=unit` | a round trip, plus an invalid value |
| Frontend shared hooks (`hooks/*.ts`) | unit through `renderHook` (sibling gate) | `findraco/web/src/hooks/*.test.ts` | `pnpm exec vitest run --project=unit` | one case per behaviour it promises its callers |
| Frontend service hooks | unit through MSW, real `findracoApi` | `findraco/web/src/api/services/*.test.ts` + `*.handlers.ts` | `pnpm exec vitest run --project=unit` | one test per endpoint or mutation, asserting method, URL, params/body and response mapping |
| Frontend API client | unit through MSW | `findraco/web/src/api/clients/*.test.ts` | `pnpm exec vitest run --project=unit` | the single 401 → refresh → retry test, plus one case per rule the client promises |
| Frontend feature hooks | none (covered by the container's flow test) | — | — | none |
| Frontend containers | flow test (`renderWithProviders`, MSW only) | `findraco/web/src/**/*.test.tsx` | `pnpm exec vitest run --project=unit` | the container's own decisions only (`frontend-testing` "Flow tests") |
| Frontend presentational components | story (a11y in error mode) | `findraco/web/src/**/*.stories.tsx` | `pnpm exec vitest run --project=storybook` | one story per state its own code handles, a `play` per interaction of its own |
| Frontend `base/` primitives | catalog story only (`!test`) | `findraco/web/src/components/*/base/*.stories.tsx` | — | none runs as a test |
| Frontend tooling (lint config, local rules, gate scripts) | unit (Node) | `findraco/web/eslint.config.test.ts`, `findraco/web/eslint/rules/*.test.ts`, `findraco/web/scripts/*.test.ts` | `pnpm exec vitest run --project=tooling` | one valid and one invalid case per behaviour |
| Frontend provider guards (the throw when a hook is used outside its provider; developer-only, fails on the first render in dev, never reaches users) | none | — | — | none |
| Frontend UI glue, formatting, wrappers, types, constants | none | — | — | none |
| Frontend critical journeys | E2E (Playwright) | not yet in place (blocked by the local Docker database) | — | — |

**Frontend floor and ceiling.** For a frontend layer, the test table in the `frontend-testing` skill sets both the floor and the ceiling of its matrix row; the existing tests set neither. A feature's Test Coverage Matrix copies the row's test kind and amount, and a row whose test kind is none gets no test, whatever older code has.

**Discrimination sensor scope.** The Verifier's sensor mutates only frontend code in a table row whose test kind is not none. A mutant in glue, a feature hook or a catalog-only visual that survives is the table working, not a gap.

Remaining gaps (not "no coverage exists" anymore, but "coverage is not yet exhaustive") — see `CONCERNS.md`.

## Parallelism Assessment

| Test Type                     | Parallel-Safe? | Isolation Model                                                                                  | Evidence |
| ------------------------------ | -------------- | -------------------------------------------------------------------------------------------------- | -------- |
| Backend `*Test` (unit)         | Yes            | No Spring context, no shared state                                                                  | Plain JUnit/Mockito |
| Backend `*IT` (integration, **committed suite**) | No — single-fork by design | All `*IT` in one `mvn verify` run share one container + truncate-between-tests; this supersedes the old "shares one real datasource, no isolation" note | design.md TD-3 |
| Frontend `unit` project tests   | Yes            | jsdom; one MSW server per test file, handlers reset after each test, no default handlers            | `setupUnit.ts` |
| Frontend `tooling` project tests | Yes          | Node, no shared state                                                                                | `RuleTester`, AST script tests |
| Frontend `storybook` project tests | Yes         | Each story renders in an isolated headless Chromium context                                         | `vite.config.ts` (`browser` project) |

## Gate Check Commands

| Gate Level | When to Use                               | Command                                                                                       |
| ---------- | ------------------------------------------ | ----------------------------------------------------------------------------------------------- |
| Quick      | Backend change                             | `cd findraco/api && ./mvnw -B verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false` |
| Docs (FE)  | Skill and doc changes                      | none; check the change against the feature's `context.md` and `design.md`                     |
| Quick (FE) | Every task that is not the last of its phase | `cd findraco/web && pnpm exec vitest related --run <changed files>` (only the tests that import them) |
| Full       | Backend change touching HTTP/DB/security   | `cd findraco/api && ./mvnw -B verify` (needs Docker — see Local Environment Setup) |
| Full (FE)  | Frontend change with stories               | `cd findraco/web && pnpm test` |
| Build      | Last task of each phase only               | `cd findraco/api && ./mvnw -B verify` ; `cd findraco/web && pnpm lint && pnpm build && pnpm test` |

**Gate policy (user, 2026-10-19):** per task, run only the tests related to the files it changed; lint,
build and the whole suite run once, at the end of each phase. Lint already runs on staged files at every
commit. Group mechanical changes (one message change across five services, one rename) into a single
task rather than one per file. Test only what would really break: behaviour a user or a caller relies on,
not markup details, library behaviour or a case another layer already covers. Visual properties the test
browser cannot see (safe-area insets, stacking order) are a hand check named in the spec, not a test.

Commands are extracted from `findraco/api/pom.xml` (Maven wrapper, failsafe+jacoco bindings) and `findraco/web/package.json` scripts; the frontend rows match the Gate Check Commands of `.specs/features/frontend-standards/tasks.md`.

## CI and Local Gates

- **Local (husky, `findraco/web/.husky/`, STD-03):** `pre-commit` runs `lint-staged` (ESLint on staged frontend files); `commit-msg` runs `python3 .claude/skills/tlc-spec-driven/scripts/check_commit.py` (Conventional Commits). `--no-verify` skips them; CI does not.
- **CI (`.github/workflows/ci.yml`, STD-03):** the `changes` job diffs from the last green run on the branch (not the previous push, so code a failed run rejected is tested again) and runs each app job only when that app changed: docs (`.specs/`, `.claude/`, `*.md`) touch neither, `findraco/web/**` and `findraco/api/**` their own, anything else (root config, lockfile, workflow, compose) both; dispatch, a first run or a force push run both. `frontend` job — pnpm, Playwright browser (cached), `pnpm lint`, `pnpm build` (`tsc`) and the sibling gate over the whole tree on every run; with a usable base, only the `unit` and `storybook` tests that import a file changed since it (`vitest run --changed <base>`), with `tooling` (Vitest's related-file walk fails with `EISDIR` on its `eslint` import) and `critical` with coverage always whole; a change to a file tests depend on without importing it (theme CSS, `vite.config.ts`, `src/test/**`, `.storybook/**`, `package.json`, the lockfile, `scripts/testTable.ts`) reruns everything (`forceRerunTriggers`); without a usable base, `pnpm test`. A weekly run (Mondays 06:00 UTC, on `main`) and every manual dispatch run the full suite and never deploy; a failure ends the run red and GitHub emails it; `backend` job — Temurin 25, `./mvnw -B verify` (every `*Test`, every `*IT` on Testcontainers through the runner's Docker, and the JaCoCo gate).
- **Deploy:** the `deploy` job `needs` `changes`, `frontend` and `backend` (each passed or skipped as unchanged); runs only on `main` when some app changed; one at a time; a head guard skips it when the tested commit is no longer the tip of `main`. Today `deploy.yml` still deploys every push to `main` untested.
- **Flaky tests** are fixed at the cause; retries are never added.
