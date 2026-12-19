# Daruma Evolução Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-evolucao/spec.md` (approved 2026-12-18)
**Design**: `.specs/features/daruma-evolucao/design.md`
**Status**: Approved
**Approved**: 2026-12-18 - user: "Só faz"
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd daruma/web && pnpm exec tsc -b; cd daruma/web && pnpm run lint
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --reporter=verbose

**Proofs:** backend proofs are lone Maven commands selecting one method (`-Dtest='Class#method'` / `-Dit.test='Class#method'`), batched by `check_proofs.py`. daruma-web proofs read the `Run daruma` output, `✓ <describe> > <it>`. A task that renames a test updates its check in the same commit.

**Constraints:** never run two test runners at once; never push without the user's go-ahead ("subir" = PR → CI → merge → deploy).

---

## Test Coverage Matrix

> Generated from codebase and spec. Guidelines found: `CLAUDE.md` (monorepo root), `daruma/web/vite.config.ts` projects, existing tests under `daruma/api/src/test` and `daruma/web/src`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| --- | --- | --- | --- | --- |
| Engine / model (pure rules) | unit | 1:1 to spec ACs and edge cases | `daruma/api/src/test/java/**/*Test.java` | `./mvnw -B test -Dtest=...` |
| Endpoint / repository / MCP tool | integration | each rule the slice adds, status and body | `daruma/api/src/test/java/**/*IT.java` | `./mvnw -B verify -Dit.test=...` |
| Narration | unit | each sentence the spec names | `DarumaNarrationTest` | `./mvnw -B test -Dtest=DarumaNarrationTest` |
| Web utils | unit | each branch | `daruma/web/src/**/utils/*.test.ts` | `pnpm exec vitest run --project=unit` |
| Web pages (containers) | flow test with MSW | each state and gesture in the spec | `daruma/web/src/features/**/*Page.test.tsx` | `pnpm exec vitest run --project=unit` |
| Web presentational components | story per state | renders each state | `*.stories.tsx` | storybook (CI) |
| Migration | integration | applies | `DarumaMigrationsIT` | `./mvnw -B verify` |
| Release version (`package.json`) | none | build gate only | - | build gate only |

## Gate Check Commands

| Gate Level | When to Use | Command |
| --- | --- | --- |
| Quick | unit-only tasks | `cd daruma/api && ./mvnw -B -q test -Dtest='<Class>'` or `cd daruma/web && pnpm exec vitest run --project=unit <path>` |
| Full | tasks with ITs | `cd daruma/api && ./mvnw -B verify` |
| Build | web tasks and the end | `cd daruma/web && pnpm exec tsc -b && pnpm run lint && pnpm exec vitest run --project=unit` |

---

## Execution Plan

### Phase 1: API

**Tier**: core

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: Web

**Tier**: core

```
T6 → T7 → T8 → T9 → T10 → T11
```

---

## Task Breakdown

### T1: Store warm-up sets

**What**: `warmup` column (V10), `SetInput.warmup`, request/entry/command fields, schema version 3, `aquecimento` in `registrar_treino`, `WorkoutSetResponse.warmup`.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/training/service/WorkoutService.java`
**Depends on**: None
**Reuses**: the `unilateral` field's path end to end
**Requirement**: EVO-04

**Done when**:

- [x] C28, C30, C31 pass
- [x] Full gate passes

**Tests**: integration
**Gate**: full

---

### T2: Leave warm-ups out of the rules

**What**: skip warm-up sets in Força, heaviest-set records, NextLoad, PrefillPlanner and ProposalPlanner.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: T1
**Reuses**: existing filters on `unilateral`
**Requirement**: EVO-04

**Done when**:

- [x] C32, C33, C34 pass

**Tests**: unit
**Gate**: quick

---

### T3: EvolutionEngine

**What**: `Strength` (epley, band, margin), `ProgressionLine`, `EvolutionEngine` with both views, headline, change, hidden count, record tables and recent records; wired into `CharacterEngine`/`CharacterState` replacing `progression()`.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/EvolutionEngine.java`
**Depends on**: T2
**Reuses**: `AttributeEngine` line grouping and `bodyweightOn`
**Requirement**: EVO-01, EVO-02, EVO-03, EVO-05

