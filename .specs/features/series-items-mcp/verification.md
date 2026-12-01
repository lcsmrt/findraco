# Series Items & MCP Capture verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 7e726050
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `SeriesItemsIT` `createdSeriesCopiesItemsToEveryOccurrence` | yes - each of 4 occurrences checked for description, amount, quantity, category |
| C2 | `SeriesItemsIT` `topUpCopiesTemplateItems` | yes |
| C3 | `SeriesItemsIT` `thisOneEditReplacesPivotItemsOnly` | yes - pivot, siblings and template count all asserted |
| C4 | `SeriesItemsIT` `thisAndFollowingEditReplacesLaterItems` | yes - earlier, later and topped-up occurrences asserted |
| C5 | `SeriesItemsIT` `allEditReplacesEveryOccurrenceItems` | yes |
| C6 | `SeriesItemsIT` `itemsAboveAmountAreRefused` | yes - status, problem type and zero rows in all three tables |
| C7 | `RecurrenceDefinitionTest` `itemsMustFitTheAmount` | yes - 0.01 over refused, exact sum accepted, on create and edit |
| C8 | `SeriesItemsIT` `confirmBelowItemsIsRefused` | yes |
| C9 | `transactionForm.series.test.ts` `toSeriesCreatePayload > sends the items` | no - asserts the payload only; nothing renders the create form with repetition on and asserts the Items field (P1 AC 8) |
| C10 | `transactionForm.series.test.ts` `buildDefaultValues > loads the occurrence items on a series edit` | yes (sending is held by the unnamed `toSeriesEditPayload > sends the items`) |
| C11 | `TransactionFormDrawer.test.tsx` `shows items when editing a series` | yes - restoring the `!isSeriesEdit` guard makes it fail (mutated, restored) |
| C12 | `SeriesItemsIT` `breakdownCountsOccurrenceItems` | yes |
| C13 | `SeriesItemsIT` `amountBelowItemsIsRefused` | yes - ALL and THIS_ONE, version and rows unchanged |
| C14 | `SeriesItemsIT` `emptyItemsRemoveThemInScope` | yes |
| C15 | `SeriesItemsIT` `categoryReassignReachesTemplateItems` | yes - reassign, version bump, top-up copy and clear on a trashed series |
| C16 | `SeriesItemsIT` `restoredOccurrenceKeepsItems` | yes |
| C17 | `McpSeriesToolsIT` `installmentsFromCurrentParcel` | yes |
| C18 | `McpSeriesToolsIT` `recurringOpenEnded` | yes |
| C19 | `McpSeriesToolsIT` `itemsReachEveryOccurrence` | yes |
| C20 | `McpSeriesToolsIT` `answerDescribesTheSeries` | yes |
| C21 | `McpSeriesToolsIT` `unknownNamesCreateNothing` | yes - category, member and item category |
| C22 | `McpSeriesToolsIT` `ruleBreakCreatesNothing` | yes - N=1, N=121, k>N, end before start, items above |
| C23 | `McpSeriesToolsIT` `viewerIsRefused` | yes |
| C24 | `McpCaptureToolsIT` `createStoresItems` | yes |
| C25 | `McpCaptureToolsIT` `itemsWithNeutralKindCreateNothing` | yes - one kind of four (SAVINGS); REPAYMENT probed by hand and refused |
| C26 | `McpUpdateToolIT` `itemsReplaceTheList` | yes |
| C27 | `McpUpdateToolIT` `removeItemsClearsThem` | yes |
| C28 | `McpUpdateToolIT` `omittedItemsAreKept` | yes |
| C29 | `McpUpdateToolIT` `occurrenceWithoutScopeChangesItAlone` | yes - siblings and definition amount asserted |
| C30 | `McpUpdateToolIT` `thisAndFollowingChangesLaterOccurrences` | yes - earlier stays, definition amount moves |
| C31 | `McpUpdateToolIT` `allChangesEveryOccurrence` | yes |
| C32 | `McpUpdateToolIT` `scopedRuleBreakChangesNothing` | yes - error matched loosely on "date", amounts and date unchanged |
| C33 | `McpReadToolsIT` `rowsListItems` | yes |
| C34 | `McpUpdateToolIT` `descriptionAsksForScope` | yes |
| C35 | `SeriesItemsIT` `occurrencesKeepTheItemOrder` | yes - removing `@OrderBy("id")` on `Transaction.items` makes it fail (mutated, restored) |
| C36 | `transactionForm.series.test.ts` `toSeriesEditPayload > keeps the item quantities` | yes - sending no quantity from `itemsToPayload` makes it fail (mutated by the orchestrator after round 1, restored); added with the fix of finding 2, after this Verifier's run |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| MCP read-modify-write of items loses quantity: `list_transactions` items carry no quantity, yet `update_transaction` tells Claude to read the items there and send them all back, so a line with quantity 3 comes back as 1 | `backend/src/main/java/com/lcs/findraco/mcp/response/McpItemResponse.java:8` - record has description, amount, category only; probe: series item "Tv" x3 listed as `{"description":"Tv","amount":30.0,"category":null}` | add `quantity` to `McpItemResponse` and assert it in `McpReadToolsIT#rowsListItems` | 5c860f3e |
| The app's series edit resets item quantities to 1: the form keeps no quantity and the series payloads now send items, so editing a series created with quantities (REST or `create_series`) rewrites the template and every in-scope occurrence with quantity 1 (P1 AC 1 stores quantity) | `frontend/src/features/transactions/components/transactionForm.ts:684` - `itemsToPayload` maps description, amount, categoryId only; `toInlineSavePayload` (line ~726) does send `quantity` | carry `quantity` in the form's item values (`buildDefaultValues`) and in `itemsToPayload`, with a unit test on `toSeriesEditPayload` | c500803b |
| C9 does not hold P1 AC 8 (create form with repetition on shows the items field): its test checks the payload only | `transactionForm.series.test.ts` `toSeriesCreatePayload > sends the items` - no render of the create drawer with repetition on | add a `TransactionFormDrawer.test.tsx` flow case that turns repetition on in create mode and asserts the Items field | 95332b21 |
| `create_series` guidance contradicts the spec on "already paid 3": the tool description maps it to currentParcel 4 (parcels 4..10), the spec's P2 Independent Test expects parcels 3/10..10/10 | `backend/src/main/java/com/lcs/findraco/mcp/tool/McpSeriesTools.java:65` vs `spec.md:112` | ask the user which reading is meant; align the tool description, or append a clarifying criterion to the spec (do not edit the approved one) | 1f91831d |
