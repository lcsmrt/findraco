# Roadmap

**Current Milestone:** M5 — Capture Every Day (post-MVP refinement)
**Status:** M1–M3 ✅ SHIPPED; M4 Shared Plans P1 + Expense Items P1 ✅ SHIPPED; Rebrand finSight → findraco ✅ SHIPPED 2026-10-11 (both themes verified in prod). M5-03 Filter persistence ✅ SHIPPED 2026-10-11. **Priorities reset 2026-10-11:** filter persistence, categories revamp and a Claude MCP connector come first; the MCP connector makes Claude the chat-capture channel, so WhatsApp is parked.

**Priorities reset 2026-11-06 (user):** (1) the Claude MCP connector (M5-05) is the next feature; (2) close what already started and is still open (Dependabot majors, release tags, Expense Items P2/P3, the prod DB password rotation); (3) daily use with small fixes as they come up (the 1.0 trial period); (4) brand and design polish. CSV work is paused: CSV-to-forecast reconciliation and broader CSV sources (M4-09). The round-2 UX topics go under (3) and (4). PWA (M5-07), mobile navigation (M5-09) and i18n (M5-10) shipped.

> **Raw ideas bucket:** See [`IDEAS.md`](./IDEAS.md) for a separate, non-canonical collection of future product ideas captured during brainstorming. Those ideas are not yet triaged or committed; review and migrate only the accepted ones into this roadmap.

---

## 1.0 Release Criteria (draft, user, 2026-10-19)

Leaving beta means "you can rely on it every day, without a backup spreadsheet". 1.0 ships when all hold:

