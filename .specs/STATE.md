# STATE

## Decisions

### AD-001
- **Decision**: Manage all work through the `tlc-spec-driven` skill and the `.specs/` tree (upgraded to v3.3.0 on 2026-10-11).
- **Reason**: Project resumed after a gap; wanted structure and traceability that weren't used at the start.
- **Trade-off**: Upfront documentation effort before feature code.
- **Scope**: All features, both apps.
- **Date**: 2026-07-05
- **Status**: active

### AD-002
- **Decision**: Recurring/installment commitments generate concrete future `FinancialTransaction` rows sharing a `seriesId` — no statistical forecast or projection math; the existing dashboard shows the look-ahead for free.
- **Reason**: The user wants "expense X, 12 parcels" to become 12 real transactions; simpler, explainable, dashboard-compatible.
- **Trade-off**: One-off/variable spending is never anticipated; bulk rows instead of a computed view.
- **Scope**: Recurrence, dashboard. (v1's "must have an end date" was later relaxed by recurrence-model-v2's rolling 12-month window for open-ended RECURRING series.)
- **Date**: 2026-07-05
- **Status**: active

### AD-003
- **Decision**: An installment can be registered mid-way via total `N` + current parcel `k`; the generator produces parcels `k..N`, labelled `k/N`, starting at parcel `k`'s month; the implied end is shown read-only.
- **Reason**: The generator always assumed parcel 1, mislabelling or double-counting purchases already partly imported from the Nubank CSV.
- **Trade-off**: No automatic dedup against CSV imports — the user picks `k`.
- **Scope**: Installment series (backend generator, frontend form).
- **Date**: 2026-07-11
- **Status**: active

### AD-004
- **Decision**: Sharing is modelled as **Shared Plans** — a `Plan` owns transactions and categories; users join via `PlanMembership` with a role (OWNER/EDITOR/CONTRIBUTOR/VIEWER); access is two-layer (plan role × row ownership via `created_by`). Every user gets an auto-created, shareable default plan.
- **Reason**: "Share like a spreadsheet" with partial rights; a household model can't express read-only or own-rows-only.
- **Trade-off**: More entities and an authorization layer; required adopting Flyway for the destructive re-scope.
- **Scope**: All plan-scoped data (transactions, categories, dashboard), authorization.
- **Date**: 2026-07-11
- **Status**: active

### AD-005
- **Decision**: Plan-scoped requests carry the plan as a path variable (`/plan/{planId}/...`), resolved into a `PlanContext` that verifies membership; the plan stays out of the JWT.
- **Reason**: Structural scoping can't be forgotten (no cross-plan leak); switching plans needs no re-login.
- **Trade-off**: All scoped routes nested under the plan prefix; frontend query keys include the active plan.
- **Scope**: `ApiRoutes`, controllers, frontend service hooks.
- **Date**: 2026-07-12
- **Status**: active

### AD-006
- **Decision**: Deleting a plan is a soft delete (`plans.deleted_at`); dependent rows are never cascaded. Archived plans are filtered by explicit per-finder `deleted_at IS NULL`, not a global `@SQLRestriction` (which would break `membership.getPlan()` loads).
- **Reason**: A hard cascade delete was too risky; soft delete is reversible and keeps history.
- **Trade-off**: Archived rows accumulate until a purge exists (ROADMAP M4-07).
- **Scope**: Plan lifecycle, every plan read path.
- **Date**: 2026-07-12
- **Status**: active

### AD-007
- **Decision**: Line items (`TransactionItem`) are an additive child of a transaction, each with its own category; the category breakdown follows a partition invariant `spent[C] = A[C] − B[C] + I[C]` (uncategorized items and the un-itemized remainder stay on the parent category), computed in the pure `CategoryBreakdownAssembler`. Sums are loose (`0 ≤ Σitems ≤ amount`).
- **Reason**: "Cleaning vs. food inside one grocery run" needs the item to be the unit of category truth; loose sums avoid forcing full itemization.
- **Trade-off**: The category-keyed dashboard query and limit evaluation became item-aware; top-line totals never move.
- **Scope**: Transactions, dashboard category breakdown and limits.
- **Date**: 2026-07-15
- **Status**: active

