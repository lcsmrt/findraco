# Daruma Força and Progression Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-forca-progressao/spec.md` (approved 2026-12-08)
**Design**: `.specs/features/daruma-forca-progressao/design.md`
**Status**: Approved
**Approved**: 2026-12-08 - user: "Pode seguir ate o fim"
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --project=unit --project=tooling --reporter=verbose

**Proofs:**

- Backend proofs are lone Maven commands that each select one test method. They use the exact
  `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and batches
  them into one build. Surefire and failsafe fail when the filter selects nothing.
- daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`.
- Test class and method names and the `describe`/`it` texts are the ones the Checks name. A worker that renames one,
  or finds the reporter prints the line in another shape, updates its check in the same commit.

**Constraints:**

- Machine limits: 7.5 GB RAM. Never run two test runners at once (Maven and Vitest, or two Maven builds). A worker
  waits for one run to end before it starts the next.
- Never push.

**Resolved in design (no product question left):**

- The `{load}` in the lines is the added load, the value the field holds.
- CARRY prefills (free weights) get suggestions.
- Bodyweight exercises get no suggestion.
- Several hold-back reasons are joined.
- The barra fixa source set reads "peso do corpo + N kg × r".
- The pull-up ruler is derived from Strength Level's added-weight table (design, Rules v5).

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-treino-registro/tasks.md` (Daruma's matrix), AD-033. Lean testing (user preference): test only behaviour that would really break; no trivial or duplicated tests.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`, `training.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; each branch of `NextLoad`; golden entry per rules version | `backend/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma endpoints, MCP tools, read models | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: body fields, narration text | `backend/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Contract snapshot | integration (existing) | Regenerated in every task that changes a response | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web business rules (`features/*/utils/`) | unit | The Checks' criteria | `daruma-web/src/**/*.test.ts` | Run daruma |
| daruma-web presentational components | story per state it handles (a11y in error mode) | Existing stories follow the new props | `daruma-web/src/features/**/Xxx.stories.tsx` | `cd daruma-web && pnpm exec vitest run --project=storybook` |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules; ready signal by `findByText`) | The page's decisions the Checks assign | `daruma-web/src/**/*Page.test.tsx` | Run daruma |
| Copy, DTO types, responses, package version | none | build gate; behaviour proven by the tests above | - | Build |

## Gate Check Commands

> Gate policy (user): per task, only the tests of the files it touched (quick). The whole suite runs once, at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma-web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | Phases 1-2: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 3: `cd daruma-web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1, 2 | T1-T4 | Opus | Core domain: Força, Rules v5 and golden, records, the next-load rule and the bundle |
| B2 | 3 | T5-T7 | Sonnet | daruma-web follows the contract, plus the release bump |
| Verifier | - | after T7 | Opus | Author ≠ verifier |

Model rule (user): workers run on Sonnet. Opus is used only for the Verifier or for a batch that is core-domain or
ambiguous (B1).

### Phase 1: Força and records

```
T1 → T2
```

### Phase 2: Next load

```
T3 → T4
```

### Phase 3: daruma-web and release

```
T5 → T6 → T7
```

---

## Task Breakdown

### T1: Força from six ruler lifts on sets of 1-10 reps (Rules v5)

**What**: Rules v5 per design "Rules v5" and "Backend: Força".

- **Catalog**: `REMADA_CURVADA_BARRA` and `BARRA_FIXA` become ruler lifts.
- **Rules**: `epleyMaxReps` goes from 12 to 10, the two new strength standards are added, and `version` becomes 5.
- **Engine**: `AttributeEngine.forca` adds bodyweight to barra fixa, keeps the source set and lists a lift that has
  only sets above 10 reps with `needsShortSet`.
- **Model**: `LiftResult` drops `e1rm` and gains `SourceSet`/`needsShortSet`.
- **Responses**: `LiftResponse` and `SheetResponse.lift` change shape.
- **Narration**: `DarumaNarration.sheet` lifts read ratio, tier and "estimado de 25 kg × 10".
- **Golden**: `CharacterEngineGoldenTest` gets entry 5 and is renamed `goldenValuesUnderRulesV5`, and the summary
  prints the ratio and the source set.
- **Other tests**: `rulesVersion` asserts move to 5 in `SheetIT`, `HomeIT`, `CharacterReadsIT`, `SleepRecordIT` and
  `TrainingReadIT`. `ExerciseCatalogTest#theSixRulerLifts`.
- **Contract**: `daruma-openapi.json` is regenerated.

**Where**: `backend/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: None
**Reuses**: `detrainedE1rm`, `Tiering.rank`, golden pattern of c2b46fe4
**Requirement**: FPR-01 (AC1-AC5, edge "profile missing")

**Done when**:

- [x] C1-C7 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): força from six ruler lifts, shown as ratio and the set it came from`

