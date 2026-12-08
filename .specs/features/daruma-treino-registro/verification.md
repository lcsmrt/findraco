# Daruma treino-registro verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 8d839377
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ExerciseCatalogTest` `holdsTheEightNewExercisesWithGroupAndEquipment` | yes |
| C2 | `ExerciseCatalogTest` `onlyTheFourFreeBarbellLiftsAreRulers` | yes |
| C3 | `DarumaMcpToolsIT` `verCatalogoListsTheNewExercises` | yes |
| C4 | `MachineIT` `gymHoldsSeveralNamedMachinesPerExerciseWithBase` | yes |
| C5 | `TrainingMachinesMigrationIT` `buildsOneMachinePerGymAndExerciseAndAttachesEverySet` | yes - Bernal without equipment, Bulk with Supino 20, superseded version and removed session; an equipment row with no set is not seeded but the UNION branch reads right |
| C6 | `TrainingMachinesMigrationIT` `contractLeavesNoSetWithoutMachine` | yes |
| C7 | `WorkoutRecordIT` `setGoesToTheOnlyMachineOfItsExercise` | yes |
| C8 | `WorkoutRecordIT` `claudeWithoutMachineUsesTheLastUsedInThatGym` | yes |
| C9 | `WorkoutRecordIT` `firstSetOfAnExerciseCreatesItsMachineWithBaseZero` | yes |
| C10 | `AttributeEngineTest` `progressionIsPerMachineAndRulerLiftsStayAcrossGyms` | yes |
| C11 | `MachineIT` `renameKeepsSetsHistoryAndEquivalences` | yes |
| C12 | `MachineIT` `repeatedNameIgnoringCaseIsRefused` | yes |
| C13 | `TrainingConfigIT` `cadastrarAcademiaUpsertsMachinesByNameAndNeverRemoves` | yes - second call omits Flexora verde, it survives; set count unchanged |
| C14 | `WorkoutRecordIT` `unilateralSetIsStoredPerSide` | yes |
| C15 | `AttributeEngineTest` `unilateralSetsMakeTheirOwnLine` | yes - asserts both e1RM values |
| C16 | `AttributeEngineTest` `unilateralSetsAreLeftOutOfForca` | yes - heavier unilateral, exact equality |
| C17 | `TrainingPage.test.tsx` `writes por lado after a unilateral load` | yes |
| C18 | `DarumaNarrationTest` `setsSayPorLadoWhenUnilateral` | yes |
| C19 | `WorkoutRecordIT` `schemaVersionOneSetsReadAsBilateral` | yes |
| C20 | `RegisterWorkoutPage.test.tsx` `labels a dumbbell load per dumbbell and a machine load as added to its base` | yes |
| C21 | `DarumaMcpToolsIT` `registrarTreinoDescribesTheLoadConvention` | yes |
| C22 | `RegisterWorkoutPage.test.tsx` `opens from Treino with today and the gym of the last workout` | yes - the Treino link has its own test in TrainingPage.test.tsx |
| C23 | `TrainingRegisterIT` `choosesTheGymOfTheLastWorkout` | yes |
| C24 | `HomePage.test.tsx` `offers Registrar treino on the planned routine with its routine and day` | yes |
| C25 | `RegisterWorkoutPage.test.tsx` `opens with the routine and day of the link` | yes (see finding 4: a stored draft overrides the link) |
| C26 | `RegisterWorkoutPage.test.tsx` `lists the routine exercises in order with their sets` | yes |
| C27 | `PrefillPlannerTest` `ownMachinePrefillsTheLastSessionSets` | yes - load, reps and unilateral mark, last of two sessions |
| C28 | `PrefillPlannerTest` `defaultMachineIsTheLastUsedInThatGym` | yes - other-gym machine used later is ignored |
| C29 | `workoutForm.test.ts` `sends only the checked sets merging equal neighbours` | yes |
| C30 | `RegisterWorkoutPage.test.tsx` `swaps an exercise for this workout only with its own prefill` | yes |
| C31 | `PrefillPlannerTest` `chainConvertsAndRoundsDownToTwoAndAHalf` | no - every machine has base 0, so subtracting the target base and rounding the added load instead of the converted total is not pinned (finding 2) |
| C32 | `PrefillPlannerTest` `dumbbellCarriesTheLastLoadFromAnyMachine` | yes |
| C33 | `PrefillPlannerTest` `noChainLeavesLoadEmptyWithTheLastTimeHint` | yes - exact hint string, null loads |
| C34 | `workoutForm.test.ts` `leaves a never recorded exercise empty with the target as placeholder` | yes |
| C35 | `RegisterWorkoutPage.test.tsx` `switching machine prefills again from the one chosen` | yes |
| C36 | `RegisterWorkoutPage.test.tsx` `Outra máquina creates the machine and uses it` | yes |
| C37 | `RegisterWorkoutPage.test.tsx` `Adicionar exercício appends any catalog exercise` | yes |
| C38 | `RegisterWorkoutPage.test.tsx` `removing an exercise and a set leaves them out of the request` | yes |
| C39 | `RegisterWorkoutPage.test.tsx` `saves the workout and shows Treino with it on top` | yes |
| C40 | `WorkoutAppIT` `appRecordStoresDayGymRoutineMinutesEffortAndSets` | yes |
| C41 | `RegisterWorkoutPage.test.tsx` `marks each out-of-bounds field and sends nothing` | yes |
| C42 | `RegisterWorkoutPage.test.tsx` `keeps everything typed and offers Tentar de novo when saving fails` | yes |
| C43 | `RegisterWorkoutPage.test.tsx` `a second save sends the same key` | yes |
| C44 | `WorkoutAppIT` `sameKeyRecordsOneWorkout` | yes |
| C45 | `RegisterWorkoutPage.test.tsx` `restores the draft until saved or discarded` | yes - restores minutes only, not the list or checked rows; adequate |
| C46 | `RegisterWorkoutPage.test.tsx` `Nova academia creates the gym and chooses it` | yes |
| C47 | `ProposalPlannerTest` `proposesWorkingLoadsOfTheLastOtherMachineAndThisOne` | no - base 0 on every set, so total kg and added kg are indistinguishable (finding 3) |
| C48 | `TrainingPage.test.tsx` `shows each proposal with both working loads` | yes |
| C49 | `ProposalPlannerTest` `noProposalForDumbbellBarbellOrBodyweight` | yes |
| C50 | `EquivalenceIT` `savesBothLoadsAndReps` | yes - also the A/B swap by machine id |
| C51 | `TrainingPage.test.tsx` `saves the edited numbers of a proposal` | yes |
| C52 | `TrainingPage.test.tsx` `Agora não stores nothing and drops the proposal` | no - proves the in-memory drop only; a reload of Treino shows the dismissed pair again (finding 1) |
| C53 | `EquivalenceGraphTest` `convertsThroughTheShortestChainBothDirections` | yes |
| C54 | `EquivalenceGraphTest` `mostRecentSourceBreaksATie` | yes - plus my 3-link tie probe held |
| C55 | `EquivalenceIT` `savingAPairAgainReplacesIt` | yes |
| C56 | `EquivalenceIT` `zeroLoadIsRefused` | yes |
| C57 | `TrainingPage.test.tsx` `refuses a proposal with a load of 0` | yes |
| C58 | `DarumaMcpToolsIT` `registrarTreinoAttachesTheNamedMachine` | yes |
| C59 | `DarumaMcpToolsIT` `unknownMachineNameRefusesNamingTheGymMachines` | yes |
| C60 | `DarumaMcpToolsIT` `registrarTreinoStoresUnilateral` | yes |
| C61 | `DarumaMcpToolsIT` `verTreinoListsMachinesAndEquivalences` | yes |
| C62 | `EquivalenceGraphTest` `ignoresPathsThatRevisitAMachine` | yes |
| C63 | `workoutForm.test.ts` `lists an exercise the routine repeats twice with the same prefill` | yes |
| C64 | `RegisterWorkoutPage.test.tsx` `an empty routine shows Adicionar exercício` | yes |
| C65 | `TrainingRegisterIT` `prefillReadsTheCorrectedVersion` | yes - 25 kg of the second version, not 20 |
| C66 | `AttributeEngineTest` `recordsArePerMachineAndSide` | yes |
| C67 | `RegisterWorkoutPage.test.tsx` `Editar máquina renames the machine and sets its base` | yes |
| C68 | `TrainingPage.test.tsx` `edits a machine name and base weight from Treino` | yes |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A proposal already saved or dismissed ("Agora não") comes back when Treino is reloaded, against TRR-05 AC4 | `proposalsState.ts` reads the proposals from router `location.state`, and `TrainingPage.tsx:15` seeds `useState` from it; `drop` only edits that state, so a reload (history state survives) lists the same pairs again. A saved pair would overwrite a later edited equivalence. C52's test only asserts the card disappears in memory | clear the router state when a proposal is answered (`navigate(..., {replace: true, state: {proposals: remaining}}`) or keep answered pairs on the device; add a test that remounts Treino with the same history state after "Agora não" and expects no card | 2ad38973; `TrainingPage.test.tsx` `an answered proposal does not come back when Treino is opened again` |
| Chain prefill rounds the added load, not the converted load, and subtracts the target base; no test pins either | `PrefillPlanner.java` CHAIN: `LoadRounding.down(set.totalKg() * ratio - machine.baseKg())`; spec TRR-04 AC5 rounds "the converted load"; `PrefillPlannerTest#chainConvertsAndRoundsDownToTwoAndAHalf` builds every machine with base 0 | add a case with a target base that is not a multiple of 2.5 (for example 4 kg) asserting the exact added value and decide which quantity is rounded; amend the spec wording if the added load is meant | 2ad38973; `PrefillPlannerTest` `chainConvertsAndRoundsDownToTwoAndAHalf` (bases 5 and 4) and spec TRR-04 AC5 clarified |
| The proposal's A and B are total kg (base + added) but C47 cannot tell total from added | `ProposalPlannerTest` uses `new SetInput(exercise, 0, kg, ...)`, base 0 on all sets; swapping `totalKg()` for `addedKg()` in `WorkingLoad`/`ProposalPlanner` keeps it green (only `WorkoutAppIT` loadA 30 vs set 20 would catch it, and it is not the check's proof) | give the Bernal and Bulk sets non-zero bases in C47's test and assert the totals | 2ad38973; `ProposalPlannerTest` `proposesWorkingLoadsOfTheLastOtherMachineAndThisOne` (bases 5 and 4, totals 25 and 19) |
| A stored draft silently overrides the link of Início | `initialValues.ts`: `values?.routine ?? asked` and `values?.day ?? params.get("dia")`; with a draft kept, "Registrar treino" for planned routine B today opens the draft's routine and day, against TRR-04 AC2; no test covers link plus draft | decide the precedence (a link with routine and day should win, or the screen should say a draft was restored) and add the test | 2ad38973; `RegisterWorkoutPage.test.tsx` `a stored draft of another routine or day gives way to the link` and `a stored draft of the same routine and day as the link keeps what was typed` |

Probe: own tests at HEAD, deleted after running: a 3-link chain tie (depth 3 both sides, ratios 1/8 and 1/3, source chosen by most recent use, then the order swapped) held; working load with two loads tied on set count (20 x2 vs 25 split in two entries) gave 25 kg x10 and a base-plus-added load summed to its total, and `LoadRounding` gave 22.4999 to 20, 22.5 to 22.5, 0.3 to 0. Migration, ruler, Força, `cadastrar_academia`, only-checked and idempotency held. Note, not a finding: two equal-length paths from the same source with different ratios pick the first by link order (unspecified).