### AD-008
- **Decision**: Category spend is computed per category × member from participation shares. A line item's amount is attributed to the transaction's participants in proportion to their shares, allocated in integer cents by the largest remainder method. Category settings tied to a member (per-member limits, ownership) are kept dormant when that member leaves the plan, never deleted, and apply again on rejoin.
- **Reason**: Per-member limits and owned categories need a member axis on the item-aware breakdown; penny-exact allocation keeps Σ members == category total; keeping member data matches how transactions already survive removal.
- **Trade-off**: Items cannot be assigned to one member explicitly; the proportional rule is provisional (IDEAS "Item-level splits").
- **Scope**: Category breakdown (dashboard + Categories tab), category limits, plan membership.
- **Date**: 2026-10-12
- **Status**: active

### AD-009
- **Decision**: Sessions are a 15-minute bearer JWT held in memory plus a rotating, SHA-256-hashed session token in `user_sessions`, delivered only in an `HttpOnly`, `SameSite=Strict` cookie scoped to `/api/findraco/auth`. Every other route keeps `Authorization: Bearer`. Revocation deletes rows; a session token replayed more than 30 s after rotation deletes its device chain.
- **Reason**: Expired sessions rendered empty pages and the 24h JWT forced a daily sign-in; the user wants 30-day sliding sessions with real sign-out and reset-revokes-all, which a stateless token cannot give. Chosen over a server-side cookie session to keep the bearer API, tests and Swagger unchanged.
- **Trade-off**: A session table and a renewal flow in the SPA; revocation reaches already-issued access tokens only after their 15 minutes.
- **Scope**: Authentication (backend `security/`, `SessionService`, frontend `findracoApi`, `AuthProvider`, `PrivateRoute`).
- **Date**: 2026-10-16
- **Status**: superseded by AD-036

### AD-010
- **Decision**: Frontend standards live in the frontend skills, the `CLAUDE.md` Frontend section and `.specs/codebase/`, and every checkable one is enforced mechanically (lint, gate scripts, CI). Lint is green on every `main` commit with no inline bypass: `noInlineConfig`, `ban-ts-comment`. A wrong rule changes for the whole codebase, never per file.
- **Reason**: The audit found missing and unchecked standards, not chaos, as the cause of decay; lint was red with 66 errors and ignored.
- **Trade-off**: No escape hatch; an awkward case costs a rule change or a refactor instead of one comment.
- **Scope**: Frontend (`frontend/`), skills, `CLAUDE.md`.
- **Date**: 2026-10-17
- **Status**: active

### AD-011
- **Decision**: Nothing reaches production without CI. One `.github/workflows/ci.yml` runs frontend and backend jobs on every push; `deploy` needs both plus a change filter, runs one at a time, and a head guard skips it when the tested SHA is no longer the tip of `main`.
- **Reason**: The old workflow deployed every push to `main` untested, and Portainer builds `main` at call time, not the tested commit.
- **Trade-off**: Slower deploys; a seconds-wide race remains between the guard and Portainer; a skipped deploy whose successor fails leaves production on the previous release until a fix lands.
- **Scope**: CI/CD, husky hooks.
- **Date**: 2026-10-17
- **Status**: active

### AD-012
- **Decision**: Testing model. Logic modules (a decision point, arithmetic or iteration) get sibling unit tests, gated by content and held to 90% branch coverage; visuals get stories run with a11y in error mode; flows get integration tests with real providers and only the network simulated by explicit, per-test MSW handlers. No `vi.mock` of our own modules in flow tests.
- **Reason**: Tests should fail on our defects; mocking our modules skipped the session-refresh interceptor and serialisation, and blanket "test everything" would test libraries.
- **Trade-off**: More verbose screen tests; handler factories and the gate script are code we own.
- **Scope**: Frontend tests (`src/test/`, `*.handlers.ts`, `scripts/check-siblings.ts`).
- **Date**: 2026-10-17
- **Status**: superseded by AD-015

### AD-013
- **Decision**: Every form field binds through react-hook-form `Controller`, written via `FormField`; form values hold domain types (money as `number | null`, dates as `Date`, missing as `null`), and boundary mappers (`toFormValues`, `toPayload`) convert shape and type only. Other fields are read with `useWatch` locally, never `watch()` at the form root.
- **Reason**: Masked strings in form state were undone by hand 10+ times and `watch` + `setValue` re-rendered whole forms and skipped touched/focus; one binding pattern removes per-field judgement for agents.
- **Trade-off**: One re-render per keystroke in the edited field; `FormField` is one more owned component.
- **Scope**: Frontend forms.
- **Date**: 2026-10-17
- **Status**: active