**Done when**:

- [x] C2–C4, C6, C8, C13, C16, C18, C21, C24, C35, C39, C40, C50–C52 pass

**Tests**: unit
**Gate**: quick

---

### T4: Responses and contract

**What**: `TrainingResponse.evolution`/`recentRecords` with their records, progression types deleted, Ficha records without training, `ForcaResponse` measured count and unmeasured lifts, OpenAPI regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/training/response/TrainingResponse.java`
**Depends on**: T3
**Reuses**: `SheetResponse` mappers
**Requirement**: EVO-05, EVO-06, EVO-07

**Done when**:

- [x] C11, C42, C43, C49 pass; `DarumaOpenApiSnapshotIT` green with the regenerated file

**Tests**: integration
**Gate**: full

---

### T5: ver_treino narration

**What**: `DarumaNarration.training` narrates força estimada and record tables; `ver_treino` description updated; warm-up sets marked in `sets`.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/DarumaNarration.java`
**Depends on**: T4
**Reuses**: `Kg.format`, `dayAndMonth`
**Requirement**: EVO-07

**Done when**:

- [x] C47, C48 pass; full API gate passes

**Tests**: unit
**Gate**: full

---

### T6: Web contract and warm-up in the register form

**What**: `dtos.ts` and fixtures for the new contract; `warmup` in `workoutForm`, a "Aquecimento" toggle in `SetRow`, warm-up marks in `SessionsPanel`.
**Where**: `daruma/web/src/features/training/utils/workoutForm.ts`
**Depends on**: None (Phase 1 done)
**Reuses**: `CheckToggle`, `unilateral` handling
**Requirement**: EVO-04

**Done when**:

- [x] C26, C27, C29 pass

**Tests**: unit
**Gate**: build

---

### T7: Chart geometry and StrengthChart

**What**: `chartGeometry` (x by time, y scale, band rects, step path) with tests; `StrengthChart` SVG with a story.
**Where**: `daruma/web/src/features/training/utils/chartGeometry.ts`
**Depends on**: T6
**Reuses**: theme tokens from `Sparkline`
**Requirement**: EVO-01

**Done when**:

- [x] C5, C7 pass

**Tests**: unit
**Gate**: quick

---

### T8: Evolução page, Força tab

**What**: route `/treino/evolucao`, `EvolutionPage` + `EvolutionView` with tabs, `RepFilter`, `StrengthCard` (+ stories), the Treino link; `ProgressionPanel` removed.
**Where**: `daruma/web/src/features/training/EvolutionPage.tsx`
**Depends on**: T7
**Reuses**: `TrainingPage` loading/error, `Panel`, `LinkButton`, `formatLoad`
**Requirement**: EVO-01, EVO-02, EVO-03

**Done when**:

- [x] C1, C9, C10, C12, C14, C15, C17, C19, C20, C22, C23, C25, C53 pass

**Tests**: unit
**Gate**: build

---

### T9: Recordes tab

**What**: `RecordsTab` (recent list, rows per line, table on tap) with a story.
**Where**: `daruma/web/src/features/training/components/RecordsTab.tsx`
**Depends on**: T8
**Reuses**: `formatLoad`, `dayMonth`
**Requirement**: EVO-05

**Done when**:

- [x] C36, C37, C38, C41 pass

**Tests**: unit
**Gate**: build

---

### T10: Ficha Força transparency

**What**: unmeasured lifts and "Média de N dos 6 levantamentos" in the Força details.
**Where**: `daruma/web/src/features/sheet/components/AttributeDetails.tsx`
**Depends on**: T9
**Reuses**: existing lift rows
**Requirement**: EVO-06

**Done when**:

