# Import Review verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at e710c462 (round 1); round 2 rows judged at 36e1e739
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ImportDraftIT` `uploadOpensDraftWithoutTransactions` | yes - 5 rows with date, text, signed amount, type, action; no transaction in the plan |
| C2 | `ImportDraftIT` `newRowIsProposedForImport` | yes - every row IMPORT, no link, importer as the person |
| C3 | `ImportDraftIT` `storedOrRepeatedReferenceIsAlreadyImported` | yes - stored ref and repeat in the file both ALREADY_IMPORTED, the new row IMPORT |
| C4 | `ImportDraftEditIT` `rowChangesAreStored` | yes - action, description, category and people read back by a later GET |
| C5 | `importCounts.test.ts` `counts import and link rows as N and the rest as M` | yes - mutating LINK out of N fails it (run at HEAD, restored) |
| C6 | `ImportCommitIT` `commitCreatesChosenRows` | yes - description, category, both people, kind, batch counts and batch id on every row |
| C7 | `ImportCommitIT` `commitAnswersCounts` | yes - created 1, linked 1, ignored 2 and the list total |
| C8 | `ImportDraftIT` `invalidFileOpensNoDraft` | yes - `import-line-invalid`, no draft row, GET 404 |
| C9 | `ImportLinkIT` `matchingTransactionIsProposed` | yes - LINK with description, date and category of the candidate |
| C10 | `ImportLinkIT` `closestCandidateIsProposed` | yes - order with tie on creation, 3 days in, 4 days, other amount, other type, bank ref and trashed out |
| C11 | `ImportLinkIT` `oneTargetPerReview` | yes |
| C12 | `ImportCommitIT` `linkKeepsTransactionAndStoresBankReference` | yes - category, item, two people, description kept; ref and text stored; one transaction |
| C13 | `ImportCommitIT` `linkConfirmsForecastWithBankDate` | yes - PENDING occurrence becomes ACTUAL on the bank date |
| C14 | `ImportCommitIT` `switchedLinkImportsAsNew` | yes - new row, matched one unchanged (version too) |
| C15 | `ImportCommitIT` `goneTargetImportsAsNew` + `targetLinkedByAnotherCommitImportsAsNew` | yes - both legs; with the ref/text re-check in `linkable` removed the new test fails (500), run at 36e1e739 and restored |
| C16 | `ImportSuggestionsIT` `knownTextSuggestsCategoryAndPeople` | yes - normalised text, most recent non-trashed source, both marks |
| C17 | `ImportSuggestionsIT` `unknownTextHasNoSuggestion` | yes |
| C18 | `ImportSuggestionsIT` `goneCategoryOrPersonIsNotSuggested` | yes - former member and archived contact dropped; categories cannot be archived in this codebase, so the category leg is the wrong-type case (accepted deviation) |
| C19 | `ImportSuggestionsIT` `neutralRowsProposeKind` | yes - card bill and Pix to a member, no category even with a remembered one |
| C20 | `ImportDraftEditIT` `changedSuggestionLosesMark` | yes - unchanged fields keep the mark under the whole-row PATCH, changed ones lose it |
| C21 | `ImportUndoIT` `pastImportsAreListed` | yes |
| C22 | `ImportUndoIT` `undoTrashesCreatedRows` | yes - one IMPORT deletion holding 3 rows |
| C23 | `ImportUndoIT` `undoRevertsLinks` | yes - PENDING, old date, no ref, no text |
| C24 | `ImportUndoIT` `undoKeepsLaterEdits` | yes - edited amount and description kept, date restored |
| C25 | `ImportUndoIT` `secondUndoIsRefused` | yes |
| C26 | `ImportDraftEditIT` `rowChangesAreStored` | yes |
| C28 | `ImportDraftEditIT` `discardDeletesDraft` | yes - 404 slug and the three tables empty |
| C29 | `ImportDraftIT` `secondUploadIsRefusedWhileDraftExists` | yes |
| C30 | `ImportCommitIT` `commitDeletesDraft` | yes |
| C31 | `ImportDraftExpiryIT` `oldDraftsExpire` | yes - 30 days goes, 29 d 23 h stays, 45 days goes |
| C32 | `ImportDraftEditIT` `draftIsOwnersOnly` | yes |
| C34 | `importCounts.test.ts` `disables the commit when nothing is importable` | yes |
| C35 | `ImportCommitIT` `failedCommitKeepsDraft` | yes - the link done before the failure is rolled back too |
| C36 | `ImportCommitIT` `concurrentCommitsStoreEachRowOnce` | yes - two members, sum of created is 30 and 30 rows stored; replaces the deleted `ConcurrentImportIT` test with a stronger case |
| C37 | `ImportCommitIT` `formerMemberCannotCommit` | yes |
| C38 | `ImportUndoIT` `restoredRowsAreNormal` | yes |
| C39 | `ImportUndoIT` `viewerIsRefused` | yes |
| C40 | `ImportDraftRowTest` `actionRules` | yes |
| C41 | `TransactionLinkTest` `linkAndUnlink` | yes |
| C42 | `ImportBatchTest` `undoOnce` | yes |
| C43 | `ImportDraftRowTest` `neutralKindClearsCategory` | yes |
| C44 | `useImportService.test.ts` `useCommitImport > commits and refreshes transactions` | yes - dropping the transactions invalidation fails it (run at HEAD, restored) |
| C45 | `ImportPage.test.tsx` `shows the review after the upload` | yes |
| C46 | `ImportPage.test.tsx` `saves a row change` | yes |
| C47 | `ImportPage.test.tsx` `shows the result after the commit` | yes |
| C48 | `ImportPage.test.tsx` `offers to continue an existing draft` | yes |
| C49 | `ImportPage.test.tsx` `continues with earlier choices` | yes |
| C50 | `ImportPage.test.tsx` `asks before replacing a draft` | yes - the ask, no DELETE before the answer, the continue leg; the discard leg is now C59 |
| C51 | `ImportPage.test.tsx` `undoes a past import after confirmation` | yes |
| C52 | `TransactionsPage.test.tsx` `import opens the import page` | yes |
| C53 | `ImportDraftEditIT` `linkTargetOfAnotherRowIsRefused` | yes for the PATCH and the GET - with the `linkedByOtherRows` guard neutralised it answers 200, not 422 (run, restored); the upload response still lists the taken candidate (finding 5) |
| C54 | `ImportUndoIT` `undoneRowsCanBeImportedAgain` + `TransactionTrashIT` `reimportCreatesATrashedRow` | yes - with `deletion IS NULL` removed from `findExistingSourceRefs` the rows come back ALREADY_IMPORTED and it fails (run, restored) |
| C55 | `ImportUndoIT` `restoreIsRefusedWhenItsBankRowWasImportedAgain` | yes - without the restore check it answers 500 (unique index), not 409 (run, restored) |
| C56 | `importRowForm.test.ts` `sends no contact for a row with a kind, so the server never gets a contact on a card bill` | yes - dropping the kind filter in `toImportRowBody` fails it (run, restored); the sheet leg is held by the sibling unit test and the `NeutralKindDropsContacts` story |
| C57 | `useImportService.test.ts` `useUndoImport > refreshes the list when the batch was already undone` | yes - removing the `onError` invalidation fails it (run, restored) |
| C58 | `i18n.test.ts` `counts in texts > counts the rows of an import result one by one` | yes - exact en and pt-BR strings with singular and plural counts |
| C59 | `ImportPage.test.tsx` `replaces the draft when the member discards it` | yes - DELETE before the second POST and the new review; not re-sending the held file fails it (run, restored) |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1 (Medium) P2-7 "linked by another import between the review and the commit" has no test: dropping the `sourceRef == null && sourceText == null` re-check in `linkable` would make `linkToBank` throw `IllegalStateException` (500) and no test fails | `ImportCommitService.java:150-160`; C15 only trashes the target, C36 has no LINK rows. Throwaway probe at HEAD: two members' drafts link one forecast, the second commit answers 200 `created 1 linked 0` - correct today, unguarded | add a check (IT) where a second member's draft links the forecast another commit already linked; assert 200, `created 1`, `linked 0` | 25693bb9 - C15 (`targetLinkedByAnotherCommitImportsAsNew`) |
| 2 (Low) C50 does not prove the discard leg of the draft conflict | `ImportPage.test.tsx` `asks before replacing a draft` clicks only "Continue review"; `useImportPage.ts:62-71` (`handleConflictDiscard` re-sends the held file) runs in no test | extend the flow test: choose discard, assert DELETE then POST of the held file and the new review | 9bd9be1f, split as C59 in 02dd0417 - C59 |
| 3 (Low) A member can choose, by PATCH, a link target another row of the same review already links; the review then shows two "vincular" rows (N counts both as links) while the commit links one and silently creates the other | spec assumption "not already linked by another row of the same review"; `ImportDraftService.java:157-160` takes candidates of the single row; throwaway probe at HEAD: PATCH 200, commit `created 1 linked 1` | refuse in `changeRow` (422 `import-row-invalid`) a target another row of the draft links, or drop taken candidates from each row's list; add a check | be2ec234 - C53 |
| 4 (Low) Check labels trace to the wrong requirement IDs | tasks.md C28 says IMPR-42 (P5 AC 5 is IMPR-44), C29 says IMPR-44 (P5 AC 4 is IMPR-43), C49 says IMPR-43 (P5 AC 3 is IMPR-42), C50 says IMPR-42 (P5 AC 4 is IMPR-43) per the spec's ID format | correct the IDs in the four check lines | 225b283d - tasks.md C28 IMPR-44, C29 IMPR-43, C49 IMPR-42, C50 IMPR-43 |
| 5 (Low) Right after the upload the review still offers, on a row, a link candidate another row already links; choosing it gets the 422 of C53 instead of not being offered | `ImportDraftService.java:145` `open` answers `ImportDraftResponse.from(draft, candidates)` without `offered(...)`, while `get` (`:159`) and `changeRow` filter; `useOpenImportDraft` puts that response straight into the `importDraft` cache (`useImportService.ts:38`), so the sheet reads it until the first refetch. C53's test checks only the GET | pass the upload's candidates through `offered(draft, candidates)` too, and assert in C53 (or a sibling) that the upload response lists no taken candidate | 1f3a6d46 (C53) |

## Notes

- Known and queued (not findings here): IMPR-37/IMPR-38 have no check; the walk defects (neutral kind on a contact row 422 + toast over the sheet, history not refreshed after a 409 undo, "1 vinculadas", 404 logged on /import with no draft). Details for IMPR-37: `findExistingSourceRefs` (`TransactionRepository.java:171`) has no `deletion IS NULL`, the unique index `uk_transactions_plan_source_ref` (V16) also covers trashed rows, so a new migration must make it partial on `deletion_id IS NULL`. `TransactionTrashIT#reimportSkipsATrashedRow` asserts the opposite of IMPR-37 and has to be inverted. IMPR-38 then needs the restore to check the live ref before clearing `deletion`.
- Declared deviations judged acceptable: T11 lifting only `CategoryCombobox` and `movementKind`; contributors listing and undoing only their own batches (other's batch → 404), which matches the trash rule and the 404-outside-scope rule; batch-not-found on the generic `not-found` slug; the whole-row PATCH (C20 proves unchanged fields keep their mark); IMPR-22 without category archiving (no such concept); `ConcurrentImportIT#twoImportsOfTheSameFileAtOnceStoreEachRowOnce` replaced by C36 (two members, same guarantee); old import ITs ported to draft + commit with equivalent assertions.
- Own examples run at HEAD as a throwaway IT (deleted): accented text "PAGAMENTO ÁGUA SANEAR" vs "pagamento água sanear" is remembered (holds on the Testcontainers locale; `lower()` on non-ASCII depends on the database's LC_CTYPE); undo of a batch whose linked transaction was trashed since answers 200 and unlinks it.
