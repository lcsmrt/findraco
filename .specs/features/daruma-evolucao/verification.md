# Daruma Evolução verification

**Verdict**: FAIL (round 1); every finding closed in e0195543, proofs green at round 2
**Proofs**: `proofs.md` at e0195543 (round 2, after the fix)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `TrainingPage.test.tsx` `Evolução opens the Evolução page on the Força tab` | yes |
| C2 | `EvolutionEngineTest#linesKeepTheProgressionOrder` | yes - same comparator as the removed `progression()`; machine and side order discriminated |
| C3 | `EvolutionEngineTest#pointIsTheDaysBestEpleyEstimateAmongWorkingSets` | yes |
| C4 | `EvolutionEngineTest#bandFollowsTheMarginFormulaAndOneRepHasNone` | yes - low/high to 1e-3, 3- and 10-rep margins, 1 rep with no band |
| C5 | `chartGeometry.test.ts` `places each band from its low to its high` | yes |
| C6 | `EvolutionEngineTest#lineIsTheBestPointOfTheSessionAndThe59DaysBefore` | yes - day +59 in, day +60 out |
| C7 | `chartGeometry.test.ts` `draws the line as steps between sessions` | yes |
| C8 | `EvolutionEngineTest#headlineIsTheBestPointOfTheLast60DaysWithItsChangeAndMargin` | no - the point outside the window (25x10, 33,3 kg) is lighter than the headline, so an all-time best headline passes too |
| C9 | `EvolutionPage.test.tsx` `shows each line with its headline, source set, change and margin` | yes |
| C10 | `EvolutionPage.test.tsx` `shows the last estimate with its date when no session in 60 days` | yes (web only; engine side held by the unlisted `staleHeadlineIsTheLastPointWithItsDate`) |
| C11 | `TrainingReadIT#evolutionMarksRulerLifts` | yes |
| C12 | `EvolutionPage.test.tsx` `marks ruler lifts with Força` | yes |
| C13 | `EvolutionEngineTest#warmUpsNeverCount` | yes - the warm-up would estimate 58,3 kg; points, line, headline, change and records all asserted |
| C14 | `EvolutionPage.test.tsx` `starts on Até 10 reps` | yes |
| C15 | `EvolutionPage.test.tsx` `Todas shows the warning and the sets above 10 reps` | yes |
| C16 | `EvolutionEngineTest#allViewIncludesSetsOfAnyReps` | yes |
| C17 | `EvolutionPage.test.tsx` `Até 10 reps again hides the warning` | yes |
| C18 | `EvolutionEngineTest#upToTenLeavesOutSetsAboveTenAndCountsThem` | yes - counts series (4), not entries (2); 10 reps kept |
| C19 | `EvolutionPage.test.tsx` `counts the sets the filter left out` | yes - plural and singular |
| C20 | `EvolutionPage.test.tsx` `a line with sets only above 10 reps shows the note and no chart` | yes |
| C21 | `EvolutionEngineTest#bodyweightSetAddsTheBodyweightOnTheSessionDay` | yes - a later 70 kg weight is ignored |
| C22 | `EvolutionPage.test.tsx` `a bodyweight card shows corpo plus the added load` | yes |
| C23 | `EvolutionPage.test.tsx` `Como foi estimado names the bodyweight and its day` | yes |
| C24 | `EvolutionEngineTest#bodyweightLineWithoutWeightIsMissing` | yes |
| C25 | `EvolutionPage.test.tsx` `a bodyweight card without weight asks to register it` | yes |
| C26 | `RegisterWorkoutPage.test.tsx` `offers Aquecimento on each set, off by default` | yes |
| C27 | `RegisterWorkoutPage.test.tsx` `sends a set marked Aquecimento as a warm-up` | yes |
| C28 | `WorkoutAppIT#warmUpSetIsStoredAndReturned` | yes - response and stored column |
| C29 | `TrainingPage.test.tsx` `marks warm-up sets in the session list` | yes |
| C30 | `WorkoutRecordIT#registrarTreinoStoresAquecimentoAsAWarmUp` | yes |
| C31 | `WorkoutAppIT#setWithoutWarmupIsAWorkingSet` | yes (migration default `false` read in the SQL) |
| C32 | `AttributeEngineTest#forcaAndHeaviestSetRecordsSkipWarmUps` | yes |
| C33 | `NextLoadTest#warmUpsAreLeftOutOfTheSuggestion` | yes - the warm-up is the heaviest set |
| C34 | `PrefillPlannerTest#prefillLeavesWarmUpsOut` | yes |
| C35 | `EvolutionEngineTest#recentRecordsAreTheFiveNewest` | yes |
| C36 | `EvolutionPage.test.tsx` `Recordes shows the five newest records` | yes |
| C37 | `EvolutionPage.test.tsx` `Recordes lists each line with its count and last day` | yes |
| C38 | `EvolutionPage.test.tsx` `a line row opens its record table` | yes (order comes from the API, held by C39) |
| C39 | `EvolutionEngineTest#recordTableKeepsTheHeaviestPerRepsWithoutDominatedRows` | yes - tie keeps the earliest day, equal-load domination dropped |
| C40 | `EvolutionEngineTest#bodyweightRecordsCarryTheAddedLoad` | yes |
| C41 | `EvolutionPage.test.tsx` `bodyweight records show the added load` | yes |
| C42 | `SheetIT#sheetRecordsLeaveTrainingOut` | yes |
| C43 | `SheetIT#forcaListsUnmeasuredLiftsAndTheMeasuredCount` | yes |
| C44 | `SheetPage.test.tsx` `Força lists unmeasured lifts as Ainda não medido` | yes |
| C45 | `SheetPage.test.tsx` `Força says how many of the six lifts make the mean` | yes |
| C46 | `DarumaNarrationTest#trainingNarratesStrengthWithMarginAndSource` | yes - exact string; stale line left out |
| C47 | `DarumaNarrationTest#trainingNarratesRecordTables` | yes |
| C48 | `TrainingReadIT#trainingCarriesEvolutionAndRecentRecords` | yes (asserts the REST read; `ver_treino` calls the same `TrainingReadService.training`) |
| C49 | `EvolutionEngineTest#singlePointHasNoChange` | yes |
| C50 | `EvolutionEngineTest#onlyWarmUpSessionAddsNoPoint` | yes |
| C51 | `EvolutionEngineTest#bandAbove30RepsUsesTheSameFormula` | no - tests exactly 30 reps, not above 30, and only the margin (no low/high) |
| C52 | `EvolutionPage.test.tsx` `no sessions shows the empty message on both tabs` | yes |
| C53 | `EvolutionEngineTest#bodyweightBeforeTheFirstWeighInUsesTheFirstWeight` | yes - added to close a finding (e0195543) |
| C54 | `TrainingReadIT#evolutionMarksRulerLifts` | yes - added to close a finding (e0195543) |
| C55 | `ProposalPlannerTest#warmUpsAreLeftOutOfProposals` | yes - added to close a finding (e0195543) |
| C56 | `workoutForm.test.ts` `keeps a warm-up apart from an equal working set` | yes - added to close a finding (e0195543) |
| C57 | `DarumaNarrationTest#setsMarkWarmUps` | yes - added to close a finding (e0195543) |
| C58 | `TrainingPage.test.tsx` `Evolução is offered with no sessions and opens on the empty message` | yes - added to close a finding (e0195543) |