- [x] C44, C45 pass

**Tests**: unit
**Gate**: build

---

### T11: Release

**What**: daruma-web prerelease bump.
**Where**: `daruma/web/package.json`
**Depends on**: T10
**Reuses**: previous `chore(release)` commits
**Requirement**: EVO-01

**Done when**:

- [x] version is `0.2.0-beta.13`

**Tests**: none
**Gate**: build

**Commit**: `chore(release): 0.2.0-beta.13`

---

## Checks

**C1** - Using "Evolução" on Treino opens the Evolução page on its Força tab (EVO-01, AC 1)
Proof: run daruma | ✓ TrainingPage > Evolução opens the Evolução page on the Força tab

**C2** - Lines come in today's progression order, one per line with a working set in the filter (EVO-01, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#linesKeepTheProgressionOrder' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - A point is the day's best Epley estimate among working sets in the filter (30×10 and 32,5×6 → 40) (EVO-01, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#pointIsTheDaysBestEpleyEstimateAmongWorkingSets' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - The band follows the margin formula (±7,2% at 10 reps) and a one-rep point has none (EVO-01, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bandFollowsTheMarginFormulaAndOneRepHasNone' -Dsurefire.failIfNoSpecifiedTests=true

**C5** - The chart draws each band from low to high (EVO-01, AC 4)
Proof: run daruma | ✓ chartGeometry > places each band from its low to its high

**C6** - The line at a session is the best point of it and the 59 days before (EVO-01, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#lineIsTheBestPointOfTheSessionAndThe59DaysBefore' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - The chart draws the line as steps between sessions (EVO-01, AC 5)
Proof: run daruma | ✓ chartGeometry > draws the line as steps between sessions

**C8** - The headline is the best point of the last 60 days with its set, change and margin (EVO-01, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#headlineIsTheBestPointOfTheLast60DaysWithItsChangeAndMargin' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - Each card shows força estimada, "25 kg × 10 em 03/12", the change and "±7%" (EVO-01, AC 6)
Proof: run daruma | ✓ EvolutionPage > shows each line with its headline, source set, change and margin

**C10** - With no point in 60 days the headline is the last point, dated, with "Sem treino nos últimos 60 dias" (EVO-01, AC 7)
Proof: run daruma | ✓ EvolutionPage > shows the last estimate with its date when no session in 60 days

**C11** - The six ruler lifts are flagged rulerLift (EVO-01, AC 8)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#evolutionMarksRulerLifts' -Dsurefire.skip=true

**C12** - Ruler-lift cards carry the "Força" tag (EVO-01, AC 8)
Proof: run daruma | ✓ EvolutionPage > marks ruler lifts with Força

**C13** - Warm-up sets never count in points, line, headline, change or records (EVO-01, AC 9)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#warmUpsNeverCount' -Dsurefire.failIfNoSpecifiedTests=true

**C14** - The page opens on "Até 10 reps" (EVO-02, AC 1)
Proof: run daruma | ✓ EvolutionPage > starts on Até 10 reps

**C15** - "Todas" includes every set and shows the precision warning (EVO-02, AC 2)
Proof: run daruma | ✓ EvolutionPage > Todas shows the warning and the sets above 10 reps

**C16** - The ALL view includes sets of any reps (EVO-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#allViewIncludesSetsOfAnyReps' -Dsurefire.failIfNoSpecifiedTests=true

**C17** - "Até 10 reps" again hides the warning (EVO-02, AC 3)
Proof: run daruma | ✓ EvolutionPage > Até 10 reps again hides the warning

**C18** - UP_TO_TEN leaves out sets above 10 reps and counts them (EVO-02, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#upToTenLeavesOutSetsAboveTenAndCountsThem' -Dsurefire.failIfNoSpecifiedTests=true

**C19** - The card says "N séries com mais de 10 reps ficaram de fora (filtro)." (EVO-02, AC 4)
Proof: run daruma | ✓ EvolutionPage > counts the sets the filter left out

**C20** - A line with sets only above 10 reps shows its note and no chart (EVO-02, AC 5)
Proof: run daruma | ✓ EvolutionPage > a line with sets only above 10 reps shows the note and no chart

**C21** - A bodyweight set adds the bodyweight in force on the session day (62 + 5 × 8 → 84,9) (EVO-03, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightSetAddsTheBodyweightOnTheSessionDay' -Dsurefire.failIfNoSpecifiedTests=true

**C22** - A bodyweight card shows "corpo + 5 kg × 8" (EVO-03, AC 2)
Proof: run daruma | ✓ EvolutionPage > a bodyweight card shows corpo plus the added load

**C23** - "Como foi estimado" names the bodyweight, its day and that it changes with weight (EVO-03, AC 3)
Proof: run daruma | ✓ EvolutionPage > Como foi estimado names the bodyweight and its day

**C24** - A bodyweight line with no weight recorded is bodyweightMissing (EVO-03, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightLineWithoutWeightIsMissing' -Dsurefire.failIfNoSpecifiedTests=true

**C25** - That card asks to register the weight, with no chart (EVO-03, AC 4)
Proof: run daruma | ✓ EvolutionPage > a bodyweight card without weight asks to register it

**C26** - The register form offers "Aquecimento" per set, off by default (EVO-04, AC 1)
Proof: run daruma | ✓ RegisterWorkoutPage > offers Aquecimento on each set, off by default

**C27** - A set marked aquecimento is sent and stored as a warm-up (EVO-04, AC 2)
Proof: run daruma | ✓ RegisterWorkoutPage > sends a set marked Aquecimento as a warm-up

**C28** - The API stores and returns a warm-up set (EVO-04, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#warmUpSetIsStoredAndReturned' -Dsurefire.skip=true

**C29** - The session list marks warm-up sets (EVO-04, AC 2)
Proof: run daruma | ✓ TrainingPage > marks warm-up sets in the session list

**C30** - registrar_treino with aquecimento: true stores a warm-up (EVO-04, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#registrarTreinoStoresAquecimentoAsAWarmUp' -Dsurefire.skip=true

**C31** - A set told without warmup is a working set (old rows default false) (EVO-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#setWithoutWarmupIsAWorkingSet' -Dsurefire.skip=true

**C32** - Força and heaviest-set records skip warm-ups (EVO-04, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaAndHeaviestSetRecordsSkipWarmUps' -Dsurefire.failIfNoSpecifiedTests=true

**C33** - The next-load suggestion skips warm-ups (EVO-04, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#warmUpsAreLeftOutOfTheSuggestion' -Dsurefire.failIfNoSpecifiedTests=true

**C34** - The prefill skips warm-ups (EVO-04, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#prefillLeavesWarmUpsOut' -Dsurefire.failIfNoSpecifiedTests=true

**C35** - The 5 newest records across lines come first (EVO-05, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#recentRecordsAreTheFiveNewest' -Dsurefire.failIfNoSpecifiedTests=true

**C36** - Recordes shows the 5 newest with name, load × reps and day (EVO-05, AC 1)
Proof: run daruma | ✓ EvolutionPage > Recordes shows the five newest records

**C37** - Recordes lists each line with "N recordes · último dd/mm" (EVO-05, AC 2)
Proof: run daruma | ✓ EvolutionPage > Recordes lists each line with its count and last day

**C38** - A line's row opens its table from fewest reps up (EVO-05, AC 3)
Proof: run daruma | ✓ EvolutionPage > a line row opens its record table

**C39** - 40×5, 40×8, 35×10, 30×9 give 8 → 40 and 10 → 35 (EVO-05, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#recordTableKeepsTheHeaviestPerRepsWithoutDominatedRows' -Dsurefire.failIfNoSpecifiedTests=true

**C40** - Bodyweight records carry the added load (EVO-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightRecordsCarryTheAddedLoad' -Dsurefire.failIfNoSpecifiedTests=true

**C41** - Bodyweight records read "+5 kg" (EVO-05, AC 5)
Proof: run daruma | ✓ EvolutionPage > bodyweight records show the added load

**C42** - The Ficha's records leave training out (EVO-05, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#sheetRecordsLeaveTrainingOut' -Dsurefire.skip=true

**C43** - The Ficha's Força lists the six lifts, unmeasured ones too, and the measured count (EVO-06, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#forcaListsUnmeasuredLiftsAndTheMeasuredCount' -Dsurefire.skip=true

**C44** - An unmeasured lift reads "Ainda não medido" (EVO-06, AC 2)
Proof: run daruma | ✓ SheetPage > Força lists unmeasured lifts as Ainda não medido

**C45** - "Média de 2 dos 6 levantamentos" with two measured (EVO-06, AC 3)
Proof: run daruma | ✓ SheetPage > Força says how many of the six lifts make the mean

**C46** - ver_treino narrates each fresh line's força estimada with margin and source (EVO-07, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#trainingNarratesStrengthWithMarginAndSource' -Dsurefire.failIfNoSpecifiedTests=true

**C47** - ver_treino narrates each line's record table (EVO-07, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#trainingNarratesRecordTables' -Dsurefire.failIfNoSpecifiedTests=true

**C48** - GET /api/training carries evolution and recentRecords from the engine (EVO-07, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#trainingCarriesEvolutionAndRecentRecords' -Dsurefire.skip=true

**C49** - One point has no change (edge)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#singlePointHasNoChange' -Dsurefire.failIfNoSpecifiedTests=true

**C50** - A session of only warm-ups adds no point and no record (edge)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#onlyWarmUpSessionAddsNoPoint' -Dsurefire.failIfNoSpecifiedTests=true

**C51** - Above 30 reps the band uses the same formula (±9,6% at 30) (edge)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bandAbove30RepsUsesTheSameFormula' -Dsurefire.failIfNoSpecifiedTests=true

**C52** - No sessions shows "Registre um treino para ver sua evolução." on both tabs (edge)
Proof: run daruma | ✓ EvolutionPage > no sessions shows the empty message on both tabs

**C53** - A session before the first weigh-in uses the first weight (EVO-08, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightBeforeTheFirstWeighInUsesTheFirstWeight' -Dsurefire.failIfNoSpecifiedTests=true

**C54** - A unilateral line is not tagged Força (EVO-08, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#evolutionMarksRulerLifts' -Dsurefire.skip=true

**C55** - Warm-ups are left out of equivalence proposals (EVO-08, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#warmUpsAreLeftOutOfProposals' -Dsurefire.failIfNoSpecifiedTests=true

**C56** - A warm-up row is not merged with an equal working row (EVO-08, AC 4)
Proof: run daruma | ✓ workoutForm > keeps a warm-up apart from an equal working set

**C57** - ver_treino marks warm-up sets "(aquecimento)" (EVO-08, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#setsMarkWarmUps' -Dsurefire.failIfNoSpecifiedTests=true

**C58** - Treino offers Evolução with no sessions, opening on the empty message (EVO-08, AC 6)
Proof: run daruma | ✓ TrainingPage > Evolução is offered with no sessions and opens on the empty message

---

## Handoff

**Settled mid-build:** user, 2026-12-18: "Só faz" - executed inline, no sub-agent offer; the progress panel and its Treino tests left in T6 because the API field was gone (their line heading is retested on the Evolução page in T8).
**Dispatched:** Verifier (independent sub-agent), 2026-12-18, over HEAD 2e117845
**Walked:** 2026-12-18 - Storybook at 390×844: Força tab, card states (left out, stale, only above 10, no weight), Todas warning, Recordes with table open, empty page

---

## Phase Execution Map

```
Phase 1 → Phase 2

Phase 1:  T1 → T2 → T3 → T4 → T5
Phase 2:  T6 → T7 → T8 → T9 → T10 → T11
```
