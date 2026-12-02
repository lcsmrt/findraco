# Import Review Design

**Spec**: `.specs/features/import-review/spec.md` (approved 2026-12-01)
**Status**: Draft

## Architecture Overview

The upload no longer writes transactions. It parses the file with the existing parser registry and stores a **draft**
(one per member and plan) whose rows carry the proposed action, description, category, people, kind and link target.
Every change to a row is a small request that updates that row. The **commit** turns the draft into transactions and
links under the per-plan import lock, records an **import batch**, and deletes the draft. **Undo** trashes what the
batch created (one trash entry) and reverts each link from what the batch recorded.

```mermaid
sequenceDiagram
    participant UI as Import page
    participant API as ImportController
    participant D as ImportDraftService
    participant C as ImportCommitService
    participant DB as Postgres
    UI->>API: POST /imports/draft (file)
    API->>D: open(file)
    D->>DB: parse, mark already imported, suggest (memory + kind), propose links
    D-->>UI: draft with rows and link candidates
    UI->>API: PATCH /imports/draft/rows/{id}
    API->>D: change row (stored at once)
    UI->>API: POST /imports/draft/commit
    API->>C: commit (plan import lock)
    C->>DB: create rows (batch id), link rows (record previous state), batch, delete draft
    UI->>API: POST /imports/{batchId}/undo
    API->>C: undo: one trash entry for created rows, revert links
```

All rules (matching, suggestions, counts, action validity) run in the backend services and are covered by ITs; the
frontend only renders what the draft response carries, plus the "Importar N · ignorar M" count, which is a business
rule in a feature `utils/` module with a unit test.

## Code Reuse Analysis

| Existing | Location | Used for |
| -------- | -------- | -------- |
| `StatementParserRegistry`, `ImportLimits`, `ImportProperties`, `CardBillDetector` | `transaction/importer`, `transaction/config` | Parsing and file bounds, unchanged |
| `TransactionImportService` | `transaction/service` | Its size/rate/role checks and plan advisory lock move into the draft and commit services; the old one-shot endpoint is removed |
| `NeutralMovementRules.propose` | `transaction/service` | Kind suggested per row (card bill payment, Pix between members) |
| `TransactionDeletion` + `TransactionTrashService.restore` | `transaction/model`, `service` | Undo: created rows share one deletion (new kind `IMPORT`), restorable as any trash entry |
| `Transaction.create(TransactionDraft)` | `transaction/model` | Creating the imported rows (with `sourceRef`, `sourceText`, batch) |
| `TransactionService` split/participant resolution (`requestedSplit`, contacts) | `transaction/service` | People chosen in the review → shares, same rules as the form |
| `TransactionTrashPurgeJob` | `transaction/service` | Pattern for the draft expiry job |
| `NeutralReviewSheet` / `NeutralReviewListView`, `AttributionFields`, `CategoryCombobox`, `MovementKindField` | `frontend/src/features/transactions/components` | Patterns and fields for the row editor; features never import each other, so the shared fields are lifted to `src/components` where the import feature needs them |
| `ContactStatementPage` route pattern | `frontend/src/features/contacts`, `app/routing` | A page of its own: `/import` |

## Components

### Backend: `transaction.importer` model and persistence

- **`V34__add_import_review.sql`**:
  - `import_drafts` (id, plan_id FK, user_id FK, file_name varchar(255), created_at, updated_at; unique (plan_id, user_id)).
  - `import_draft_rows` (id, draft_id FK ON DELETE CASCADE, position int, date, amount numeric(19,2) signed, source_text, source_ref, action varchar(16) CHECK in (IMPORT, LINK, IGNORE, ALREADY_IMPORTED), description varchar(255), category_id FK null ON DELETE SET NULL, kind varchar(32) null, link_transaction_id FK null ON DELETE SET NULL, category_suggested bool, people_suggested bool, touched bool).
  - `import_draft_row_people` (row_id FK ON DELETE CASCADE, member_id FK null, contact_id FK null, CHECK exactly one).
  - `import_batches` (id, plan_id, user_id, file_name, imported_at, created_count, linked_count, ignored_count, undone_at null, undone_by null).
  - `import_batch_links` (batch_id FK, transaction_id FK, previous_confirmation, previous_start_date).
  - `transactions.import_batch_id` FK null; index on it.
  - An expression index on the normalised bank text: `(plan_id, lower(regexp_replace(btrim(source_text), '\s+', ' ', 'g')))`.
  - `transaction_deletions.kind` accepts `IMPORT`.
  - All constraints named, every FK indexed.
- **Entities** (`transaction.model`): `ImportDraft` (rows, `touchedCount()`), `ImportDraftRow` (`change(...)` validates the action: `ALREADY_IMPORTED` is fixed; `LINK` needs a target; a neutral kind clears the category), `ImportBatch` (`undo(user, instant)` refuses twice), `ImportBatchLink`.
- **`Transaction`** gains `linkToBank(sourceRef, sourceText, date)` (stores the reference and text, sets the date, becomes `CONFIRMED`) and `unlinkFromBank(previousConfirmation, previousDate)`, plus the `importBatch` reference set at creation.

### Backend: services (`transaction.service`)

