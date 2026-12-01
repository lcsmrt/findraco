# Series Items & MCP Capture Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path.

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: `.specs/features/series-items-mcp/design.md`
**Status**: Approved
**Approved**: 2026-12-01 - user: "Pode fazer fi, let's go"
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd frontend && pnpm lint; cd frontend && pnpm build
**Run unit**: cd frontend && pnpm exec vitest run --project=unit --reporter=verbose src/features/transactions/components

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec. Guidelines found: `CLAUDE.md`, `.claude/skills/backend-testing`, `.claude/skills/frontend-testing`, `frontend/scripts/testTable.ts`. Lean: test what would really break, no repeats across layers.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Entity rules (definition items fit) | unit (`*Test`) | 1:1 to the rule | `backend/src/test/java/com/lcs/findraco/**/*Test.java` | `./mvnw -B -q test -Dtest=<Class>` |
| Series service, generation, category moves | integration (`*IT`) | One IT per AC asserting status and problem `type` | `backend/src/test/java/com/lcs/findraco/transaction/*IT.java` | `./mvnw -B verify -Dit.test=<Class>` |
| MCP tools | integration (`*IT`) | One IT per AC through the MCP endpoint; viewer refused on the new write tool | `backend/src/test/java/com/lcs/findraco/mcp/*IT.java` | `./mvnw -B verify -Dit.test=<Class>` |
| Migration | `MigrationsIT` | build gate (table exercised by the ITs) | - | - |
| Form business rules (`transactionForm.ts`) | unit | Payload and defaults | sibling `*.test.ts` | Run unit |
| Container (`TransactionFormDrawer`) | flow (MSW) | Items shown on series edit | sibling `*.test.tsx` | Run unit |
| openapi.json, DTO type, prerelease bump | none | build gate only | - | Build |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Each task: its own tests | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test=<Class> -Dsurefire.skip=true` / `test -Dtest=<Class>`; `cd frontend && pnpm exec vitest run --project=unit <files>` |
| Full | n/a: each task runs its own ITs | - |
| Build | Last task of each phase | Phases 1–2: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; Phase 3: the `**Build**:` line + `cd frontend && pnpm exec vitest run --project=unit --project=storybook src/features/transactions` |

---

## Execution Plan

### Phase 1: Series items in the backend

```
T1 → T2 → T3 → T4
```

### Phase 2: MCP tools

```
T5 → T6 → T7
```

### Phase 3: Form and release

```
T8 → T9
```

---

## Task Breakdown

### T1: Definition items in the model and schema

**What**: `V33__add_recurrence_definition_items.sql`; `RecurrenceDefinitionItem` entity; `RecurrenceDefinition.items` with `itemDrafts()`; `SeriesDraft`/`SeriesPattern` gain items; the item-fit rule shared with `Transaction` and applied in `checkedSplit`; `changesRule` counts items; `RecurrenceDefinitionTest#itemsMustFitTheAmount`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/model/RecurrenceDefinition.java`
**Depends on**: None
**Reuses**: `RecurrenceDefinitionParticipant`, `ItemDraft`, `Transaction.requireItemsFit`
**Requirement**: SITM-01, SITM-04

**Done when**:

- [x] C7 passes

**Tests**: unit
**Gate**: quick
**Commit**: `feat(backend): give series definitions line items`

---

### T2: Create and top-up copy the items

**What**: `CreateSeriesRequest.items`; `createSeries` resolves them with `items(...)`; `RecurringTransactionGenerator` (create and forward window) copies `def.itemDrafts()`; `openapi.json` regenerated; `SeriesItemsIT` create/top-up/bound/breakdown/confirm/restore cases.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/RecurringTransactionGenerator.java`
**Depends on**: T1
**Reuses**: `TransactionService.items`
**Requirement**: SITM-01, SITM-02, SITM-04, SITM-05, SITM-07

**Done when**:

- [x] C1, C2, C6, C8, C12, C16 pass

**Tests**: integration
**Gate**: quick
**Commit**: `feat(backend): copy series items onto every occurrence`

---

### T3: Series edits carry the items per scope

**What**: `editSeries` THIS_ONE edits the pivot with the request items; `SeriesRegenerator` stamps and builds occurrences with the template items; `SeriesItemsIT` scope, amount-below and empty-list cases.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/SeriesRegenerator.java`
**Depends on**: T2
**Reuses**: `Transaction.edit(details, mode, shares, items)`
**Requirement**: SITM-03, SITM-04