### AD-014
- **Decision**: Every frontend destination has its own route (`/overview`, `/transactions`, `/categories`, `/plans`), and its URL carries only that screen's filters; the active plan stays a `?plan=` query param. Saved filters are kept per (user, plan, screen).
- **Reason**: Tabs as a `?tab=` param mixed location with filters, so a link from another screen lost the tab's filters; a path per screen also gives PWA shortcuts and nested screens a home.
- **Trade-off**: Old `/?tab=` links land on `/overview` (not mapped); filters saved before the change reset once. The plan in the path (`/plans/5/...`) was deferred.
- **Scope**: Frontend routing, `PlanFiltersGate`, filter storage; new screens add a route, not a tab.
- **Date**: 2026-10-19
- **Status**: active

### AD-015
- **Decision**: Testing model, calibrated. A closed table maps each code kind, recognised by path and file name (`frontend/scripts/testTable.ts`), to a test kind and an amount; a module matching no row gets no test. Business rules, service hooks, URL params and shared hooks get unit tests; feature hooks none of their own; containers flow tests of their decisions only; presentational components stories that run only for states the component handles and its own `play`, the rest catalog (`!test`), every `base/` story catalog. 90% branch coverage on five critical modules only (`money.ts`, `currencyDigits.ts`, `transactionForm.ts`, `categoryForm.ts`, `findracoApi.ts`). No test of library behaviour. Keeps AD-012's flow harness: real providers, MSW only, no `vi.mock` of our modules. CI runs the affected tests on a push and the full suite weekly and on dispatch.
- **Reason**: The content-based criterion and the per-file threshold drove 1442 tests that mostly protected nothing; a path rule is mechanical, and CI time was worker overhead, not test count.
- **Trade-off**: Catalog stories can break unnoticed (`build-storybook` is not in CI); a test the import graph misses waits for the weekly run or the phase-end gate.
- **Scope**: Frontend tests, `scripts/testTable.ts`, `scripts/check-siblings.ts`, `vite.config.ts`, `ci.yml`; supersedes AD-012.
- **Date**: 2026-10-20
- **Status**: active

### AD-016
- **Decision**: Backend standards live in the backend skills, the `CLAUDE.md` Backend section and `.specs/codebase/`, and every checkable one is enforced by the build: ArchUnit (one `ArchitectureTest`), Spotless with palantir-java-format, maven-enforcer (no Lombok/MapStruct, Java 25), `-Xlint:all` with `failOnWarning`, Error Prone. No `@SuppressWarnings`; a wrong check is disabled once, project-wide. Each rule lands in the slice that makes the code comply, never red.
- **Reason**: The backend audit found missing and unchecked standards as the root cause, as on the frontend (AD-010).
- **Trade-off**: No escape hatch; Error Prone can delay a JDK upgrade until it supports it.
- **Scope**: Backend (`backend/`), skills, `CLAUDE.md`, pre-commit hook.
- **Date**: 2026-10-29
- **Status**: active

### AD-017
- **Decision**: The backend is packaged by feature (`transaction`, `category`, `plan`, `auth`, `user`, `dashboard`) plus `shared`, with layer sub-packages (`controller`, `service`, `repository`, `model`, `request`, `response`, `exception`, `config`, and `importer` in `transaction`). `shared` depends on no feature. A feature uses another only through its `service` and `model`; writes to another feature's tables go through its owner's service; aggregate reads may use a read-only repository (`extends Repository`) over the other feature's entity. One name per domain in code, tables and routes (`Transaction*`, `Category*`, `/transaction`, `/category`).
- **Reason**: Packages by type gave no boundary between domains; business rules lived on one path and not another.
- **Trade-off**: Repositories and helpers must be `public` (the boundary is ArchUnit, not the compiler); one large move.
- **Scope**: All backend code; ArchUnit rules.
- **Date**: 2026-10-29
- **Status**: active

### AD-018
- **Decision**: Every backend error is RFC 9457 `application/problem+json` with `type` `urn:findraco:problem:<slug>` from the `ProblemType` enum, plus `requestId` and `field` when one applies; field errors as `errors[{field, code, message}]`. Feature exceptions extend `DomainException`, which carries type and status, handled once in `shared.error`. Statuses are semantic (400 unreadable, 422 invalid, 409 conflicts with state, 404 outside scope, never 403 for scope). User-facing text belongs to the client (`type` → copy map); `detail` is English, for developers, without personal data.
- **Reason**: Three error formats coexisted; the frontend parsed message text; i18n and new channels need a stable identifier.
- **Trade-off**: Changing the `type` format later breaks every client; each new error needs frontend copy (the build forces it).
- **Scope**: Backend `shared.error`, every exception; frontend problem map.
- **Date**: 2026-10-29
- **Status**: active

