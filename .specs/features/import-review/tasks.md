# Import Review Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path.

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: `.specs/features/import-review/design.md`
**Status**: Approved
**Approved**: 2026-12-01 - user: "Sim"
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd frontend && pnpm lint; cd frontend && pnpm build
**Run unit**: cd frontend && pnpm exec vitest run --project=unit --reporter=verbose src/features/imports src/api/services/useImportService.test.ts src/features/transactions/TransactionsPage.test.tsx src/i18n/i18n.test.ts

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec. Guidelines found: `CLAUDE.md`, `.claude/skills/backend-testing`, `.claude/skills/frontend-testing`, `frontend/scripts/testTable.ts`. Lean: test what would really break, no repeats across layers.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Entity rules (draft row change, batch undo, transaction link/unlink) | unit (`*Test`) | 1:1 to the rule | `backend/src/test/java/com/lcs/findraco/**/*Test.java` | `./mvnw -B -q test -Dtest=<Class>` |
| Import services and endpoints | integration (`*IT`) | One IT per AC through the endpoint, asserting status and problem `type`; every new endpoint × role in the role matrix | `backend/src/test/java/com/lcs/findraco/transaction/Import*IT.java` | `./mvnw -B verify -Dit.test=<Class>` |
| Migration | `MigrationsIT` | build gate (tables exercised by the ITs) | - | - |
| Service hooks (`useImportService`) | unit | Each hook calls its route and invalidates what it changes | `frontend/src/api/services/useImportService.test.ts` | Run unit |
| Business rule (`importCounts.ts`) | unit | Counts per action | sibling `*.test.ts` | Run unit |
| Presentational views and sheet | story per state | Each state the spec names; a11y clean | sibling `*.stories.tsx` | storybook project |
| Container (`ImportPage`, `ImportHistory`) | flow (MSW) | Each decision: upload, continue, conflict, commit, undo | sibling `*.test.tsx` | Run unit |
| openapi.json, DTO types, i18n, problems copy, route, prerelease bump | none | build gate only | - | Build |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Each task: its own tests | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test=<Class> -Dsurefire.skip=true` / `test -Dtest=<Class>`; `cd frontend && pnpm exec vitest run --project=unit <files>` |
| Full | n/a: each task runs its own ITs | - |
| Build | Last task of each phase | Phases 1–2: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; Phase 3–4: the `**Build**:` line + `cd frontend && pnpm exec vitest run --project=unit --project=storybook src/features/imports src/features/transactions src/components` |

---

## Execution Plan

### Phase 1: Draft in the backend

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: Commit, undo and expiry

```
T6 → T7 → T8
```

### Phase 3: Frontend data and views

```
T9 → T10 → T11 → T12 → T13
```

### Phase 4: Page, entry point and release

```
T14 → T15 → T16
```

---

## Task Breakdown

### T1: Import model and schema

**What**: `V34__add_import_review.sql` (tables, `transactions.import_batch_id`, normalised-text expression index, deletion kind `IMPORT`); entities `ImportDraft`, `ImportDraftRow`, `ImportBatch`, `ImportBatchLink`; `Transaction.linkToBank` / `unlinkFromBank` and the batch reference; `TransactionDeletionKind.IMPORT`; unit tests `ImportDraftRowTest`, `ImportBatchTest`, `TransactionLinkTest`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/model/ImportDraftRow.java`
**Depends on**: None
**Reuses**: `Transaction`, `TransactionDeletion`, `RecurrenceDefinitionParticipant` (child entity shape)
**Requirement**: IMPR-02, IMPR-13, IMPR-14, IMPR-32, IMPR-34

**Done when**:

- [x] C40, C41, C42, C43 pass

**Tests**: unit
**Gate**: quick

---

### T2: Upload opens a draft

**What**: `ImportDraftService.open/get`, `ImportRoutes`, `ImportController` (POST/GET draft), already-imported marking, role matrix rows, the 409 `import-draft-exists` and 404 `import-draft-not-found` problems, `openapi.json`; `ImportDraftIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportDraftService.java`
**Depends on**: T1
**Reuses**: `TransactionImportService` checks and parser, `StatementParserRegistry`
**Requirement**: IMPR-01, IMPR-02, IMPR-03, IMPR-08, IMPR-44

**Done when**:

- [x] C1, C2, C3, C8, C29 pass

