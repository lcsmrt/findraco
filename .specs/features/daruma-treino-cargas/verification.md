# Daruma: correct workout loads verification

**Verdict**: FAIL (round 1); findings closed in round 2
**Proofs**: `proofs.md` at 187d1f4c (branch HEAD f2d4aa10, proofs-only commit on top)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `WorkoutRecordIT` `aSetTotalIsTheMachinesCurrentBasePlusItsLoad` | round 2: yes - records at 20, machine set to 18, asserts 23; fails on the `w.base_kg` mutation (70008104). Round 1: no - the base at record time and now are both 18; with `SELECT` reverted to `w.base_kg` it still passes (mutation run) |
| C2 | `WorkoutRecordIT` `aBaseChangeRewritesEveryPastTotalOnThatMachine` | round 2: yes - asserts sessions, Evolução, Recordes and Força after the change; fails on the mutation (70008104). Round 1: no - asserts the repository session totals (and the machine's own `baseKg`), not the Evolução, Recordes or Força that BASE-02 names; fails on the `w.base_kg` mutation for sessions only |
| C3 | `WorkoutRecordIT` `aBaseChangeKeepsLoadRepsAndSets` | yes |
| C4 | `WorkoutRecordIT` `aBaseChangeLeavesOtherMachinesAlone` | yes - fails on the `w.base_kg` mutation; agachamento stays 25 |
| C5 | `WorkoutRecordIT` `aNewSetTotalsWithTheCurrentBase` | yes - the reply's total is built from the machine at record time |
| C6 | `ExerciseTest` `exactlyTheDumbbellExercisesArePerSide` | yes - both directions; V12's hard-coded list matches the 9 HALTER codes of the enum |
| C7 | `workoutForm.test.ts` `a new row starts with the exercise's per-side default` | yes - for the initial rows of an added exercise (dumbbell true, cable false) |
| C8 | `ExerciseCard.test.tsx` `the per-side toggle sends the player's choice` | yes - form state is what `toRequest` sends; the add-set path it uses is only the no-previous-row fallback (see finding 4) |
| C9 | `DarumaMcpToolsIT` `aSetWithoutASideTakesTheExerciseDefault` | yes - fails with the old `booleanOrFalse` |
| C10 | `DarumaMcpToolsIT` `aSentSideOverridesTheDefault` | yes |
| C11 | `DarumaMcpToolsIT` `theCatalogSaysWhichExercisesArePerSide` | yes |
| C12 | `DarumaMigrationsIT` `aDumbbellSetStoredTogetherReadsPerSideAfterV12` | yes |
| C13 | `DarumaMigrationsIT` `aMachineSetStoredTogetherStaysTogetherAfterV12` | yes |
| C14 | `TrainingReadIT` `elevacaoLateralBecomesOnePerSideLineAfterV12` | round 2: yes - two lines before V12, one per-side line with points [4, 5] after, read from `GET /training` (70008104). Round 1 (`DarumaMigrationsIT`): no - asserts the rows in SQL (distinct machine+side, loads 4 > 5), not the progression line PAST-03 says the system shows; it re-implements the grouping key instead of reading it |
| C15 | `TrainingRegisterIT` `theRegisterPlanSaysWhichExercisesArePerSide` | round 2: yes - perSide true for Elevação lateral, false for Puxada frontal; fails when `ExercisePlanResponse` passes false (70008104) |
| C16 | `ExerciseCard.test.tsx` `an added set copies the side of the set before it` | round 2: yes - toggles off then adds; failed before 73e932ab (the copy read the stale field array) |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C1 passes when totals read the stored base, so it does not hold "current base" | Mutation `m.base_kg` -> `w.base_kg` in `WorkoutRepository.SELECT`: C1 and C5 pass, only C2 and C4 fail | Make the stored base differ from the machine's: record at 20, set 18 before reading (or insert a set with `base_kg` 20 on an 18 kg machine) and assert 23 |70008104 |
| C2 holds BASE-02 in one of the four places it names | `WorkoutRecordIT:296-303` reads `workouts.sessionsOf` and the machine `baseKg`; nothing reads Evolução (`progression`), Recordes (`records`) or Força (`forca.lifts`) after the change. A throwaway IT at HEAD showed all four follow (agachamento base 0 -> 12: sessions 27, progression 27, records 27, forca setKg 27), so the code holds; the test does not | Extend C2 to read `GET /training` (`sessions[].sets[].totalKg`, `progression[].points[].kg`) and `GET /sheet` (`records[].value`, `forca.lifts[].setKg`) after the base change and assert the new total in each |70008104 |
| C14 asserts the data precondition, not the shown progression (worker-declared deviation, not acceptable as is) | `DarumaMigrationsIT` C14 counts `DISTINCT machine_id + unilateral` in SQL; if `AttributeEngine` grouped by anything else (gym, machine name, base) the test stays green while two lines show. A throwaway IT at HEAD (Elevação lateral 4 kg together + 5 kg per side on one machine, V12 statements applied, then `GET /training`) gave one line, `unilateral: true`, points 4.0 and 5.0, so the code holds. Production `ver_treino` confirms both Elevação lateral sets are on machine 3 | Add an IT that records the two sessions, runs the V12 statements on the daruma schema and asserts `progression` has one Elevação lateral line, per side, points [4, 5]; point C14's proof at it |70008104 |
| "Adicionar série" copies the previous row's side instead of starting at the exercise default (SIDE-02 AC 2) | `ExerciseCard.tsx:60` `unilateral: last?.unilateral ?? plan?.perSide`; on a dumbbell exercise whose last row was turned off, a new row starts off. C8 removes every row first, so only the fallback is tested. The inline Design chose copy-last, but the approved AC says the added row starts at the exercise's default | Ask Lucas: either use `plan.perSide` for every added row (and test add-after-toggle), or keep copy-last and append a new criterion (new ID) saying an added row copies the previous row's side, with its check |73e932ab |
| The register plan's `perSide` (the field the web reads) has no test | `ExercisePlanResponse.of` passes `exercise.perSide()`; no API test reads `perSide` from the register response (grep of `daruma/api/src/test`: only the catalog and `ExerciseTest`). Swapping it for `convertible()` or `false` fails no check, and the web tests use hand-set fixtures | Assert `perSide` true for a dumbbell and false for a cable in the register endpoint's response (e.g. in the register IT) |70008104 |

Notes (no finding): every reader of totals (sessions, progression, records, Força, prefill, `NextLoad`, `PrefillPlanner` equivalences, narration) goes through `WorkoutRepository.SELECT`, so they all follow `m.base_kg`; only `AccountExportRepository` dumps the raw `workout_sets.base_kg`, which is the base at record time (a raw fact, not a total). Removing `BILATERAL_ONLY_SCHEMA` changes nothing else: no other code reads `schema_version` of workouts; V12's second statement covers schema-1 non-dumbbell sets, untested but only reachable if such a set had `unilateral = true`. `schemaVersionOneSetsReadAsBilateral` was changed to insert `false` and is now vacuous. `findByKey` replays now show the current base, consistent with BASE-01. Prefilled rows keep the side of the set they come from (`rowsOf`), as the Design says.