### AD-019
- **Decision**: The OpenAPI schema is the API contract, made true by springdoc customizers (required unless `@Nullable`, `planId` as path parameter, enums as `$ref`, real success status, common problem responses) and committed as `backend/openapi.json`; an IT fails on any difference. The frontend generates its types from the committed file.
- **Reason**: Generated frontend types were wrong everywhere (all optional, `PlanContext` leaking); contract changes must show in review.
- **Trade-off**: Every DTO change regenerates the snapshot in the same commit.
- **Scope**: Backend `shared.openapi`, `openapi.json`; frontend type generation.
- **Date**: 2026-10-29
- **Status**: active

### AD-020
- **Decision**: Backend tests run on a disposable Postgres 16 Testcontainers instance (`@ServiceConnection`), locally and in CI (`./mvnw -B verify`, deploy waits for it). A closed table decides tests: entity rules and pure logic get unit tests without Spring or mocks; endpoints with a rule or guard get an IT per rule asserting status and `type`; every endpoint × role sits in one role-matrix IT; no mocks of our own classes, fakes at external boundaries (fixed `Clock`, in-memory mail).
- **Reason**: ITs ran against the shared dev database over an SSH tunnel, so CI ran 9 of 32 classes; mock-heavy tests break on refactors without a bug.
- **Trade-off**: Docker needed on the dev machine; a few seconds per run.
- **Scope**: Backend tests, CI.
- **Date**: 2026-10-29
- **Status**: active

### AD-021
- **Decision**: Backend operational configuration lives under `app.*` (including `app.jwt` and `app.cors`), bound by `@Validated @ConfigurationProperties` records that fail startup on a missing or out-of-range value; no `@Value`. Environment variable names stay stable. Operational values (rate limits, CSV bounds, series horizon and schedule, sessions) are configurable; contract values the frontend mirrors (password length, field sizes, money scale, warning ratio) stay in code.
- **Reason**: The user wants what can be tuned in config; a contract value changed only on the server would drift from the client.
- **Trade-off**: One properties record per area.
- **Scope**: Backend configuration.
- **Date**: 2026-10-29
- **Status**: active

### AD-022
- **Decision**: Reads never write. Open-ended series are topped up to today + 12 months by a daily job (also at startup) and on creation or edit; a read past a plan's generated watermark first extends that plan's series in its own transaction. Deleting one occurrence records its date in `recurrence_exceptions` (iCalendar `EXDATE`); the generator never produces an excepted date and reconciles by date. Conforms to AD-002 (materialised future rows); whether future rows become forecasts is the "Recurrence v3" feature.
- **Reason**: Every dashboard read opened a second connection with a write lock; deleted occurrences came back on the next edit.
- **Trade-off**: A job and a watermark; distributed locking needed only with several instances.
- **Scope**: Series generation, read services, dashboard.
- **Date**: 2026-10-29
- **Status**: active

### AD-023
- **Decision**: A permanent plan deletion is one `DELETE FROM plans` and every foreign key to `plans` is `ON DELETE CASCADE` (V21), so Postgres removes the plan's memberships, invitations, transactions, series definitions and categories with their children. Archiving stays the soft delete of AD-006; only "Delete now" and the daily purge (30 days after `deleted_at`) delete. This is the one exception to AD-017's rule that writes to a feature's tables go through its owner's service. `PlanSchemaIT` fails when a foreign key to `plans` lacks the cascade, so a future plan-scoped table cannot escape the purge.
- **Reason**: Closes the AD-006 trade-off (archived rows accumulate) and ROADMAP M4-07; a database cascade cannot leave orphans, while an application-side cascade would need an edit with every new table.
- **Trade-off**: A raw `DELETE` on `plans` outside the service removes everything scoped to it; recovery is a restore from the daily `pg_dump`.
- **Scope**: `plans` foreign keys, `PlanService`, `PlanPurgeJob`.
- **Date**: 2026-11-03
- **Status**: active