---

### T2: Records and progression are the heaviest set

**What**: Per design "Backend: records and progression".

- **Model**: `RecordKind.HEAVIEST_SET`. `PersonalRecord.reps`. `bestPerLine` is the heaviest total, with ties broken
  by more reps. `ProgressPoint(day, kg)`.
- **Achievements**: `CharacterEngine` compares records by load and then reps, and `recordText` reads "Recorde em X:
  60 kg × 12.".
- **Responses**: `RecordResponse.reps` and `ProgressPointResponse(day, kg)`.
- **Narration**: `DarumaNarration.sheet` records read "60 kg × 12".
- **Contract**: `daruma-openapi.json` is regenerated.
- **IT**: one IT asserts that no sheet, home or training JSON and no snapshot carries a field named `e1rm`.

**Where**: `backend/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: T1
**Reuses**: `Line`, `records`, `progression`, `RecordResponse.of` label
**Requirement**: FPR-02 (AC1-AC3)

**Done when**:

- [x] C8-C13 tests green
- [x] Gate check passes: build (phase end, full `./mvnw -B verify`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma): records and progression are the heaviest set lifted`

---

### T3: The next-load rule

**What**: Add `training/model/NextLoad.java` (pure) per design "Backend: next load": `holdBack(status, conditions,
rules)` and `suggest(lastSets, equipment, targetReps, holdBack, rules)` with the three lines of the spec. Add
`Rules.Progression(2.5, 1.0)` under v5, with no new bump. Unit tests go in `NextLoadTest`.

**Where**: `backend/src/main/java/com/lcs/daruma/training/model/NextLoad.java`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `Kg.format`, `Rules.Rendimento` bands, `PrefillPlanner.PrefillSet`
**Requirement**: FPR-03 (AC1-AC3, edges "several loads", "unilateral")

**Done when**:

- [x] C14-C18 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): the next load from the last session, held back by the day's state`

---

### T4: The register bundle carries one suggestion per routine

**What**: Per design "Backend: next load":

- `PrefillPlanner.plan` takes the routines, the hold-back and the rules. OWN and CARRY prefills get
  `suggestions[routine]`, while CHAIN, HINT, NONE and newMachine get none.
- `RegisterService` reads `CharacterService.view` for the hold-back.
- `PrefillResponse.suggestions` with `SuggestionResponse(routine, sets, line)`.
- `daruma-openapi.json` is regenerated.
- Tests: `PrefillPlannerTest` and `TrainingRegisterIT`.

**Where**: `backend/src/main/java/com/lcs/daruma/training/model/PrefillPlanner.java`
**Depends on**: T3
**Reuses**: `TrainingReadService` use of `CharacterService.view`, `Exercise.fromName`
**Requirement**: FPR-03 (AC1, AC4, AC6)

**Done when**:

- [x] C19-C21 tests green
- [x] Gate check passes: build (phase end, full `./mvnw -B verify`)

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): the register bundle proposes the next load per routine`

---

### T5: Ficha and Treino without kg estimates

**What**: Per design "daruma-web":

- `dtos.ts` follows the new contract: lift `setKg`/`setReps`/`bodyweight`/`needsShortSet`, record `HEAVIEST_SET` +
  `reps`, and progression `kg`. `sheetFixture.ts` and `trainingFixture.ts` follow.
- `ForcaCard` writes "×0,54 do peso, estimado de 25 kg × 10", the barra fixa form and the needs-short-set line.
- `RecordsPanel` writes "60 kg × 12".
- `ProgressionPanel` draws `kg`.
- `copy/pt-BR.ts` drops `e1RM`.
- Tests: `SheetPage.test.tsx` and `TrainingPage.test.tsx`.

**Where**: `daruma-web/src/features/sheet/components/AttributePanels.tsx`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `copy.chart.kg`, `formatNumber`, existing SheetPage/TrainingPage flow tests
**Requirement**: FPR-01 (AC3, AC5), FPR-02 (AC1, AC2)

**Done when**:

- [x] C22-C25 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): força as a ratio and records as the set lifted`

---

### T6: The register screen applies the routine's suggestion

**What**: Per design "daruma-web":

- `dtos.ts` gains `PrefillResponse.suggestions`, and `trainingFixture.ts` `buildRegister` gains suggestions.
- `workoutForm.ts`: the entry `routine` is optional in the loose shape. `rowsOf` takes the routine's suggestion,
  `listFor` passes the routine, and swap/add pass null. `suggestionLine`.
- `ExerciseCard` shows the line in the hint's place. Its story gains a "with suggestion" state.
- Tests: `workoutForm.test.ts` and `RegisterWorkoutPage.test.tsx`.

