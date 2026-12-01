# Series Items & MCP Capture Design

**Spec**: `.specs/features/series-items-mcp/spec.md` (approved 2026-12-01)

## Architecture Overview

Items join the series template the same way participants did: the `RecurrenceDefinition` owns a list of
`RecurrenceDefinitionItem` rows, and every place that builds or stamps an occurrence from the definition copies
them onto the occurrence's own `TransactionItem` rows. Occurrences keep owning their items, so the dashboard
(AD-007 partition), confirmation, trash and the one-off edit need no change.

```
CreateSeriesRequest.items ──► RecurrenceDefinition.items (template)
                                   │ copy on
                                   ├─ create            (RecurringTransactionGenerator.generate)
                                   ├─ top-up            (generateForwardWindow)
                                   └─ series edit       (SeriesRegenerator stamp/build, scopes following/all)
UpdateSeriesRequest THIS_ONE ──► pivot.edit(…, items)   (template untouched)
```

MCP calls the same services: `create_series` → `TransactionService.createSeries`; `update_transaction` with a
scope on an occurrence → `TransactionService.editSeries`, otherwise `update` as today.

## Code Reuse Analysis

| Existing | Used for |
| -------- | -------- |
| `ItemDraft`, `TransactionItemRequest`, `TransactionService.items(...)` | The item input and its plan-scoped category resolution, for series as for one-offs |
| `Transaction.requireItemsFit` rule | The same sum bound on the definition (moved to a shared static so both entities use one rule) |
| `RecurrenceDefinitionParticipant` | Shape of the new child entity (cascade, orphan removal) |
| `Transaction.edit(details, mode, shares, items)` | Stamping occurrences with the template items |
| `McpCategoryResolver`, `McpMemberResolver`, `McpValidation`, `McpToolRunner` | Name resolution, bean validation and error mapping for the new tool parameters |
| `McpUpdateCopy` | Builds the full-replace update; gains items and a series variant |
| `ItemsField` (frontend) | Already renders and validates items; only its hiding changes |

## Components

### Backend: `transaction`

- **`V33__add_recurrence_definition_items.sql`**: `recurrence_definition_items` (id identity, `definition_id` FK
  → `recurrence_definitions` ON DELETE CASCADE, `category_id` FK nullable, `description` varchar(255),
  `amount` numeric(19,2) > 0, `quantity` int > 0 default 1, `position` int), named constraints, indexes on both FKs.
- **`RecurrenceDefinitionItem`** entity (model): definition, category, description, amount, quantity, position;
  `toDraft()` → `ItemDraft`.
- **`RecurrenceDefinition`**: `items` collection; `SeriesDraft` and `SeriesPattern` gain `List<ItemDraft> items`;
  `checkedSplit` also checks the items fit the amount and match the type; `applyPattern` replaces the items;
  `changesRule` counts an item change (so trash restore sees the rule moved); `itemDrafts()` for the copiers.
- **`CreateSeriesRequest.items`**: `@Valid @Size(max = 100) List<TransactionItemRequest>`, nullable = none.
  `UpdateSeriesRequest` reuses it, so a series edit replaces the items (full replace, like every field).
- **`RecurringTransactionGenerator`** / **`SeriesRegenerator`**: pass `def.itemDrafts()` instead of `List.of()`;
  `stampOccurrence` uses the 4-argument `edit` with the template items.
- **`TransactionService.editSeries`** THIS_ONE branch: `pivot.edit(…, items(series.items(), ctx))`.
- **`TransactionCategoryService`** + `RecurrenceDefinitionRepository`: count, reassign and clear the category of
  definition items alongside the existing three.
- **`TransactionSeriesResponse`/definition response**: unchanged; the form loads items from the occurrence.
- `openapi.json` regenerated.

### Backend: `mcp`

- **`McpItemInput`** (request record): `description`, `amount`, `category` (name, optional), `quantity`
  (optional). **`McpItemResolver`** (service): names → `TransactionItemRequest` via `McpCategoryResolver`.
- **`McpItemResponse`**: description, amount, category name; `McpTransactionResponse.items` (list rows, SITM-10).
- **`create_transaction`**: optional `items`; with a kind that takes none → tool error before the call.
- **`McpSeriesTools.create_series`**: `type`, `amount`, `description`, `mode` (INSTALLMENT|RECURRING),
  `parcels`, `currentParcel`, `startDate` (today when omitted), `endDate`, `category`, `attributedTo`, `items`,
  `requiresConfirmation`, `plan`. Returns `McpSeriesResponse` (description, amount, mode, first/last date,
  count, items).
- **`update_transaction`**: adds `items`, `removeItems`, `scope`. Items and removeItems together → tool error.
  On an occurrence with scope THIS_AND_FOLLOWING or ALL: reads the definition (`getSeries`), builds an
  `UpdateSeriesRequest` with `McpUpdateCopy.ofSeries` (stored series values + the changed fields; the date goes
  in `pivotDate`) and calls `editSeries`. THIS_ONE or no scope keeps the plain `update` path. Scope on a one-off
  is ignored. The description tells Claude to ask the user for the scope when the request does not say.

### Frontend

- `TransactionFormDrawer`: drop `!isSeriesEdit` around `ItemsField`.
- `transactionForm.ts`: `buildDefaultValues` loads the occurrence's items on a series edit;
  `toSeriesCreatePayload` and `toSeriesEditPayload` send `items`; DTO type gains `items`.
- Prerelease bump in its own `chore(release)` commit.

## Error Handling Strategy

No new problem types. Items above the amount reuse the existing items-exceed problem (422); the MCP runner maps
it to a tool error as it does for one-offs. Invalid scoped edits reuse the series edit problems.

## Risks & Concerns

| Risk | Mitigation |
| ---- | ---------- |
| Spring AI schema for `List<McpItemInput>` (nested object inside the closed schema) | The IT calls the tool through the MCP endpoint, so a bad schema fails it |
| A frozen (confirmed or kind-marked) occurrence keeps its old items on a bulk edit | Matches the existing rule for every other field; no change |
| Rule revision bump on item change affects trash restore of older deletions | Intended: the same as a change of amount |

## Tech Decisions

- Items stay owned by each occurrence (copied, not referenced), so per-occurrence edits and the AD-007
  breakdown are untouched.
- One shared item-fit rule, not two copies.