### AD-024
- **Decision**: The interface has two languages, `en` (source) and `pt-BR`, through i18next + react-i18next with bundled, typed resource files (`frontend/src/i18n/*.json`). "English only" covers code, specs and translation keys; interface copy lives in the resource files. A literal interface text in a component fails lint (`i18next/no-literal-string`), a key missing in one language fails the parity script. The language is the device's until the user saves one on the account; dates format with the language and the device region, money stays `R$ 1.234,56`.
- **Reason**: A plan member does not read English (user, 2026-11-05); mechanical gates keep a new text from shipping in one language.
- **Trade-off**: Every new text costs a key in two files; generated keys from the one-off codemod read mechanically.
- **Scope**: Frontend copy, dates, `CLAUDE.md` General rule, `users.language`, the reset e-mail.
- **Date**: 2026-11-05
- **Status**: active

### AD-025
- **Decision**: Forecast vs actual is derived, never advanced by a job: each transaction stores `confirmation` (`BY_DATE`, `REQUIRED`, `CONFIRMED`); it is actual when `CONFIRMED`, or `BY_DATE` with its date on or before the reader's today (the user's saved time zone). A series' "Requires confirmation" flag (default on for new series) stamps its occurrences; toggling it rewrites only occurrences still forecast. A confirmed occurrence is a record: series edits leave it untouched, except the occurrence being edited. Answers the question AD-002 and the 2026-10-29 recurrence decision left open; materialised rows stay.
- **Reason**: Variable bills need their real amount, and the month must show what happened apart from what is expected (user, 2026-11-05, `actual-vs-forecast/context.md`).
- **Trade-off**: Every read that counts or labels needs the reader's today; series reconcile skips confirmed rows, so a rename does not reach them.
- **Scope**: Transactions, series generation and edit, dashboard summary.
- **Date**: 2026-11-05
- **Status**: active

### AD-026
- **Decision**: Third-party OAuth clients (the Claude MCP connector) get tokens from the backend itself as authorization server (Spring Security 7 Authorization Server) and register only through Client ID Metadata Documents: a `client_id` is an HTTPS URL under an allowlisted prefix, fetched and validated by our own `RegisteredClientRepository`; Dynamic Client Registration stays off. The MCP endpoint is a resource server inside the backend (Spring AI 2.0, Streamable HTTP).
- **Reason**: Claude prefers CIMD, the MCP spec deprecates DCR, Spring's DCR had a recent CVE and Spring has no native CIMD; a pre-1.0 community library in the auth path was refused, and moving auth out (Keycloak, managed IdP) means migrating every account (user, 2026-11-08).
- **Trade-off**: A few hundred lines of our own OAuth client code to keep; only allowlisted clients can connect. Revisit with "evaluate a managed IdP" (ROADMAP): swapping the issuer leaves the MCP tools untouched.
- **Scope**: `auth` (authorization server, client repository), `mcp`.
- **Date**: 2026-11-08
- **Status**: active

### AD-027
- **Decision**: When the period arrows land on a range that equals a preset resolved against today (This month, Last 3 months, Last 6 months, This year), the selection is stored as that preset, not as an absolute range. Any other arrow-reached range stays absolute and is restored as that fixed range. Amends the `period-navigator` persistence row (2026-10-31, "keep the last month viewed").
- **Reason**: Stepping ‹ then › left the screen pinned to the current month as a fixed range, so in a later month it still opened on the old one. User, 2026-11-17, asked "When the arrows land exactly on a preset range (for example the current month), should it be saved as the preset?", chose "Yes, save as preset".
- **Trade-off**: A month reached by the arrows that happens to be the current one now follows the calendar; reaching it on purpose and expecting it to stay is no longer possible.
- **Scope**: `utils/periodParams`, `PeriodNavigator` callers (Overview, Transactions).
- **Date**: 2026-11-17
- **Status**: active

### AD-028
- **Decision**: Deleting transactions moves them to a per-plan trash for 30 days. Each delete action is one `transaction_deletions` row; trashed `transactions` and a series deleted whole (`recurrence_definitions`) point at it through `deletion_id` with `ON DELETE CASCADE`, and the deletion records what it changed on the series (EXDATE added, previous end or parcel count) so restore undoes it as one action. Finders filter `deletion_id IS NULL` explicitly (AD-006), except importer dedup and category reassignment, which see trashed rows. Both DELETE routes answer `200 { deletionId }`. A daily job purges deletions older than 30 days.
- **Reason**: ROADMAP 1.0 "data safety": a delete was physical with no timestamps, and the MCP is about to be able to delete (DESIGN-PLAN R1, R9). User, 2026-11-18, delegated the phase 1 decisions ("Sozinho, sem me chamar pra nada").
- **Trade-off**: Every new transaction finder must remember the filter; restore of a series edited since the deletion is refused (409) instead of merged.
- **Scope**: `transaction` (service, repositories, new trash service and purge job), `dashboard` and `category` read repositories, `plan` (Plans screen trash section), frontend delete toasts.
- **Date**: 2026-11-18
- **Status**: active