**Where**: `daruma-web/src/features/training/utils/workoutForm.ts`
**Depends on**: T5
**Reuses**: `rowsOf`, `entryFor`, `listFor`, the hint `Text` in `ExerciseCard`
**Requirement**: FPR-03 (AC1, AC4, AC5)

**Done when**:

- [x] C26-C28 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): the register screen proposes the next load with its reason`

---

### T7: Release daruma-web 0.2.0-beta.2

**What**: Bump `daruma-web/package.json` from `0.2.0-beta.1` to `0.2.0-beta.2` in its own commit. The PWA shows it
through `__APP_VERSION__`.

**Where**: `daruma-web/package.json`
**Depends on**: T6
**Reuses**: precedent `6e6c7882`
**Requirement**: FPR-01, FPR-02, FPR-03 (ships the frontend change)

**Done when**:

- [x] Version reads `0.2.0-beta.2`
- [x] Gate check passes: build (phase end: `pnpm lint && pnpm build && pnpm test` in daruma-web)

**Tests**: none
**Gate**: build

**Commit**: `chore(release): daruma-web 0.2.0-beta.2`

---

## Checks

**C1** - Força reads only bilateral sets of 1 to 10 reps of the six ruler lifts: a supino set of 12 reps and a leg press set give it nothing (FPR-01, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaReadsOnlySetsOfOneToTenRepsOfTheSixRulerLifts' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - Profile 62 kg, male, 28: supino 25 kg × 10 gives ratio 0,54 (25 × (1 + 10/30) / 62) and tier Iniciante against the male standard (FPR-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#ratioIsTheSetEstimateOverBodyweightAgainstTheSexStandard' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - At 62 kg, remada curvada 40 kg × 8 ranks Novato (ratio ≈ 0,82) and barra fixa with 0 kg added × 8 ranks Novato on bodyweight + added (ratio ≈ 1,27) (FPR-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#rowAndPullUpRankAgainstTheirStandardsWithBodyweightInThePullUp' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - The Ficha's supino lift carries ratio 0,54, tier and its source set 25 kg × 10, and no 1RM in kg (FPR-01, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#liftShowsRatioTierAndTheSetItCameFrom' -Dsurefire.skip=true

**C5** - A heavier ruler set within the same tier raises that lift's progress toward the next tier (FPR-01, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aBetterRulerSetMovesTheLiftTowardTheNextTier' -Dsurefire.failIfNoSpecifiedTests=true

**C6** - A ruler lift with sets only above 10 reps is listed with no ratio, no tier and `needsShortSet` (FPR-01, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#liftWithOnlySetsAboveTenRepsHasNoTierAndAsksForAShortSet' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - Rules are v5 and the golden scenarios' derived state is pinned under v5 (FPR-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV5' -Dsurefire.failIfNoSpecifiedTests=true

**C8** - An exercise's record is its heaviest total load with its reps; at equal load more reps wins; machines and sides keep their own records (FPR-02, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordIsTheHeaviestSetWithTiesBrokenByMoreReps' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - The Ficha's records read "Panturrilha em pé" 60 kg × 12 and "· unilateral" 40 kg × 8, and no 84 anywhere (FPR-02, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#recordsAreTheHeaviestSetsWithTheirReps' -Dsurefire.skip=true

**C10** - Progression holds the heaviest total load of each session per exercise, machine and side (FPR-02, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsTheHeaviestLoadPerSessionPerMachineAndSide' -Dsurefire.failIfNoSpecifiedTests=true

**C11** - No field named `e1rm` exists in the sheet, home or training responses (FPR-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#noResponseCarriesAnEstimatedOneRepMax' -Dsurefire.skip=true

**C12** - `ver_ficha` narrates supino as "×0,54 do peso" with "estimado de 25 kg × 10" and the record as "60 kg × 12", with no estimated kg (FPR-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verFichaNarratesRatiosAndRecordsWithoutEstimatedKg' -Dsurefire.skip=true

**C13** - A new record's achievement reads "Recorde em Supino reto com barra: 30 kg × 8." (FPR-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#recordAchievementNamesTheSetLoadAndReps' -Dsurefire.failIfNoSpecifiedTests=true

**C14** - Puxada 30 kg 3×10 with target 10 and no hold-back suggests 32,5 kg with "Bateu 3×10 com 30 kg: sobe para 32,5 kg"; a dumbbell steps +1 kg (FPR-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#allSetsAtTheTopLoadReachedTheTargetRaiseOneStep' -Dsurefire.failIfNoSpecifiedTests=true

**C15** - A set at the top load short of the target keeps 30 kg with "Mantém 30 kg e busca 10 repetições" (FPR-03, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#aShortSetAtTheTopLoadKeepsTheLoad' -Dsurefire.failIfNoSpecifiedTests=true

**C16** - Energia 30, Fadiga 70 or Privado de sono each turn the raise into "Mantém 30 kg hoje: <reason>"; Energia 40, Fadiga 69 and Energia sem dados hold nothing back (FPR-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#lowEnergiaHighFadigaOrPrivadoKeepTheLoadWithTheReason' -Dsurefire.failIfNoSpecifiedTests=true

**C29** - GET register for a machine whose last session reached the target, after recorded nights leave Energia under 40, answers the suggestion at the same 30 kg with the line "Mantém 30 kg hoje: Energia baixa" (FPR-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#lowEnergiaFromRecordedNightsKeepsTheSuggestedLoadWithTheReason' -Dsurefire.skip=true

**C17** - With sets at 25 kg × 12 and 30 kg × 8 and target 10, only the 30 kg sets are judged: keep 30 kg (FPR-03, edge "several loads")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#onlyTheSetsAtTheHeaviestLoadAreJudged' -Dsurefire.failIfNoSpecifiedTests=true

**C18** - A unilateral set of 10 reps per side meets a target of 10 (FPR-03, edge "unilateral")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#unilateralRepsAreJudgedPerSide' -Dsurefire.failIfNoSpecifiedTests=true

**C19** - A machine's own prefill carries a suggestion for each routine that lists the exercise, with that routine's target, and none for a routine that does not list it (FPR-03, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#suggestionsOnlyForRoutinesThatListTheExercise' -Dsurefire.failIfNoSpecifiedTests=true

**C20** - Chain, hint and never-recorded prefills carry no suggestion (FPR-03, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#chainHintAndNonePrefillsCarryNoSuggestion' -Dsurefire.failIfNoSpecifiedTests=true

**C21** - GET register after Puxada 30 kg 3×10 with routine A targeting 10 answers the machine's suggestion for A: rows at 32,5 and its line (FPR-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#ownPrefillCarriesTheRoutinesNextLoadSuggestion' -Dsurefire.skip=true

**C22** - The Ficha writes supino as "×0,54 do peso, estimado de 25 kg × 10" with its tier, and no e1RM (FPR-01, AC 3)
Proof: run daruma | ✓ SheetPage > shows each lift's ratio and the set it was estimated from

**C23** - A lift with only sets above 10 reps shows "Faça uma série de até 10 repetições para medir" and no tier (FPR-01, AC 5)
Proof: run daruma | ✓ SheetPage > asks for a set of up to 10 reps when a lift has none

**C24** - Records read "Panturrilha em pé: 60 kg × 12" (FPR-02, AC 1)
Proof: run daruma | ✓ SheetPage > writes each record as load × reps

**C25** - Treino draws each progression with its first and last heaviest load in kg (FPR-02, AC 2)
Proof: run daruma | ✓ TrainingPage > draws each progression with its first and last heaviest load in kg

**C26** - Rows of an entry listed from routine A take A's suggested load, unchecked; an added or swapped exercise keeps the plain prefill (FPR-03, AC 4)
Proof: run daruma | ✓ workoutForm > a routine entry takes its routine's suggestion and an added one does not

**C27** - Opening the register with routine A shows 32,5 in the load field and "Bateu 3×10 com 30 kg: sobe para 32,5 kg" (FPR-03, AC 1)
Proof: run daruma | ✓ RegisterWorkoutPage > prefills the suggested load with its reason line

**C28** - The suggested load is editable and nothing is sent until the sets are checked and saved (FPR-03, AC 5)
Proof: run daruma | ✓ RegisterWorkoutPage > a suggested load is only a prefill until the sets are confirmed

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** T1 - a bodyweight lift is told by `Equipment.PESO_CORPORAL` (barra fixa), and its `SourceSet.kg` is the set's total (the station has no base, so it is the added load). Two record/progression fixtures at 60 kg × 12 moved to × 10, because v5's rep cap drops them until T2 makes records the heaviest set. `DarumaAccountIT` (folga seed and export), `DarumaToolScopeIT`, `DarumaMcpServerIT` and the `ver_catalogo` ruler list in `DarumaMcpToolsIT` follow v5 too. T4 - `PrefillPlanner.plan` takes the routines as `Map<String, List<RoutineEntry>>` (code to entries, in the routines' order). T5 - ratios show two decimals through a new `formatRatio` (0,54). The progression chart label reads "Evolução da carga de X". T6 - `PrefillResponse.suggestions` is required in `dtos.ts` (the backend always sends it), so test/story literals gained `suggestions: []`.
**Dispatched:** B1 (T1-T4, opus) 2026-12-08; B2 (T5-T7, sonnet) 2026-12-08; Verifier (sonnet) 2026-12-08
**Walked:** none

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3

Phase 1:  T1 ------→ T2
Phase 2:  T3 ------→ T4
Phase 3:  T5 ------→ T6 ------→ T7
```

Execution is strictly sequential - there is no intra-phase parallelism.