- **`ImportMemory`**: `suggest(plan, List<String> sourceTexts)` → per normalised text, the category and people of the most recently created non-trashed transaction with that text (one `DISTINCT ON` query). It drops an archived or deleted category, a former member and an inactive contact.
- **`ImportLinkMatcher`**: `candidates(plan, rows)` → for each row the transactions with the same type and amount, a date within ±3 days, no `source_ref`, not trashed, closest date first (ties: lowest id). It runs one query over the draft's date range, and the greedy assignment keeps one target per row.
- **`ImportDraftService`**:
  - `open(file, ctx)`: size, rate limit and role checks as today. It answers 409 `import-draft-exists` when the member already has a draft, and refuses an invalid file with the existing problems. It parses the file, then sets each row's action: already imported (stored ref or repeated in the file), or LINK when there is a candidate, otherwise IMPORT. It applies the memory and kind suggestions and stores the draft.
  - `get(ctx)` returns the draft with the live candidates of each row, 404 `import-draft-not-found` when there is none.
  - `changeRow(rowId, request, ctx)` and `discard(ctx)`.
- **`ImportCommitService`**:
  - `commit(ctx)`: takes the plan import lock and re-reads the stored refs (rows stored meanwhile are skipped). For LINK rows it locks each target and re-checks it (otherwise the row imports as new). It creates rows with shares via the form's split rules, links the rest and records `ImportBatchLink`. It stores `ImportBatch` with the counts and deletes the draft.
  - `undo(batchId, ctx)`: creates one `TransactionDeletion` of kind `IMPORT` for the rows created by the batch that are not already trashed, reverts each link (only the bank reference, text, status and date), and marks the batch undone.
  - `list(ctx)`: the plan's batches, newest first, paged.
- **`ImportDraftExpiryJob`**: daily; deletes drafts with `updated_at` older than 30 days (clock-based, like the trash purge).

### Backend: web (`transaction.controller`)

`ImportRoutes`: `POST /plans/{planId}/imports/draft` (multipart), `GET .../imports/draft`, `PATCH .../imports/draft/rows/{rowId}`, `DELETE .../imports/draft`, `POST .../imports/draft/commit`, `GET .../imports`, `POST .../imports/{batchId}/undo`. Requests: `ChangeImportRowRequest` (action, description, categoryId, kind, people [memberId|contactId], linkTransactionId; all bounded). Responses: `ImportDraftResponse` (fileName, counts, rows: `ImportDraftRowResponse` with candidates `ImportLinkCandidateResponse`), `ImportBatchResponse`, `ImportCommitResponse`. The old `POST .../transactions/import` is removed. New problem slugs: `import-draft-exists` (409), `import-draft-not-found` (404), `import-row-invalid` (422), `import-batch-already-undone` (409). `openapi.json` is regenerated.

### Frontend: new feature `features/imports`

- `api/services/useImportService.ts` + `import.handlers.ts` (MSW factories), DTOs in `api/dtos/import.ts`.
- `utils/importCounts.ts` + test: N = IMPORT + LINK rows, M = IGNORE + ALREADY_IMPORTED.
- `ImportPage.tsx` (container, route `/import`): no draft → upload; existing draft → "Continuar revisão" or discard; draft → the review; commit → result and back to Transactions.
- `ImportReviewView.tsx` (+ story): rows with action badge, suggested marks, sticky "Importar N · ignorar M".
- `ImportRowSheet.tsx` (+ story): edits one row (action, link candidate, description, category, people, kind).
- `ImportHistoryView.tsx` (+ story) with "Desfazer importação" and its confirmation; `ImportHistory.tsx` container.
- Transactions page: the import action navigates to `/import` (the `useCsvImport` hook and old service call are removed).
- i18n keys in `en.json` / `pt-BR.json`; problems copy in `problems.ts`.

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Invalid file | Existing import problems (rows invalid, too large, rate limited) | Same error as today, no draft |
| Upload while a draft exists | 409 `import-draft-exists` | Page asks: continue or discard |
| No draft | 404 `import-draft-not-found` | Upload screen |
| LINK without a valid candidate, or change of an already-imported row | 422 `import-row-invalid` | Toast; row unchanged |
| Link target gone at commit | Row imported as new | Counted as created |
| Commit failure | Transaction rolls back; draft kept | Error toast; review still there |
| Undo twice | 409 `import-batch-already-undone` | Toast |
| Viewer | Existing role guard (403/404 as today's import) | Import hidden |

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| The text memory query scans every transaction with bank text | `transactions.source_text` | Slow upload on big plans | Expression index on the normalised text per plan |
| Trash restore assumes a TRANSACTION/SERIES kind | `TransactionTrashService.restore` | An IMPORT deletion is mislabelled or unrestorable | New kind handled like TRANSACTION (rows restored as is); IT restores an undone batch |
| Linking confirms a series occurrence, which freezes it in later bulk edits | `SeriesRegenerator` frozen rule | Expected: it happened | None needed; documented |
| The draft rows duplicate parser output | `import_draft_rows` | Storage | Bounded by the parser's row cap; deleted on commit, discard or after 30 days |

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Draft storage | Normalised tables, not JSON | The codebase has no JSON columns; rows are updated one by one |
| Link candidates | Computed on read, not stored | They change as the plan changes; the chosen target is stored |
| Undo of created rows | One trash entry of kind IMPORT | Reuses trash restore and its 30-day purge |
| Old one-shot import endpoint | Removed | D1: nothing is saved without review |