### AD-029
- **Decision**: The MCP connector may attribute a transaction to named plan members: `create_transaction` takes `attributedTo` (member names), one name puts the whole amount on that member and two or more split it equally with the app's cent allocation. Exact or custom splits, series and items stay out of the MCP. Reverses the mcp-connector rule "no splits from the connector" (AD-026 scope). The transactions list (REST and MCP) gains `status` (ACTUAL, FORECAST, PENDING, derived against the reader's today) and `uncategorized` filters, and the MCP gains `delete_transaction` (to the trash, AD-028) and `restore_deletion`.
- **Reason**: Claude is the owners' main capture channel and they pool money (owner answers, 2026-11-17), so "a farmácia foi da Marina" and "dividimos o mercado" are the common spoken cases; typing them in the app afterwards defeats the channel. User, 2026-11-18, delegated the phase 1 decisions ("Sozinho, sem me chamar pra nada").
- **Trade-off**: A misheard name attributes to the wrong member (mitigated: an unknown or ambiguous name is refused with the member list); an equal split is the only split Claude can make.
- **Scope**: `mcp` (tools, member resolver, responses), `transaction` (list filter, `TransactionFilter`), `backend/openapi.json`.
- **Date**: 2026-11-18
- **Status**: active

### AD-030
- **Decision**: A transaction may carry a movement `kind` (`transactions.kind`: TRANSFER, CARD_BILL_PAYMENT, SAVINGS, REFUND; null = normal). The three neutral kinds count in no income, expense, result, trend, person breakdown, category total or limit, carry no category or items and exactly one participant; the dashboard reports them as `neutralOut` / `neutralIn`. REFUND is a CREDIT with an expense category that subtracts from that category, the period's expenses and its participants' spending. The import stores "Pagamento de fatura" as CARD_BILL_PAYMENT; Pix between members and older rows are proposed in a review list and applied by a member (applying drops category, items and split). Series carry no kind.
- **Reason**: card purchases sent through Claude and the imported bill payment counted twice, Pix between the owners inflated both totals, savings counted as spending, and a friend's payback counted as income (owner answers 2026-11-17, 2026-11-19, 2026-11-20).
- **Trade-off**: a kind instead of a third `TransactionType` keeps the money's direction; linking both sides of a transfer and account balances wait for R7 accounts.
- **Scope**: `transaction` (entity rules, import, review endpoints, list filter), `dashboard`, `category` spending, `mcp` tools, frontend form, list, overview, `backend/openapi.json`.
- **Date**: 2026-11-20
- **Status**: active

### AD-031
- **Decision**: Daruma is a second product inside the findraco deployable: package root `com.lcs.daruma` with zero imports to or from `com.lcs.findraco` (ArchUnit), its own Postgres schema `daruma`, its own database role and its own Flyway history (`db/daruma`), and its own non-default DataSource and transaction manager (`@DarumaTransactional`).
- **Reason**: the spec keeps the two products' data and code separable (a later split is a package move), and one deploy and one database host were chosen to keep v0 small (D1, design "Package layout"). Spike T0 (2026-12-03) confirmed the second DataSource and transaction manager coexist with findraco's JPA ones.
- **Trade-off**: shared fate on deploy (a Daruma startup failure stops findraco); the split trigger is in design D1.
- **Scope**: `backend` (`com.lcs.daruma`, `db/daruma`, `ArchitectureTest`), `docker-compose.yml`, ops script `backend/scripts/daruma-roles.sql`.
- **Date**: 2026-12-03
- **Status**: superseded by AD-038