tasks.md `## Checks` lists C1..C52; the "55 pass" in `proofs.md` counts the three Build rows.

Own examples, run at 2e117845 as a throwaway `EvolutionEngine` test (deleted): a 50x10 point exactly 60 days ago and a 30x10 point 59 days ago give the 59-day point as headline, not stale (pass); a lone point exactly 60 days ago is stale (pass); 10 reps in and 11 out under UP_TO_TEN, hidden 1 (pass); no sessions give no lines and no recent records (pass); a same-day tie in recent records keeps line order, then fewest reps (pass); the band at 40 reps matches the formula for low, high and estimate (pass). Two more probes show rules no check names, listed below: a weight recorded only after the session is used, and a unilateral supino line comes back `rulerLift: true`.

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C8 does not prove the 60-day window of the headline | `EvolutionEngineTest.java` `headlineIsTheBestPointOfTheLast60DaysWithItsChangeAndMargin`: the out-of-window point (25x10 = 33,3 kg) is lighter than the 40 kg headline, so a headline of the best point of all time passes too | make the out-of-window point the heaviest (for example 50x10 at 61 days) and assert the headline is the in-window 40 kg point; add the 60/59-day boundary | e0195543 - out-of-window point now heavier, plus the 60/59-day edge; C8 |
| C51 tests at 30 reps, not above 30 | `bandAbove30RepsUsesTheSameFormula` uses `15 x 30` and asserts only `margin()` | use a set of more than 30 reps (for example 40) and assert `lowKg`/`highKg` against the formula | e0195543 - 40 reps with low/high asserted; C51 |
| A unilateral ruler-lift line carries the "Força" tag, but Força does not count unilateral sets | `EvolutionLineResponse.of` sets `rulerLift = exercise.rulerLift()`; the probe gives `rulerLift=true` for a unilateral supino line, while `AttributeEngine` skips `set.unilateral()`. Its own doc says "rulerLift: it counts toward Força" | set `rulerLift` only on the bilateral cross-gym line (`rulerLift && !unilateral`) and add a check | e0195543 - `rulerLift && !unilateral`; EVO-08 AC2, C54 |
| The bodyweight falls back to the first weight recorded after the session, a rule nothing specifies or checks | `EvolutionEngine.bodyweightOn` uses `weights.firstEntry()` when nothing is on or before the day; the probe used a weight recorded today for a session 10 days earlier. EVO-03 AC1 says "the bodyweight in force on the session day" | decide the rule with the user (fallback, or treat it as missing), then add a criterion and a check | e0195543 - kept: the same fallback Força already uses (`AttributeEngine.bodyweightOn`), so page and Ficha agree; EVO-08 AC1, C53 |
| Warm-ups left out of equivalence proposals, with no test | `ProposalPlanner.proposals` and its other-machine loop gained `!set.warmup()`; no test names it | add a `ProposalPlannerTest` case where a warm-up would change the proposal | e0195543 - EVO-08 AC3, C55 |
| `toRequest` keeps a warm-up row apart from an equal working row, with no test | `workoutForm.ts` `last.warmup === warmup`; C27's rows differ in load and reps too, so deleting the condition merges "20x10 aquecimento" + "20x10" into one working entry and no test fails | add a `workoutForm.test.ts` case with two equal rows that differ only in the warm-up mark | e0195543 - EVO-08 AC4, C56 |
| `ver_treino` marks warm-up sets "(aquecimento)", with no test | `DarumaNarration.sets` adds `" (aquecimento)"`; no `DarumaNarrationTest` asserts it | assert the suffix in a narration test | e0195543 - EVO-08 AC5, C57 |
| The Evolução button shows only when sessions exist, a rule no check names | `TrainingView.tsx` `sessions.length > 0 &&` around the link; with no sessions, the page's empty state (C52) can be reached only by URL | confirm the rule (or always show the button) and cover it in `TrainingPage.test.tsx` | e0195543 - the button is always offered; EVO-08 AC6, C58 |