**Done when**:

- [x] C3, C4, C5, C13, C14 pass

**Tests**: integration
**Gate**: quick
**Commit**: `feat(backend): apply series item edits by scope`

---

### T4: Category moves reach template items

**What**: `RecurrenceDefinitionRepository` count/reassign/clear for definition items; `TransactionCategoryService` and `CategoryReferenceCounts` use them; `SeriesItemsIT#categoryReassignReachesTemplateItems`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/TransactionCategoryService.java`
**Depends on**: T3
**Reuses**: existing item reassign queries
**Requirement**: SITM-01

**Done when**:

- [x] C15 passes
- [x] Phase build gate green

**Tests**: integration
**Gate**: build
**Commit**: `feat(backend): move categories on series template items`

---

### T5: MCP items on create and list

**What**: `McpItemInput`, `McpItemResolver`, `McpItemResponse`; `create_transaction` takes `items` (refused with a kind that takes none); `McpTransactionResponse.items`; ITs in `McpCaptureToolsIT` and `McpReadToolsIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/mcp/tool/McpTransactionTools.java`
**Depends on**: None (Phase 1)
**Reuses**: `McpCategoryResolver`, `McpValidation`
**Requirement**: MCPS-04, SITM-10

**Done when**:

- [x] C24, C25, C33 pass

**Tests**: integration
**Gate**: quick
**Commit**: `feat(mcp): take and show line items`

---

### T6: create_series tool

**What**: `McpSeriesTools.create_series` and `McpSeriesResponse`; `McpSeriesToolsIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/mcp/tool/McpSeriesTools.java`
**Depends on**: T5
**Reuses**: `McpMemberResolver`, `McpItemResolver`, `TransactionService.createSeries`
**Requirement**: MCPS-01, MCPS-02, MCPS-03

**Done when**:

- [x] C17, C18, C19, C20, C21, C22, C23 pass

**Tests**: integration
**Gate**: quick
**Commit**: `feat(mcp): create installment and recurring series`

---

### T7: update_transaction items and scope

**What**: `items`, `removeItems`, `scope` on `update_transaction`; `McpUpdateCopy` copies items and gains `ofSeries`; scoped path through `editSeries`; description asks for the scope when unclear; `McpUpdateToolIT` cases.
**Where**: `backend/src/main/java/com/lcs/findraco/mcp/service/McpUpdateCopy.java`
**Depends on**: T6
**Reuses**: `TransactionService.getSeries`, `editSeries`
**Requirement**: MCPS-05, MCPS-06

**Done when**:

- [x] C26, C27, C28, C29, C30, C31, C32, C34 pass
- [x] Phase build gate green

**Tests**: integration
**Gate**: build
**Commit**: `feat(mcp): edit items and series scopes`

---

### T8: Items in the series form

**What**: DTO `items` on the series request; `ItemsField` no longer hidden on a series edit; `buildDefaultValues` loads the occurrence items; `toSeriesCreatePayload`/`toSeriesEditPayload` send them; tests in `transactionForm.series.test.ts` and `TransactionFormDrawer.test.tsx`.
**Where**: `frontend/src/features/transactions/components/transactionForm.ts`
**Depends on**: None (Phase 2)
**Reuses**: `ItemsField`
**Requirement**: SITM-06

**Done when**:

- [x] C9, C10, C11 pass

**Tests**: unit
**Gate**: quick
**Commit**: `feat(frontend): edit items on series`

---

### T9: Prerelease bump

**What**: `frontend/package.json` `1.0.0-beta.43` → `1.0.0-beta.44`.
**Where**: `frontend/package.json`
**Depends on**: T8
**Reuses**: -
**Requirement**: SITM-06

**Done when**:

- [x] Phase build gate green

**Tests**: none
**Gate**: build
**Commit**: `chore(release): 1.0.0-beta.44`

---

## Checks

**C1** - A series created with items stores a copy (description, amount, category, quantity) on every occurrence (SITM-01, P1 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#createdSeriesCopiesItemsToEveryOccurrence' -Dsurefire.skip=true

**C2** - An open-ended series' top-up gives new occurrences the current template items (SITM-02, P1 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#topUpCopiesTemplateItems' -Dsurefire.skip=true

**C3** - A This one edit replaces the pivot's items only (SITM-03, P1 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisOneEditReplacesPivotItemsOnly' -Dsurefire.skip=true

**C4** - A This and following edit replaces items of the pivot and later occurrences, and later top-ups carry them (SITM-03, P1 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisAndFollowingEditReplacesLaterItems' -Dsurefire.skip=true

**C5** - An All edit replaces the items of every occurrence (SITM-03, P1 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#allEditReplacesEveryOccurrenceItems' -Dsurefire.skip=true

**C6** - Series items above the per-occurrence amount answer 422 with the items-exceed problem and store nothing (SITM-04, P1 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#itemsAboveAmountAreRefused' -Dsurefire.skip=true

**C7** - The definition refuses items that exceed its amount (SITM-04, P1 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='RecurrenceDefinitionTest#itemsMustFitTheAmount' -Dsurefire.failIfNoSpecifiedTests=true

**C8** - Confirming an occurrence below its items' sum answers 422 and leaves it unconfirmed with its items (SITM-05, P1 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#confirmBelowItemsIsRefused' -Dsurefire.skip=true

**C9** - The create form shows the items field with repetition on and the series payload carries items (SITM-06, P1 AC 8)
Proof: run unit | ✓ TransactionFormDrawer > shows items when creating a series

**C10** - The series edit form loads the occurrence's items and sends them (SITM-06, P1 AC 9)
Proof: run unit | ✓ buildDefaultValues > loads the occurrence items on a series edit

**C11** - The drawer shows the items field on a series edit (SITM-06, P1 AC 9)
Proof: run unit | ✓ TransactionFormDrawer > shows items when editing a series

**C12** - The category breakdown counts series occurrence items like one-off items (SITM-07, P1 AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#breakdownCountsOccurrenceItems' -Dsurefire.skip=true

**C13** - A series edit lowering the amount below the items' sum answers 422 and changes nothing (SITM-04, Edge 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#amountBelowItemsIsRefused' -Dsurefire.skip=true

**C14** - A series edit with an empty item list removes the items in scope (SITM-03, Edge 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#emptyItemsRemoveThemInScope' -Dsurefire.skip=true

**C15** - Reassigning or clearing a category moves or clears it on definition items too (SITM-01, design)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#categoryReassignReachesTemplateItems' -Dsurefire.skip=true

**C16** - A restored occurrence comes back with its items (SITM-01, Edge 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#restoredOccurrenceKeepsItems' -Dsurefire.skip=true

**C17** - create_series INSTALLMENT with N and k creates parcels k..N (MCPS-01, P2 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#installmentsFromCurrentParcel' -Dsurefire.skip=true

**C18** - create_series RECURRING without an end date creates an open-ended monthly series (MCPS-01, P2 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#recurringOpenEnded' -Dsurefire.skip=true

**C19** - create_series with items stores them on every occurrence (MCPS-02, P2 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#itemsReachEveryOccurrence' -Dsurefire.skip=true

**C20** - create_series answers description, amount, mode, first and last date, count and items (MCPS-02, P2 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#answerDescribesTheSeries' -Dsurefire.skip=true

**C21** - create_series with an unknown category or member returns the existing name error and creates nothing (MCPS-03, P2 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#unknownNamesCreateNothing' -Dsurefire.skip=true

**C22** - create_series breaking a series rule returns an error naming it and creates nothing (MCPS-03, P2 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#ruleBreakCreatesNothing' -Dsurefire.skip=true

**C23** - A viewer cannot create a series through MCP (MCPS-03, Edge 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#viewerIsRefused' -Dsurefire.skip=true

**C24** - create_transaction stores the items it is given (MCPS-04, P3 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#createStoresItems' -Dsurefire.skip=true

**C25** - create_transaction with items and a kind that takes none errors and creates nothing (MCPS-04, P3 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#itemsWithNeutralKindCreateNothing' -Dsurefire.skip=true

**C26** - update_transaction with items replaces the list (MCPS-05, P3 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#itemsReplaceTheList' -Dsurefire.skip=true

**C27** - update_transaction with removeItems leaves no items (MCPS-05, P3 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#removeItemsClearsThem' -Dsurefire.skip=true

**C28** - update_transaction without items keeps the stored items (MCPS-05, P3 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#omittedItemsAreKept' -Dsurefire.skip=true

**C29** - update_transaction on an occurrence with no scope changes only that occurrence (MCPS-06, P3 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#occurrenceWithoutScopeChangesItAlone' -Dsurefire.skip=true

**C30** - update_transaction with THIS_AND_FOLLOWING changes that occurrence and later ones, earlier ones stay (MCPS-06, P3 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#thisAndFollowingChangesLaterOccurrences' -Dsurefire.skip=true

**C31** - update_transaction with ALL changes every occurrence (MCPS-06, P3 AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#allChangesEveryOccurrence' -Dsurefire.skip=true

**C32** - A scoped update breaking a series rule returns an error naming it and changes nothing (MCPS-06, P3 AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#scopedRuleBreakChangesNothing' -Dsurefire.skip=true

**C33** - list_transactions rows carry each transaction's items (SITM-10, P3 AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpReadToolsIT#rowsListItems' -Dsurefire.skip=true

**C34** - The update_transaction description tells Claude to ask for the scope when unclear (MCPS-06, P3 AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#descriptionAsksForScope' -Dsurefire.skip=true

**C35** - Every occurrence of a series lists its items in the order given, in the transaction list (SITM-11, P1 AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#occurrencesKeepTheItemOrder' -Dsurefire.skip=true

**C36** - App edits keep item quantities (SITM-06, verification finding 2)
Proof: run unit | ✓ toSeriesEditPayload > keeps the item quantities

---

## Handoff

**Settled mid-build:** none
**Dispatched:** worker A (Phase 1, T1–T4, Opus) at 5255c292, returned (20367418; gate red on a pre-existing date bug in DashboardActualIT, fixed ee4e5fa2); worker B (Phase 2, T5–T7, Sonnet) at ee4e5fa2, returned (0b1b5d96); worker C (Phase 3, T8–T9, Sonnet) at 0b1b5d96, returned (12bc55cf); Verifier (Opus) at 7e726050, returned FAIL (4 Minor); fix worker (Sonnet) at 06b49ede
**Walked:** 2026-12-01, local stack (backend on a throwaway Postgres 17 in Docker at :55432, `vite` dev at :5173, Playwright headless; user walk@example.com / Walk12345!, signed up through the API). P1: Transações → Nova transação → Descrição "Assinatura combo", Valor R$ 100, "Repetir ou dividir em parcelas?" on, Recorrente, Adicionar item ×2 (Internet R$ 70, Streaming R$ 30) → Criar: 13 monthly occurrences (Dec 2026 – Dec 2027), each with both items (API). Próximo período → Editar on Jan 2027: "Editar série" shows Itens loaded with Internet R$ 70 / Streaming R$ 30, Restante R$ 0,00; Valor R$ 110, item 1 R$ 80 → Salvar → "Esta e as seguintes" → Continuar: Dec stays R$ 100 (70/30), Jan onward R$ 110 (80/30). P2/P3 (MCP) walked by their ITs only. Found: (W1) item order differs between occurrences (Streaming before Internet on some): `Transaction.items` had no `@OrderBy`, so rows came back in database order; added SITM-11/C35 and fixed.

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3

Phase 1:  T1 ------→ T2 ------→ T3 ------→ T4
Phase 2:  T5 ------→ T6 ------→ T7
Phase 3:  T8 ------→ T9
```

Batches: worker A = Phase 1 (T1–T4), worker B = Phase 2 (T5–T7), worker C = Phase 3 (T8–T9).