### AD-032
- **Decision**: The authorization server issues per-resource access tokens: a resource registry (`app.oauth.resources`, default `findraco`), the audience taken from the grant's stored `OAuth2AuthorizationRequest` (so refresh keeps it), `invalid_target` for an unknown or mismatched resource and `invalid_scope` for scopes outside the resource's set. First-party sessions carry an audience (`user_sessions.audience`: `findraco` or `daruma`) and a refresh never crosses audiences.
- **Reason**: Claude must connect to Daruma's MCP and to findraco's with different audiences and scopes through one issuer, and the Daruma PWA signs in on its own host without a redirect to findraco (DARUMA-04). Spike T0 confirmed the customizer reads the stored request on code and refresh grants.
- **Trade-off**: findraco's connector sees no change (default resource), but `auth` now knows a second resource.
- **Scope**: `auth` (`AuthorizationServerConfig`, `CimdRegisteredClientRepository`, `SessionService`, `AccountSessionController`), `V36` migration.
- **Date**: 2026-12-03
- **Status**: superseded by AD-036 and AD-037

### AD-033
- **Decision**: Daruma's front has a design system: semantic colour tokens (one meaning each, distinct values, WCAG-checked by a test reading `daruma-web/src/index.css`), a type scale whose role decides the font (Pixelify Sans only for display, headline, title and stat at 24 px or more, weight 400, no ligatures, no synthetic bold; Nunito with tabular digits everywhere else), a 4-px spacing scale enforced by lint, a `--px: 2px` pixel unit, pixel icons, and documented components in `daruma-web/src/components/` with a README. Its living reference is Storybook 9 with the vitest addon and a11y in error mode, the same setup as `frontend`; every component under `src/components/` has a story.
- **Reason**: the 2026-12-07 UI review traced most findings to the absence of a system (pixel digits under 24 px, red with four meanings, spacing drift), and Lucas asked for "um design system ... tipografia bonitinha com os tokens de tamanho".
- **Trade-off**: the daruma-web test run gains a browser project (Chromium via Playwright) and its CI job installs it.
- **Scope**: `daruma-web` (tokens, `components/`, `.storybook/`, `eslint.config.js`, `vite.config.ts`), `.github/workflows/ci.yml`; lifts daruma-v0 D15's "no Storybook in v0" and supersedes daruma-habitos U22 for numbers under 24 px.
- **Date**: 2026-12-07
- **Status**: active

### AD-034
- **Decision**: The check-in's sleep rating is read in the direction of its words at the boundary: `sleepQuality` (API) and `qualidade_sono` (MCP) mean 1 = péssima … 7 = muito bem, and the backend stores and computes with `8 − x`, so `checkin_facts.sleep_quality` keeps the Hooper direction (1 = muito bem) and every stored row keeps its meaning without a migration. Answers convert back. Estresse, Fadiga and Dor keep 7 = máximo; "como acordou" keeps 5 = ótimo.
- **Reason**: the two sleep scales of the same morning ran in opposite directions (review UX-1/DN-1); Lucas chose "o número cresce junto com a palavra do rótulo".
- **Trade-off**: the stored column and the wire field mean opposite things; the conversion lives in one place in `checkin`.
- **Scope**: `checkin` (request, response, service), `mcp` `registrar_checkin`, the PWA check-in form, `daruma-openapi.json`.
- **Date**: 2026-12-07
- **Status**: active

### AD-035
- **Decision**: Energia (Rules v4) counts each unrecorded night of its 14-night window, from the player's first recorded v1 night on, with the mean debt of the recorded v1 nights in that window; nights before the first record add no debt and "sem dados" still holds with no record in the last 7. Supersedes daruma-habitos U7's "unrecorded nights add no debt" and H48's neutrality for Energia only.
- **Reason**: with neutral unrecorded nights, recording a good 7 h 15 night lowered Energia (83 → 81), so skipping the record paid (review DN-11); Lucas chose "noite sem registro conta como a tua média das noites registradas".
- **Trade-off**: an unrecorded night now has a cost tied to the player's own history; Fadiga's unrecorded factor and every other neutral rule stay.
- **Scope**: `character.model.StatusEngine`, `Rules`, the golden test, the Energia reason.
- **Date**: 2026-12-07
- **Status**: active

### AD-036
- **Decision**: findraco and Daruma are full BFFs of the central `account` (OpenID Provider): each API is a confidential OIDC client, holds the `account` tokens server-side and gives the browser only an HttpOnly, SameSite=Lax session cookie of its own app (Spring Session JDBC, 30-day sliding) plus a CSRF token. `/api` takes no bearer token; `/mcp` stays a stateless resource server for `account`-issued JWTs of its own audience. Signing out of an app signs out of that browser's account session and every app session from it, like Google (RP-initiated logout + OIDC back-channel logout). First-party refresh tokens are reused and refreshed single-flight per session; `invalid_grant` ends the session, a network failure keeps it.
- **Reason**: one sign-in across apps (central-account) and the user's choice of no tokens in the browser (2026-12-08), over a token-mediating backend and a public SPA client.
- **Trade-off**: both SPAs' API clients, CSRF handling, every bearer-based IT helper and both OpenAPI contracts change.
- **Scope**: findraco and Daruma APIs and webs, `libs/bff-session`. Supersedes AD-009 and the first-party session half of AD-032.
- **Date**: 2026-12-08
- **Status**: active

