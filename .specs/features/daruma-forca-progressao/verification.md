# Daruma Força and Progression verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 776d16f0
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AttributeEngineTest` `forcaReadsOnlySetsOfOneToTenRepsOfTheSixRulerLifts` | yes - 12-rep set excluded, leg press absent; no 10/11 boundary case (see F3) |
| C2 | `AttributeEngineTest` `ratioIsTheSetEstimateOverBodyweightAgainstTheSexStandard` | yes |
| C3 | `AttributeEngineTest` `rowAndPullUpRankAgainstTheirStandardsWithBodyweightInThePullUp` | yes - pull-up ratio 1 + 8/30 only holds if bodyweight is added |
| C4 | `SheetIT` `liftShowsRatioTierAndTheSetItCameFrom` | yes |
| C5 | `AttributeEngineTest` `aBetterRulerSetMovesTheLiftTowardTheNextTier` | yes |
| C6 | `AttributeEngineTest` `liftWithOnlySetsAboveTenRepsHasNoTierAndAsksForAShortSet` | yes |
| C7 | `CharacterEngineGoldenTest` `goldenValuesUnderRulesV5` | yes |
| C8 | `AttributeEngineTest` `recordIsTheHeaviestSetWithTiesBrokenByMoreReps` | yes |
| C9 | `SheetIT` `recordsAreTheHeaviestSetsWithTheirReps` | yes |
| C10 | `AttributeEngineTest` `progressionIsTheHeaviestLoadPerSessionPerMachineAndSide` | yes |
| C11 | `SheetIT` `noResponseCarriesAnEstimatedOneRepMax` | yes |
| C12 | `DarumaMcpToolsIT` `verFichaNarratesRatiosAndRecordsWithoutEstimatedKg` | yes |
| C13 | `CharacterEngineTest` `recordAchievementNamesTheSetLoadAndReps` | yes |
| C14 | `NextLoadTest` `allSetsAtTheTopLoadReachedTheTargetRaiseOneStep` | yes - cable and dumbbell steps |
| C15 | `NextLoadTest` `aShortSetAtTheTopLoadKeepsTheLoad` | yes |
| C16 | `NextLoadTest` `lowEnergiaHighFadigaOrPrivadoKeepTheLoadWithTheReason` | yes at unit level; the state-to-holdBack wiring in RegisterService has no test (F2) |
| C17 | `NextLoadTest` `onlyTheSetsAtTheHeaviestLoadAreJudged` | yes |
| C18 | `NextLoadTest` `unilateralRepsAreJudgedPerSide` | yes |
| C19 | `PrefillPlannerTest` `suggestionsOnlyForRoutinesThatListTheExercise` | yes |
| C20 | `PrefillPlannerTest` `chainHintAndNonePrefillsCarryNoSuggestion` | yes |
| C21 | `TrainingRegisterIT` `ownPrefillCarriesTheRoutinesNextLoadSuggestion` | yes |
| C22 | `SheetPage.test.tsx` `shows each lift's ratio and the set it was estimated from` | yes |
| C23 | `SheetPage.test.tsx` `asks for a set of up to 10 reps when a lift has none` | yes |
| C24 | `SheetPage.test.tsx` `writes each record as load x reps` | yes |
| C25 | `TrainingPage.test.tsx` `draws each progression with its first and last heaviest load in kg` | yes |
| C26 | `workoutForm.test.ts` `a routine entry takes its routine's suggestion and an added one does not` | yes |
| C27 | `RegisterWorkoutPage.test.tsx` `prefills the suggested load with its reason line` | yes |
| C28 | `RegisterWorkoutPage.test.tsx` `a suggested load is only a prefill until the sets are confirmed` | yes |
| C29 | `TrainingRegisterIT` `lowEnergiaFromRecordedNightsKeepsTheSuggestedLoadWithTheReason` | yes - real nights drive Energia under 40 through the register endpoint; asserts 30 kg kept and the reason line (closes F2) |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| F1 (minor) Stale 1RM wording in a tool description | `DarumaCharacterTools.java:56` still says "a Forca mostra so o 1RM estimado, sem nivel"; the ficha never returns it now | reword to ratio and set |  ff97a97e (C12) |
| F2 (minor) No test that the register's hold-back comes from the real state | C21 runs with no hold-back; `RegisterService` wiring of `state.status()`/`conditions()` into `NextLoad.holdBack` is covered only by unit tests on hand-built Status | add an IT with Privado de sono or low Energia expecting "Mantem 30 kg hoje: ..." |  ff97a97e (C29) |
| F3 (minor) C1 has no rep 10 vs 11 boundary | test uses 12 and 8 only; a cap shifted to 11 would pass | add 10-rep included and 11-rep excluded sets |  ff97a97e (C1) |
| F4 (cosmetic) Leftover "e1RM" labels | `Sparkline.test.tsx` and `Sparkline.stories.tsx` use "Evolucao do e1RM de Supino" | rename to the new label |  ff97a97e (C25) |

Probed with no finding: no kg 1RM in any response, `DarumaNarration` or web code; barra fixa adds bodyweight in force on the day; heaviest-load-only judgement, per-side reps, thresholds (Energia 40, Fadiga 70), steps (2.5 / 1.0) and no suggestion for chain, hint, none or exercises outside the routine all match the code.