**Tests**: integration
**Gate**: quick

---

### T3: Link proposals

**What**: `ImportLinkMatcher` (candidates, closest first, one target per row) used by `open` and `get`; `ImportLinkIT` (proposal part).
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportLinkMatcher.java`
**Depends on**: T2
**Reuses**: `TransactionRepository` queries
**Requirement**: IMPR-10, IMPR-11, IMPR-12

**Done when**:

- [x] C9, C10, C11 pass

**Tests**: integration
**Gate**: quick

---

### T4: Category, person and kind suggestions

**What**: `ImportMemory` (normalised text, most recent non-trashed transaction, drops archived categories, former members, inactive contacts) and the kind proposal from `NeutralMovementRules`, applied in `open`; `ImportSuggestionsIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportMemory.java`
**Depends on**: T3
**Reuses**: `NeutralMovementRules.propose`
**Requirement**: IMPR-20, IMPR-21, IMPR-22, IMPR-23

**Done when**:

- [x] C16, C17, C18, C19 pass

**Tests**: integration
**Gate**: quick

---

### T5: Change a row and discard the draft

**What**: `PATCH .../imports/draft/rows/{rowId}` and `DELETE .../imports/draft`, `ChangeImportRowRequest`, the 422 `import-row-invalid` problem, drafts visible to their owner only, `openapi.json`; `ImportDraftEditIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/controller/ImportController.java`
**Depends on**: T4
**Reuses**: T2 service
**Requirement**: IMPR-04, IMPR-24, IMPR-40, IMPR-42, IMPR-46

**Done when**:

- [x] C4, C20, C26, C28, C32 pass
- [x] Phase build gate green

**Tests**: integration
**Gate**: build

---

### T6: Commit a draft

**What**: `ImportCommitService.commit` and `POST .../imports/draft/commit` (`ImportCommitResponse` with created, linked, ignored), plan lock, re-checks, links with previous state, batch, draft deletion, `openapi.json`; `ImportCommitIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportCommitService.java`
**Depends on**: None (Phase before it complete)
**Reuses**: `Transaction.create`, `TransactionService` split resolution, the import advisory lock
**Requirement**: IMPR-06, IMPR-07, IMPR-13, IMPR-14, IMPR-15, IMPR-16, IMPR-44, IMPR-51, IMPR-52, IMPR-53

**Done when**:

- [x] C6, C7, C12, C13, C14, C15, C30, C35, C36, C37 pass

**Tests**: integration
**Gate**: quick

---

### T7: Past imports and undo

**What**: `GET .../imports`, `POST .../imports/{batchId}/undo` (one IMPORT trash entry for created rows, links reverted, 409 `import-batch-already-undone`), trash restore of an IMPORT entry, role matrix rows, `openapi.json`; `ImportUndoIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportUndoService.java`
**Depends on**: T6
**Reuses**: `TransactionDeletion`, `TransactionTrashService.restore`
**Requirement**: IMPR-30, IMPR-31, IMPR-32, IMPR-33, IMPR-34, IMPR-35, IMPR-36

**Done when**:

- [x] C21, C22, C23, C24, C25, C38, C39 pass

**Tests**: integration
**Gate**: quick

---

### T8: Draft expiry and the old endpoint removed

**What**: `ImportDraftExpiryJob` (daily, 30 days untouched); remove `POST .../transactions/import` and `TransactionImportService` (its tests move or go with it), `openapi.json`; `ImportDraftExpiryIT`.
**Where**: `backend/src/main/java/com/lcs/findraco/transaction/service/ImportDraftExpiryJob.java`
**Depends on**: T7
**Reuses**: `TransactionTrashPurgeJob`
**Requirement**: IMPR-45

**Done when**:

- [x] C31 passes
- [x] Phase build gate green

**Tests**: integration
**Gate**: build

---

### T9: Import service hooks

**What**: `api/dtos/import.ts`, `api/services/useImportService.ts` (open, get, change row, discard, commit, list, undo) with `import.handlers.ts`; problems copy for the four new slugs in `problems.ts` and both i18n files; `useImportService.test.ts`.
**Where**: `frontend/src/api/services/useImportService.ts`
**Depends on**: None (Phase before it complete)
**Reuses**: `buildMutationOptions`, plan-scoped query keys, `transaction.handlers.ts`
**Requirement**: IMPR-01, IMPR-06

**Done when**:

- [x] C44 passes

**Tests**: unit
**Gate**: quick

---

### T10: Import counts rule

**What**: `features/imports/utils/importCounts.ts` (N = import + link, M = ignore + already imported, commit disabled at N = 0) + test.
**Where**: `frontend/src/features/imports/utils/importCounts.ts`
**Depends on**: T9
**Reuses**: -
**Requirement**: IMPR-05, IMPR-50

**Done when**:

- [x] C5, C34 pass

**Tests**: unit
**Gate**: quick

---

### T11: Shared transaction fields lifted

**What**: Move the fields the row sheet needs (category picker, people picker, kind field) from `features/transactions/components` to `src/components/transactions/`, imports updated, stories moved with them.
**Where**: `frontend/src/components/transactions/`
**Depends on**: T10
**Reuses**: `CategoryCombobox`, `AttributionFields`, `MovementKindField`
**Requirement**: IMPR-04

**Done when**:

- [x] Existing transaction tests and stories pass unchanged
- SPEC_DEVIATION: only the category picker and the kind rules (`movementKind`) are lifted; `AttributionFields` and `MovementKindField` are bound to `TransactionFormValues` (splits, repayment), so lifting them would drag `transactionForm.ts` (a critical module) up; T13 builds the row sheet's people and kind fields on the lifted rules instead.

**Tests**: story per state
**Gate**: quick

---

### T12: Review view

**What**: `ImportReviewView.tsx` + stories: rows with date, bank text, amount, direction, action badge, link target, suggested marks, sticky "Importar N · ignorar M", disabled when N = 0.
**Where**: `frontend/src/features/imports/components/ImportReviewView.tsx`
**Depends on**: T11
**Reuses**: `Money`, badges, `StateBlock` where present
**Requirement**: IMPR-01, IMPR-05

**Done when**:

- [x] Stories cover: mixed actions, suggestions, all already imported; a11y clean

**Tests**: story per state
**Gate**: quick

---

### T13: Row sheet and history view

**What**: `ImportRowSheet.tsx` (action, link candidate choice, description, category, people, kind) and `ImportHistoryView.tsx` (batches, undone state, "Desfazer importação" with confirmation) + stories.
**Where**: `frontend/src/features/imports/components/ImportRowSheet.tsx`
**Depends on**: T12
**Reuses**: lifted fields (T11), form sheet
**Requirement**: IMPR-04, IMPR-11, IMPR-30, IMPR-34

**Done when**:

- [x] Stories cover: import row, link row with two candidates, already imported (read only), history with an undone batch; a11y clean
- [x] Phase build gate green

**Tests**: story per state
**Gate**: build

---

### T14: Import page

**What**: `ImportPage.tsx` container and route `/import`: upload, review, row changes saved, continue or discard an existing draft, 409 conflict asks, commit and its result, history with undo; flow test `ImportPage.test.tsx`.
**Where**: `frontend/src/features/imports/ImportPage.tsx`
**Depends on**: None (Phase before it complete)
**Reuses**: MSW handlers (T9), `ContactStatementPage` route pattern
**Requirement**: IMPR-01, IMPR-04, IMPR-07, IMPR-31, IMPR-41, IMPR-42, IMPR-43

**Done when**:

- [x] C45, C46, C47, C48, C49, C50, C51 pass

**Tests**: flow (MSW)
**Gate**: quick

---

### T15: Entry point from Transactions

**What**: The Transactions import action opens `/import`; `useCsvImport`, `useImportNubankCsv`, `importResultMessage` and their handlers removed; i18n keys cleaned.
**Where**: `frontend/src/features/transactions/TransactionsPage.tsx`
**Depends on**: T14
**Reuses**: router paths
**Requirement**: IMPR-01

**Done when**:

- [x] C52 passes

**Tests**: flow (MSW)
**Gate**: quick

---

### T16: Release

**What**: Prerelease bump in its own `chore(release)` commit.
**Where**: `frontend/package.json`
**Depends on**: T15
**Reuses**: -
**Requirement**: IMPR-01

**Done when**:

- [x] Phase build gate green

**Tests**: none
**Gate**: build

---

## Checks

Backend proofs run one test method each: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` (ITs) or `./mvnw -B -q test -Dtest='<Class>#<method>' -Dsurefire.failIfNoSpecifiedTests=true` (unit).

