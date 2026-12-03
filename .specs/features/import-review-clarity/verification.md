# Import Review Clarity verification

**Verdict**: PASS (re-check of the fix pass at 3f54ca9f: findings 1-4 closed, no new finding)
**Proofs**: `proofs.md` at 3f54ca9f (first round at 63e77532)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ImportClarityIT` `linkedRowCarriesTheRecordedTransaction` | yes - id, description, date, category, status and people of `linked`, apart from `sourceText`, on open and on get |
| C2 | `ImportClarityIT` `distantSameAmountIsANearMatch` | partly - holds 3/4/15/31 days, amount, type, bank ref and trash, but not "not the target of another row" (P3 AC 1): dropping `offered(draft, near)` keeps it green; that rule is now held by C17 |
| C3 | `ImportClarityIT` `nearMatchIsNeverLinkedAlone` | yes |
| C4 | `ImportClarityIT` `nearMatchesAreTheThreeClosest` | yes - order and limit; the case with another row taking one of the closest is now C17 |
| C5 | `ImportClarityIT` `nearMatchLinkedElsewhereImportsAsNew` | yes |
| C6 | `ImportClarityIT` `nearMatchIsOfferedAgain` | yes |
| C7 | `ImportClarityIT` `chosenNearMatchIsLinked` | yes - LINK on PATCH, commit linked 1, bank date and source ref stored |
| C8 | `ImportClarityIT` `emptyStatementIsRefused` | yes - 422 + `import-file-empty` type, GET draft 404 |
| C9 | `importCounts.test.ts` `words the confirm control by what happens` | yes - K=0, 1, 2 in en and K=0, 1 in pt-BR; a throwaway run confirmed K=0 renders nothing and K=1/2 the right suffix in both languages |
| C10 | `ImportPage.test.tsx` `shows a matched row as the recorded transaction` | yes - recorded date 05/11 asserted apart from the bank date 03/11; mutation showing the bank date in its place fails it |
| C11 | `ImportPage.test.tsx` `says what a match changes` | yes - moved date and forecast, with the negative row |
| C12 | `ImportPage.test.tsx` `shows a new row as the transaction it creates` | yes |
| C13 | `ImportPage.test.tsx` `links a near match when the member confirms it` | yes - no PATCH before the click, PATCH body LINK 77, card turns "Already recorded" |
| C14 | `ImportPage.test.tsx` `shows only choices for a matched row` | yes |
| C15 | `ImportPage.test.tsx` `picks another candidate for a matched row` | yes |
| C16 | `ImportPage.test.tsx` `adds a matched row as new instead` | yes - narrowed to add as new; PATCH IMPORT with the edited description and the card turns "New" |
| C17 | `ImportClarityIT` `nearMatchesSkipTheTargetOfAnotherRow` | yes - +5 taken by the other row, list is exactly [+10, +20, +25]; mutation dropping the filter before the limit fails it |
| C18 | `ImportPage.test.tsx` `ignores a matched row from its sheet` | yes - PATCH IGNORE with no target, card shows "Ignore" |
| C19 | `ImportPage.test.tsx` `stays on the upload screen when the statement has no movements` | yes - real Toaster shows "This statement has no movements."; mutation removing the problem copy fails it |

Declared deviations judged: near matches on LINK rows (needed by P5 AC 2, card shows them on IMPORT rows only) - accepted; kind "sugerido" while the row is untouched (only the app sets a kind before a touch) - accepted; "Already recorded" in a new row's sheet when candidates or near matches exist (a member action, so P3 AC 3 holds) - accepted; `_zero` suffix - verified renders empty; empty-file toast not asserted - finding 3; adapted tests and replaced stories cover every state T5/T6 name - accepted.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1. (Medium, C4/C2, P3 AC 1 + AC 4) Near matches are cut to 3 before the targets of other rows are removed, so a row shows fewer than 3 and hides a qualifying one; no check holds the "not the target of another row" rule | `ImportLinkMatcher.java:114` `.limit(NEAR_LIMIT)` runs before `offered(...)` at `ImportDraftService.java:208,214`. Throwaway IT: transactions at +5/+10/+20/+25 days, a second bank row on 19/11 auto-links +5; the first row's `nearMatches` = [+10, +20], expected [+10, +20, +25] | Exclude the targets of other rows before the limit (pass the taken ids into `nearMatches`, or limit after `offered`), and add an IT case (to C4 or a new check) where another row takes one of the closest | dd96aa69 - C17 `ImportClarityIT#nearMatchesSkipTheTargetOfAnotherRow` |
| 2. (Low, C16, P5 AC 3) C16's proof does not exercise "Ignorar ignores it" | `ImportPage.test.tsx:345` covers only add-as-new; the ignore assertion is at `ImportPage.test.tsx:378`, named by no check | Point a check at `ignores a matched row from its sheet` (split C16 or add one) | 04e515c0 - C18 `ImportPage > ignores a matched row from its sheet`; C16 narrowed to add as new |
| 3. (Low, P4 AC 1, no check) The empty-statement message is never asserted in the browser | `ImportPage.test.tsx:274` asserts the POST and staying on the upload screen, not "This statement has no movements"; the page test renders no `Toaster` | Render the real `Toaster` (as `TransactionsPage.test.tsx` does) and assert the message text | 2c4cac0c - C19 `ImportPage > stays on the upload screen when the statement has no movements` |
| 4. (Low, C10, P1 AC 1) The recorded transaction's date on a matched card is not held | `ImportPage.test.tsx:155` - `recorded()` and `row()` both use 2026-11-03, and the date is not asserted; showing the bank date instead would pass | Give the recorded transaction a date different from the row's and assert it on the card | f84ea4a4 - C10 `ImportPage > shows a matched row as the recorded transaction` |