1. **Daily use on the phone without friction**: mobile navigation (M5-09, shipped), PWA (M5-07, done 2026-11-01), period navigator (M5-06, done 2026-10-31).
2. **Data safety**: no known bug that loses or corrupts data; backups exist and a restore has been tested (✅ 2026-10-31: daily `pg_dump` on the VPS, 7 kept, `findraco/api/scripts/backup-db.sh`, restore tested; the provider's weekly VPS backup covers losing the machine; off-VPS copy deferred); permanent plan deletion with retention (M4-07).
3. **A settled base** (✅ 2026-10-31, `backend-standards` shipped): backend standards review and the ProblemDetail error-contract migration done, so later changes are features rather than restructuring.
4. **A trial period**: a stretch of using only findraco with no serious bug found.

Not required for 1.0: the Claude MCP connector (M5-05) and invoice import (M5-01). They add features, not trust. Criteria get adjusted as we go.

## Prioritized Backlog (MoSCoW)

Features are grouped by user-facing goal and tagged with their source milestone/track. Ordering inside a bucket is the suggested delivery sequence.

### Must have (next milestone candidates)

| # | Feature | Why | Source |
| - | ------- | --- | ------ |
| M5-04 | **Categories revamp** ✅ SHIPPED 2026-10-13 (UAT passed 2026-10-16) | Categories get their own tab; explore subcategories (parent/child) and per-person categories. Scope to be shaped in spec. | User — 2026-10-11 |
| M5-05 | **Claude MCP connector** (spec: `.specs/features/mcp-connector/`; prod needs the signing key and `OAUTH_*`/`MCP_RESOURCE` vars, see `DEPLOY.md`) | Remote MCP server so Claude can read and modify plan data from chat — "the chat where I send things"; replaces WhatsApp capture for now. | User — 2026-10-11 |
| M5-06 | **Period navigator (month)** ✅ SHIPPED 2026-10-31 (UAT passed) (spec: `.specs/features/period-navigator/`) | Prev/next arrows step one month; clicking the current month opens a custom-range picker. Later: step by quarter/semester/year when that granularity is selected (parked 2026-10-11 — start with month only). | User — 2026-10-11 |
| M5-07 | **PWA (installable)** | Make the web app installable on the phone (manifest, icons, service worker; offline read and push later). Builds on the mobile-first layout of the categories UX round. | User — 2026-10-12 |
| M5-08 | **Session persistence** ✅ SHIPPED 2026-10-16 (UAT approved) (spec: `.specs/features/session-persistence/`) | An expired session shows empty pages instead of redirecting to login, and the 24h JWT forces a sign-in every day. Fix the expiry handling and add renewable 30-day sessions. | User — 2026-10-16 |
| M5-09 | **Mobile navigation** (spec: `.specs/features/mobile-navigation/`) | Bottom bar on the phone (Overview · Transactions · + · Categories · Plans), global add from any screen, Plans as a destination; desktop tabs mirror it. First topic of the second categories UX round (one topic at a time). | User — 2026-10-16 |
| R18 | **Change the day of a series** (`DESIGN-PLAN.md` Track 5, first item of phase 2) | A series edit cannot move its day and the API drops the new `startDate` without an error; moving a series from the 16th to the 18th means editing each occurrence. | User — 2026-11-02, raised to important 2026-11-22 |
| M4-03 | **Expense Items P2** | Quantity input + itemized indicator in the transactions table; closes the visible gap left by P1. | M4 deferred |
| ~~M4-04~~ | ~~**Expense Items P3**~~ | **Dropped (user, 2026-11-17):** a recurring purchase is rarely itemized the same way twice, so copying items across occurrences would create rows to correct, not save work. See `DESIGN-PLAN.md` Track 5. | M4 deferred |

### Should have (high value, slightly later)

| # | Feature | Why | Source |
| - | ------- | --- | ------ |
| M5-01 | **Invoice (NF) import / reader** | Eliminates typing purchases manually; partly covered once Claude can read a receipt and create transactions via MCP (M5-05). | New — M5 |
| M4-05 | **Server-sent invite emails** | Removes the manual link-copy step from Shared Plans; needed for real multi-user adoption. | STATE.md deferred |
| M5-10 | **Internationalisation (i18n)** | User plans it soon (2026-10-16): UI copy in more than one language, number/date/money formatting by the viewer's locale, money in the plan's currency. The frontend standards route all money formatting through one source (B6), so screens do not change. | User — 2026-10-16 |
| M4-06 | **Alerts / notifications** | Warn when balance goes negative or a category limit is projected to break; turns the dashboard from informative to actionable. | M4 deferred / Future |
| M4-07 | **Permanent plan deletion + retention** | Soft-delete is done; owners need a real purge (and possibly restore) affordance. | STATE.md deferred |
| M4-08 | **Recurring intervals beyond MONTHLY** | WEEKLY/BIWEEKLY/YEARLY support; small UX unlock once the recurrence model is solid. | M4 deferred |

### Could have (nice to have, low urgency)

| # | Feature | Why | Source |
| - | ------- | --- | ------ |
| M5-11 | **Evaluate a managed identity provider** (Clerk, WorkOS, Descope…) | Would bring Google sign-in, MFA, a sessions screen and native CIMD at once, at the cost of migrating every account off the VPS; decide together with Google sign-in. AD-026 keeps the MCP tools independent of the issuer. | User — 2026-11-08 |
| M4-09 | **Broader CSV / bank import sources** | Reduce Nubank-only lock-in; depends on having a robust parser first. | Future |
| M4-10 | **Dashboard "what-if" / budgets** | Let users simulate the impact of a future purchase against limits. | Future |
| — | **More frontend unit coverage** | Extend the established test harness to remaining forms/hooks. Low risk, incremental. | CONCERNS.md |

### Won't now (explicitly parked)

| # | Feature | Why parked |
| - | ------- | ---------- |
| — | Statistical forecasting / averages | Superseded by AD-002's deterministic materialized-rows model; revisit only if user explicitly asks for projections. |
| — | Open-ended installments | Installments are bounded by definition; the need is covered by in-progress installments (RECUR-10). |
| M5-02 | WhatsApp quick-capture bot | Superseded for now by the Claude MCP connector (M5-05) as the chat-capture channel; revisit if Claude-based capture falls short. |
| — | Native mobile app | WhatsApp capture gives 90% of the mobile value without a separate app build. |

## Open Todos

Operational follow-ups that aren't features (moved from the old `STATE.md` on 2026-10-11).

- [ ] **Rotate the prod DB password of the `dev` Postgres user** — leaked through the public Actions log of every deploy from 2026-07-25 to 2026-10-11 (fixed in `589acf0`, logs deleted). Waiting on a talk with Iuri; then update `SPRING_DATASOURCE_PASSWORD` in the `findraco` stack and redeploy. `JWT_SECRET_KEY` and the Gmail app password were already rotated 2026-10-11.
- [x] Run `PasswordRecoveryIT` (`./mvnw verify`, tunnel up) — written 2026-10-11; passed in the full `./mvnw verify` on 2026-10-12.
- [ ] Migrate `.specs/features/*` specs to the v3 skill format (EARS ACs, `## Assumptions & Open Questions`) when they're next touched — `validate_spec.py` flags the old format.
- [x] **Local dev database instead of the SSH tunnel** (user, 2026-10-12; user already runs a local Docker Postgres, 2026-11-05) — Postgres 16 in Docker via a dev-only compose file (port 5433, so it doesn't clash with the tunnel on 5432); two databases: `dev_finsight` for the running app and `test_finsight` for the `*IT` suite, so `./mvnw verify` stops wiping the data used for manual testing (update `DISPOSABLE_DATABASES` in `AbstractIntegrationTest` to the test DB only); a committed seed script (owner + editor accounts, parent/child categories, per-member limits, an owned category, a month of transactions). Prod has the same Postgres major (16). Quick task; do after the categories UX round. Also unblocks the frontend E2E smoke tests (frontend-standards F2).
- [x] **Backend standards review** (user, 2026-10-17; shipped 2026-10-31 by `.specs/features/backend-standards/`) — audit and reinforce backend standards, as done for the frontend (`.specs/features/frontend-standards/`). Must include the prerequisites of frontend-standards STD-13 (generated API types): a springdoc customizer marking `*ResponseDto` fields required unless `@Nullable`, renaming nested DTO classes that collide with request DTOs (`ItemDto`, `ParticipantDto`), a DTO name-collision test, and better DTO names. See `design.md` decision 10. Also fix stale backend paths in `.specs/codebase/STRUCTURE.md` and `TESTING.md` (`com/lcs/finsight`, `/api/finsight` → `findraco`).
- [x] **Frontend test audit & calibration** (user, 2026-10-19) — the user was surprised by ~1390 tests (751 unit, 459 stories, ~180 tooling). Classify each test/story as "protects real behaviour" vs "redundant/trivial" and cut only the latter, with numbers per area before cutting. Suspected fat: multiple stories per `base/` primitive (variant showcases) and the per-file 90% branch threshold forcing tests of trivial branches. Also: mobile-navigation (2026-10-19) cost ~580k tokens over 21 tasks with a full gate on many of them; the gate policy in `TESTING.md` now runs the full gate once per phase. Apply the same "test only what would really break" criterion when cutting. Criterion includes CI cost if the repo goes private (Free plan: 2,000 min/month; a push to main bills ~10 min, ~6 of them the frontend job, 4 of which are the test step). Done by `.specs/features/test-calibration/`.
- [ ] **Release tags** (user, 2026-10-19) — tag each release (`v1.0.0-beta.N`) on the commit that ships it, so the version shown in the app maps to a commit. Until then the version is bumped by hand on every push that ships a fix or change (CLAUDE.md); 1.0.0-beta.11 counted one beta per delivery since beta.3 (M3, rebrand, filter persistence, password recovery, categories revamp, session persistence, frontend standards, mobile navigation).
- [x] **CI: run only affected tests** (user, 2026-10-19) — `vitest run --changed <github.event.before>` (needs enough checkout depth); `forceRerunTriggers` for theme CSS, `vite.config.ts`, test setup, Storybook config and `pnpm-lock.yaml`; lint, build and `check-siblings` keep running in full; weekly scheduled + manual (`workflow_dispatch`) full-suite run as the safety net. Expected: frontend job ~5 → ~1.5–2 min on a typical push. (Per-app skip done 2026-10-19: `changes` diffs from the last green run and gates each app job.) Do before the test audit. Done by `.specs/features/test-calibration/`.
- [x] **Lint: close the logic-cap hole (frontend-standards residual R1)** (user, 2026-10-19) — `local/component-logic-cap` only treats a PascalCase function as a component if it contains JSX, so a component returning a module-level render helper (`return renderSummary(data)`) escapes the 60-line cap. Fix: any PascalCase function in a `.tsx` counts as a component; add the escaping case to `componentLogicCap.test.ts`. No current code hits it (checked 2026-10-19).
- [x] Low priority (removed by backend-standards BST-15 AC 10): backend dotenv filename is `.env.${spring.profiles.active:.local}` → resolves oddly (`.env..local`) with no active profile; confirm how `.env` is actually loaded locally.

---

## M1 — Track & Understand (shipped)

**Goal:** A user can import real bank data and understand where money went.
**Target:** Complete (baseline of the existing codebase).

### Features

**Authentication** - COMPLETE

- Register, login (JWT), profile
- Password recovery via emailed reset link — shipped 2026-10-11 (`.specs/features/password-recovery/`)
- Per-user data scoping

**Transactions** - COMPLETE

- CRUD with filter / sort / pagination
- Nubank CSV import with `externalId` dedup

**Categories** - COMPLETE

- CRUD with per-category `spendingLimit`

**Dashboard** - COMPLETE

- Total income / expenses / net balance
- Category breakdown vs. limits
- Monthly trend (income vs. expenses)

---

## M2 — Look Ahead (shipped 2026-07-16)

**Goal:** A user can see upcoming bills and money-left in the existing dashboard, by registering commitments once.

### Features

**Recurring & Installment Transactions** - COMPLETE (E2E-verified 2026-07-16)

- Register a commitment as installment (N parcels) or recurring, with a bounded start–end
- Generate one concrete transaction per occurrence across the range (deterministic, no projection math)
- Group occurrences under a `seriesId` so a series can be viewed/deleted together
- Look-ahead comes for free: generated future-dated transactions flow into the existing dashboard unchanged
- **In-progress installments** (RECUR-10, specced 2026-07-11): register an existing installment by total count `N` + **current parcel `k`**, generating only `k..N` forward (labelled "k/N") with the current parcel's month as the start; `k=1` is the original behaviour. Fixes the "always assumes the first parcel" behaviour and lets the user avoid double-counting parcels already imported from the Nubank CSV. Implied end shown read-only. See STATE.md AD-003.

---

## M3 — Trust the Data ✅ SHIPPED 2026-08-01

**Goal:** Make the foundation safe to evolve as forecasting grows.

### Features

**Schema migrations** - SHIPPED (adopted during the Shared Plans track, 2026-07-11 — see STATE.md AD-004/AD-006; real DB currently at Flyway V9)
**Test foundation** - SHIPPED 2026-07-17 (`.specs/features/test-foundation/`) — backend integration harness (10 `*IT` classes covering split/dashboard/authz/auth/tx-CRUD/series-edit/migrations/CSV-import/invitations; later moved off Testcontainers onto the `dev_finsight` DB, 2026-07-25) + a JaCoCo floor on 3 invariant classes + a frontend `unit` vitest project (forms + a service hook) + a Base UI compound-component interaction guard. Found and later fixed 2 real pre-existing bugs (STATE.md B-002, B-003).
**Recurrence Model v2** - SHIPPED 2026-08-01 (`.specs/features/recurrence-model-v2/`). Retired the legacy free-text `frequency` field via a Flyway `DROP COLUMN` migration (closes B-001) and shipped open-ended RECURRING series with a rolling 12-month horizon, lazy dashboard top-up, and bound/stop via series-edit. Backend **62 unit + 72 integration tests green**; frontend **42 tests green**; T11 API-driven E2E passed.

---

## M4 — Share ✅ P1 SHIPPED; refinements in backlog

**Goal:** People can track finances together in a shared space, each with their own login and controlled access.

### Features

**Shared Plans** - P1 SHIPPED 2026-07-12 (spec.md + context.md, 2026-07-11 — see STATE.md AD-004)

- Introduce a **Plan** as a shareable container that owns transactions and categories (spreadsheet-style sharing), replacing direct `user → transaction` ownership with `plan → transaction` + a `created_by` attribution
- Every user gets an auto-created **personal plan**; existing transactions and categories migrate into it (nothing lost)
- Invite others into a plan **by email and by link** (with accept) at a chosen role
- **Two-layer access control**: plan role (Owner / Editor / Contributor / Viewer) × row-level ownership — a Contributor edits only what they created; everyone sees everything; only the Owner manages members/categories/plan
- Shared categories with a **plan-total** spending limit; dashboard shows **combined + per-person** breakdown
- **M4 refinements still open**: server-sent invite emails (links are still copy-pasted today), permanent plan deletion/retention beyond the current soft-delete

**Transaction Line Items ("Expense items")** - P1 SHIPPED 2026-07-15 (see `.specs/features/expense-items/` + AD-007); P2/P3 planned

- Break a transaction into **line items**, each with its own category + amount (additive `TransactionItem` child of `FinancialTransaction`, mirrors `TransactionParticipant`)
- The dashboard **category breakdown** becomes item-aware (Partition Invariant: `spent[C] = A[C] − B[C] + I[C]`); top-line totals unchanged — answers "cleaning vs. food in one grocery run"
- **Loose** sums (remainder → parent category), items on both DEBIT and CREDIT, independent of the participant/split axis, no new authz gate
- Sequenced AFTER Shared Plans + Expense Splitting (per AD-004). **P1 (T1–T10) executed & E2E-verified 2026-07-15.** Still planned: **P2** (quantity input, itemized indicator in the transactions table) ~~and **P3** (items replicated across recurring/installment series occurrences)~~ (P3 dropped 2026-11-17)

---

## M5 — Capture Every Day (current)

**Goal:** Remove the friction of getting a real-world expense into findraco, so the ledger stays complete without manual typing.

**User insight (2026-08-01):** the highest-value next step is making day-to-day capture effortless — reading invoices (NFs) and allowing quick notes via WhatsApp.

### Candidate Features

**M5-01 — Invoice / NF import**

- Accept a PDF or image of a Brazilian Nota Fiscal (NF-e) and extract merchant, total, date, and (where available) line items + categories.
- First version can target the most common NF-e XML/PDF layout; fall back to a simple "upload + manual confirm" flow.
- Reuses the existing `TransactionItem` model for itemized breakdown.

**M5-02 — WhatsApp quick-capture**

- A user can forward or send a message (text, image, or voice-to-text) to a findraco number/bot and have it parsed into a draft transaction.
- Draft goes to an inbox inside the app for one-tap confirm/edit.
- Lower initial scope: text only, single transaction per message, no natural-language parsing beyond simple patterns (amount, description, date defaults to today).

**M5-03 — Alerts / notifications (moved up from Future)**

- Surface a warning when a category is projected to exceed its limit given committed future transactions.
- Optional: weekly summary / "you spent X this week" nudge.

### Open Questions (to close before speccing)

1. **NF source format**: XML, PDF, photo, or all three? (XML gives structured data; photo needs OCR.)
2. **WhatsApp integration**: use the WhatsApp Business API / Meta Cloud, or a third-party wrapper? (Regulatory + cost implications.)
3. **Capture trust level**: Should auto-captured drafts require confirmation, or can a user enable auto-confirm?

---

## Future Considerations

The canonical backlog stops at the items above. For a broader, untriaged idea pool, see [`IDEAS.md`](./IDEAS.md). Notable themes under review include budgets/goals, broader bank imports, native mobile apps, AI insights, and automated capture workflows. Only items that pass triage should be moved into this roadmap.