**C1** - Uploading a valid 5-row file answers the draft with 5 rows (date, bank text, signed amount, action) and the plan has no new transaction (IMPR-01, P1 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#uploadOpensDraftWithoutTransactions' -Dsurefire.skip=true

**C2** - Every draft row has exactly one action among IMPORT, LINK, IGNORE, ALREADY_IMPORTED; a row with no match and no stored ref is IMPORT (IMPR-02, P1 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#newRowIsProposedForImport' -Dsurefire.skip=true

**C3** - A row whose bank reference is stored in the plan, or repeats an earlier row of the file, is ALREADY_IMPORTED (IMPR-03, P1 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#storedOrRepeatedReferenceIsAlreadyImported' -Dsurefire.skip=true

**C4** - Changing a row's action, category, people and description is stored and returned by the next GET (IMPR-04, P1 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAreStored' -Dsurefire.skip=true

**C5** - The counts give N = import + link rows and M = ignored + already imported rows (IMPR-05, P1 AC 5)
Proof: run unit | ✓ importCounts > counts import and link rows as N and the rest as M

**C6** - Committing creates one transaction per IMPORT row with the chosen description, category, people and kind, and records a batch (IMPR-06, P1 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitCreatesChosenRows' -Dsurefire.skip=true

**C7** - The commit answers created, linked and ignored counts, and the created rows are in the transaction list (IMPR-07, P1 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitAnswersCounts' -Dsurefire.skip=true

**C8** - An invalid file answers the existing import problem and opens no draft (IMPR-08, P1 AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#invalidFileOpensNoDraft' -Dsurefire.skip=true

**C9** - A forecast of the same type and amount 2 days from a row is proposed as LINK with its description, date and category (IMPR-10, P2 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#matchingTransactionIsProposed' -Dsurefire.skip=true

**C10** - With two candidates the closer date is proposed and both are listed; a transaction 4 days away, of another amount, with a bank reference or trashed is not a candidate (IMPR-11, P2 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#closestCandidateIsProposed' -Dsurefire.skip=true

**C11** - Two equal rows matching one transaction: only the first is proposed as LINK (IMPR-12, P2 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#oneTargetPerReview' -Dsurefire.skip=true

**C12** - A committed LINK keeps the transaction's category, items, people and description and stores the bank reference and text (IMPR-13, P2 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkKeepsTransactionAndStoresBankReference' -Dsurefire.skip=true

**C13** - A committed LINK onto a forecast makes it actual with the row's date (IMPR-14, P2 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkConfirmsForecastWithBankDate' -Dsurefire.skip=true

**C14** - A LINK row switched to IMPORT creates a new transaction and leaves the matched one unchanged (IMPR-15, P2 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#switchedLinkImportsAsNew' -Dsurefire.skip=true

**C15** - A link target trashed, or linked by another import, before the commit makes the row import as new (IMPR-16, P2 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#goneTargetImportsAsNew+targetLinkedByAnotherCommitImportsAsNew' -Dsurefire.skip=true

**C16** - A row whose text equals "  pix  ENEL" after normalisation gets the category and people of the most recent such transaction, both marked suggested (IMPR-20, P3 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#knownTextSuggestsCategoryAndPeople' -Dsurefire.skip=true

**C17** - A row with unknown text has no category and the importer as its only person, not suggested (IMPR-21, P3 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#unknownTextHasNoSuggestion' -Dsurefire.skip=true

**C18** - An archived category or a former member in the remembered transaction is not suggested (IMPR-22, P3 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#goneCategoryOrPersonIsNotSuggested' -Dsurefire.skip=true

**C19** - A card bill payment row is proposed with kind CARD_BILL_PAYMENT and no category; a Pix to a member with TRANSFER (IMPR-23, P3 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#neutralRowsProposeKind' -Dsurefire.skip=true

**C20** - Changing a suggested category drops its suggested mark (IMPR-24, P3 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#changedSuggestionLosesMark' -Dsurefire.skip=true

**C21** - The past imports list shows date, importer, file name and created / linked / ignored counts, newest first (IMPR-30, P4 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#pastImportsAreListed' -Dsurefire.skip=true

**C22** - Undo moves every transaction the batch created to one trash entry (IMPR-31, P4 AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoTrashesCreatedRows' -Dsurefire.skip=true

**C23** - Undo removes the bank reference and text from a linked forecast and restores its earlier status and date (IMPR-32, P4 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoRevertsLinks' -Dsurefire.skip=true

**C24** - Undo keeps an amount and a description edited after the link (IMPR-33, P4 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoKeepsLaterEdits' -Dsurefire.skip=true

**C25** - A second undo answers 409 `import-batch-already-undone` and the list shows the batch as undone (IMPR-34, P4 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#secondUndoIsRefused' -Dsurefire.skip=true

**C26** - A row change answers only after it is stored: a GET right after returns it (IMPR-40, P5 AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAreStored' -Dsurefire.skip=true

**C28** - Discarding deletes the draft: the next GET answers 404 `import-draft-not-found` (IMPR-44, P5 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#discardDeletesDraft' -Dsurefire.skip=true

**C29** - Uploading while the member has a draft answers 409 `import-draft-exists` and keeps the draft (IMPR-43, P5 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#secondUploadIsRefusedWhileDraftExists' -Dsurefire.skip=true

**C30** - After a commit the draft is gone (IMPR-44, P5 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitDeletesDraft' -Dsurefire.skip=true

**C31** - A draft untouched for 30 days is deleted by the expiry job; one touched 29 days ago stays (IMPR-45, P5 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftExpiryIT#oldDraftsExpire' -Dsurefire.skip=true

**C32** - Another member's GET answers 404 and their change of the row answers 404 (IMPR-46, P5 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#draftIsOwnersOnly' -Dsurefire.skip=true

**C34** - With only already imported rows N is 0 and the commit is disabled (IMPR-50, Edge 1)
Proof: run unit | ✓ importCounts > disables the commit when nothing is importable

**C35** - A commit that fails stores no transaction and keeps the draft (IMPR-51, Edge 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#failedCommitKeepsDraft' -Dsurefire.skip=true

**C36** - Two members committing drafts of the same file store each bank row once (IMPR-52, Edge 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#concurrentCommitsStoreEachRowOnce' -Dsurefire.skip=true

**C37** - A member removed from the plan cannot commit: 404 (IMPR-53, Edge 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#formerMemberCannotCommit' -Dsurefire.skip=true

**C38** - Restoring the undo's trash entry brings the created rows back as normal transactions (IMPR-35, P4 AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoredRowsAreNormal' -Dsurefire.skip=true

**C39** - A viewer's undo, upload and commit are refused as today's import (IMPR-36, P4 AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#viewerIsRefused' -Dsurefire.skip=true

**C40** - An ALREADY_IMPORTED row refuses any change of action, and LINK without a target is refused (IMPR-02, P1 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#actionRules' -Dsurefire.failIfNoSpecifiedTests=true

**C41** - Linking stores the reference and text, sets the date and confirms; unlinking restores the earlier status and date (IMPR-13, P2 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='TransactionLinkTest#linkAndUnlink' -Dsurefire.failIfNoSpecifiedTests=true

**C42** - A batch refuses a second undo (IMPR-34, P4 AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportBatchTest#undoOnce' -Dsurefire.failIfNoSpecifiedTests=true

**C43** - A neutral kind on a row clears its category (IMPR-23, P3 AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#neutralKindClearsCategory' -Dsurefire.failIfNoSpecifiedTests=true

**C44** - The commit hook posts to the commit route and refreshes transactions and the draft (IMPR-06, P1 AC 6)
Proof: run unit | ✓ useCommitImport > commits and refreshes transactions

**C45** - Choosing a file shows the review with its rows and no transaction was created (IMPR-01, P1 AC 1)
Proof: run unit | ✓ ImportPage > shows the review after the upload

**C46** - Editing a row in the sheet sends the change and the row shows it (IMPR-04, P1 AC 4)
Proof: run unit | ✓ ImportPage > saves a row change

**C47** - Confirming shows the created, linked and ignored counts (IMPR-07, P1 AC 7)
Proof: run unit | ✓ ImportPage > shows the result after the commit

**C48** - With a draft the page offers "Continuar revisão" with the file name and the changed count (IMPR-41, P5 AC 2)
Proof: run unit | ✓ ImportPage > offers to continue an existing draft

**C49** - Continuing shows the choices made before (IMPR-42, P5 AC 3)
Proof: run unit | ✓ ImportPage > continues with earlier choices

**C50** - Uploading with a draft asks to continue or discard and keeps the draft until answered (IMPR-43, P5 AC 4)
Proof: run unit | ✓ ImportPage > asks before replacing a draft

**C59** - Choosing discard on that question deletes the draft and opens the review of the held file (IMPR-43, P5 AC 4)
Proof: run unit | ✓ ImportPage > replaces the draft when the member discards it

**C51** - "Desfazer importação" asks for confirmation, then shows the batch as undone (IMPR-31, P4 AC 2)
Proof: run unit | ✓ ImportPage > undoes a past import after confirmation

**C52** - The Transactions import action opens the import page (IMPR-01, P1 AC 1)
Proof: run unit | ✓ TransactionsPage > import opens the import page

**C53** - Choosing, by PATCH, a link target another row of the same review already links answers 422 `import-row-invalid`, and that row lists it as a candidate neither in the upload's answer nor later (IMPR-12, P2 AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#linkTargetOfAnotherRowIsRefused' -Dsurefire.skip=true

**C54** - After an undo, uploading the same file again proposes its rows as importable (not already imported) and the commit creates them; a trashed transaction does not hold its bank reference (IMPR-37, P4 AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoneRowsCanBeImportedAgain+TransactionTrashIT#reimportCreatesATrashedRow' -Dsurefire.skip=true

**C55** - Restoring a trash entry whose bank rows were imported again answers 409 `restore-source-ref-taken` and restores nothing (IMPR-38, P4 AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoreIsRefusedWhenItsBankRowWasImportedAgain' -Dsurefire.skip=true

**C56** - A row given a kind (card bill, transfer...) is sent with members only, so the server never receives a contact on it; the sheet no longer offers contacts to such a row (IMPR-04, P1 AC 4)
Proof: run unit | ✓ importRowForm > sends no contact for a row with a kind, so the server never gets a contact on a card bill

**C57** - An undo refused as already undone refreshes the past imports list, so the batch shows as undone (IMPR-34, P4 AC 5)
Proof: run unit | ✓ useUndoImport > refreshes the list when the batch was already undone

**C58** - The result and the history counts read "1 vinculada" / "2 criadas" in Portuguese, with the plural of each count (IMPR-07, P1 AC 7)
Proof: run unit | ✓ counts in texts > counts the rows of an import result one by one

---

## Handoff

**Settled mid-build:** 2026-12-02, after the walk found an undone import cannot be re-imported - user: "Liberar para reimportar (Recomendado)" → spec P4-8/P4-9 (IMPR-37, IMPR-38): trashed rows do not count as already imported; restoring one whose bank reference is live again is refused
**Dispatched:** batch 1 (Phases 1–2, T1–T8) from d75edfae, Sonnet; batch 1 returned; batch 2 (Phases 3–4, T9–T16) from 372eb020, Sonnet, returned; walk worker (Sonnet) at e710c462, returned; Verifier (Opus) at b402f766, returned (FAIL, 4 findings); fix worker (Sonnet) at ce512da1
**Walked:** local stack at e710c462 (Postgres container `findraco-walk-pg` on 5434, db `walk`; backend `spring-boot:run` profile local on 3000 with a throwaway OAUTH_SIGNING_KEY; `pnpm dev` 5173), Playwright pt-BR 390x844 and 1280x800. User walker@example.com, plan 10 "Casa Walk"; Transactions → "…" → "Importar CSV" → /import. P1 PASS (5 rows, "Importar 4 · ignorar 1", ignore → 3·2, result "2 criadas · 1 vinculadas · 2 ignoradas", bad file toast, only-imported file disabled). P2 PASS (Vincular → Academia (previsto), confirmed with bank date). P3 PASS (memory category + Lívia "Sugerido", mark cleared on change, Fatura clears category). P4 PASS (one trash entry, forecast reverted, "Desfeita", second undo 409 toast, restore OK). P5 PASS (reload → "Continuar revisão" with 3 changes, upload with draft → continue/discard dialog, discard). Defects: re-import after undo blocked (→ settled mid-build), neutral kind on a contact row 422 with misleading copy and toast covering the sheet, history not refreshed after 409, "1 vinculadas" plural, 404 on opening /import logged