### AD-037
- **Decision**: `account` owns credentials and the canonical identity (`id`, `email`, `name`); each app keeps a local profile row keyed by the account's `sub`, upserted at every sign-in. Ids are preserved from findraco's `users`. The authorization server, CIMD client registration and per-resource audiences (AD-032's resource half) move to `account` unchanged.
- **Reason**: findraco reads names and e-mails in about 40 classes and its FKs point at `users`; a local row keeps them.
- **Trade-off**: a name or e-mail change at `account` reaches an app at the next sign-in.
- **Scope**: `account/api`, findraco `user`, Daruma `players`.
- **Date**: 2026-12-08
- **Status**: active

### AD-038
- **Decision**: the monorepo holds three apps, each `<app>/api` and `<app>/web` (`account`, `findraco`, `daruma`), plus `libs/` and a parent `pom.xml` with the shared build standard; each app has its own process, container, Flyway history, OpenAPI contract, ArchUnit test and CI job, and imports nothing from another app.
- **Reason**: Roadmap A1 (2026-12-08): a findraco deploy or failure must not stop Daruma or sign-in; one repo kept by the user's choice.
- **Trade-off**: paths move repo-wide (CI, Docker, docs, skills).
- **Scope**: repository layout, `.github/workflows/ci.yml`, one Portainer stack per app. Daruma moves to its own database and role (user, 2026-12-08). Supersedes AD-031.
- **Date**: 2026-12-08
- **Status**: active

### AD-039
- **Decision**: Daruma's Evolução shows each exercise's estimated 1RM in kg ("força estimada"), always with its error margin, per session, with a 60-day best line; records become a per-rep-count table without dominated rows. Reverses the Força-progressão goal "no screen or tool shows an estimated 1RM in kilograms" and its heaviest-load progress chart.
- **Reason**: Lucas (2026-12-15): "Vamos ter então uma visão de progresso da 1RM, com um gráfico que mostra os pontos com as margens de erro"; the margin makes the estimate honest.
- **Trade-off**: an estimate in kg can be read as a lift done; the label and margin carry that.
- **Scope**: Daruma Evolução page, ver_treino narration, the Ficha's records panel.
- **Date**: 2026-12-18
- **Status**: active

## Handoff

- **Run**: 2026-11-18/19. Design refactor plan: `.specs/project/DESIGN-PLAN.md` (owner answers, phases 0–7, R17 contacts). Phases 0 and 1 shipped: the stacked PRs #35–#39 merged into their bases, so #40 (`feat/neutral-movements` → `main`) carried them; merged 2026-11-20, deploy green, production at `1.0.0-beta.36` with V27–V29. Stack branches deleted locally and on GitHub (2026-11-22).
- **Owner to do**: Transactions → "Revisar movimentos": apply the proposed card bills and Pix between the owners; until then old rows count as before.
- **Owner decisions built**: trash restore refused only when it would bring back stale data ("Só bloquear se a série mudou", "Permitir"); rows shared with a former member stay editable ("Se o plano é meu, por que eu não poderia editar?"); R3 neutral movements (AD-030).
- **Next**: R18 change the day of a series (owner 2026-11-22: important, "gera inconveniência"; today a series edit drops `startDate` with a 200 and the form hides the date), then phase 2 foundations, one UX topic at a time; R17 contacts and import review come in phase 3.
- **Environment lessons**: each git worktree needs its own `pnpm install --offline --frozen-lockfile` (never symlink node_modules); never run two maven builds in the same `backend/` (a Verifier's throwaway test broke a `check_proofs` run); the local walk stack is Postgres on 5434 + `java -jar` on 3000 + `vite preview` with `VITE_FINDRACO_API_URL`.
- **Running locally**: nothing.
- **Still open from before**: first-connect MCP 403 (needs VPS logs); Dependabot #24/#25/#16/#30/#31/#32; release tags; prod DB password rotation; new-user default time zone (R12).
