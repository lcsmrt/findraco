# Daruma: correct workout loads Tasks

**Approved**: 2026-12-12 - user: "Sim" (to "Posso aprovar a spec e seguir até o deploy?")

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-treino-cargas/spec.md` (approved 2026-12-12)
**Design**: inline below (Medium scope, no design.md)
**Status**: Approved
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd daruma/web && pnpm lint && pnpm build
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --project=storybook --reporter=verbose

**Constraints:**

- 7.5 GB RAM: never two test runners at once. Docker: `DOCKER_CONTEXT=desktop-linux`; Testcontainers needs
  `DOCKER_HOST=$(docker context inspect desktop-linux -f '{{.Endpoints.docker.Host}}')`.
- Never push, never touch `main`. Branch `feat/daruma-treino-cargas`.
- Never stage `.specs/features/movement-review/`, `.specs/features/neutral-categories/`, `.specs/features/daruma-agenda-edicao/`, `.specs/LESSONS.md`, `.specs/lessons.json`.
- Lean tests: only the tests the Checks name, plus existing tests the change breaks.
- No `@SuppressWarnings`, `eslint-disable`, `@ts-ignore`.

## Design (inline)

- **Base at read time.** `WorkoutRepository.SELECT` reads `m.base_kg` (the machine joined on `w.machine_id`, NOT NULL
  since V5) instead of `w.base_kg`. `workout_sets.base_kg` stays written (no contract change) but nothing reads it.
  Everything downstream (sessions, progression, records, Força, prefill, next load) reads the session rows, so it
  follows.
- **Per-side default.** `Exercise.perSide()` = `equipment == HALTER`. `RecordSetRequest.unilateral` and the MCP
  `unilateral` become nullable; `WorkoutService` stores `exercise.perSide()` when null. `ExercisePlanResponse` and
  `CatalogExerciseResponse` gain `perSide`; OpenAPI snapshot regenerated in that task.
- **Migration V12.** `UPDATE workout_sets SET unilateral = true WHERE exercise IN (<every HALTER code>) AND NOT unilateral`.
  The repository's schema-1 override (`BILATERAL_ONLY_SCHEMA`) would hide it: V12 also sets `unilateral = false` on
  non-halter sets of schema-1 sessions (already false) and the override is removed, so the column is the only truth.
- **Web.** `ExercisePlanResponse.perSide` in `dtos.ts`; `emptyRow(perSide)` in `workoutForm.ts`; the add-set row in
  `ExerciseCard` falls back to the plan's `perSide` when there is no previous row. A prefilled row keeps its own value.

---

## Test Coverage Matrix

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| `training.model` catalog | unit (`*Test`) | The Checks | `daruma/api/src/test/java/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Training services, repository, tools, responses | integration (`*IT`) | One IT per Check | `daruma/api/src/test/java/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migration | integration | V12 applies as the Check says | `DarumaMigrationsIT` | same |
| daruma-web utils and components | unit / component test | The Checks | `daruma/web/src/**/*.test.ts(x)` | Run daruma |
| Release | none | Build | - | Build |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | A task that is not the last of its phase | Backend: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; web: `cd daruma/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Build | Last task of each phase | Phase 1: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 2: `cd daruma/web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

### Phase 1: Backend

**Tier**: core

```
T1 → T2 → T3 → T4
```

### Phase 2: Web

**Tier**: mechanical

```
T5 → T6
```

---

## Task Breakdown

### T1: Totals read the machine's current base

**What**: `WorkoutRepository` reads the base from the joined machine, not from the set.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/training/repository/WorkoutRepository.java`
**Depends on**: None
**Reuses**: the existing `machines m` join
**Requirement**: BASE-01, BASE-02, BASE-03, BASE-04, BASE-05

**Done when**:

- [x] `WorkoutRecordIT` tests for C1-C5 pass; existing training ITs stay green
- [x] Gate passes

**Tests**: integration
**Gate**: quick
**Commit**: `fix(daruma): a set's total reads its machine's current base`

---

### T2: Exercises carry a per-side default and recording applies it

**What**: `Exercise.perSide()`; a set recorded without `unilateral` (API or MCP) stores the exercise's default.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/training/model/Exercise.java` (and the nullable `unilateral` in `RecordSetRequest`, `TrainingTools`, `WorkoutService`)
**Depends on**: T1
**Requirement**: SIDE-01, SIDE-04, SIDE-05

**Done when**:

- [x] `ExerciseTest` and `DarumaMcpToolsIT` tests for C6, C9, C10 pass
- [x] Gate passes

**Tests**: integration
**Gate**: quick
**Commit**: `feat(daruma): a set without a side takes its exercise's default`

---

### T3: The register plan and the catalog expose the default

**What**: `perSide` on `ExercisePlanResponse` and `CatalogExerciseResponse`; OpenAPI snapshot regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/training/response/ExercisePlanResponse.java` (and `CatalogExerciseResponse.java`, `daruma/api/openapi.json`)
**Depends on**: T2
**Requirement**: SIDE-06

**Done when**:

- [x] `DarumaMcpToolsIT` test for C11 passes; snapshot IT green
- [x] Gate passes

**Tests**: integration
**Gate**: quick
**Commit**: `feat(daruma): the catalog and the register plan say which exercises are per side`

---

### T4: V12 marks past dumbbell sets per side

**What**: migration V12 and the removal of the schema-1 override in `WorkoutRepository`.
**Where**: `daruma/api/src/main/resources/db/daruma/V12__dumbbell_sets_per_side.sql`
**Depends on**: T3
**Requirement**: PAST-01, PAST-02, PAST-03

**Done when**:

- [x] `DarumaMigrationsIT` tests for C12-C13 and `TrainingReadIT` for C14 pass; `DarumaIsolationIT` lists "12"
- [x] Build gate passes (phase end)

**Tests**: integration
**Gate**: build
**Commit**: `feat(daruma): past dumbbell sets read per side`

---

### T5: A new set row starts with the exercise's default

**What**: `perSide` in `dtos.ts`; `emptyRow(perSide)` in `workoutForm.ts`; `ExerciseCard` add-set falls back to it.
**Where**: `daruma/web/src/features/training/utils/workoutForm.ts` (and `dtos.ts`, `ExerciseCard.tsx`, MSW fixtures)
**Depends on**: None (phase 1 done)
**Requirement**: SIDE-02, SIDE-03

**Done when**:

- [x] `workoutForm.test.ts` and `ExerciseCard.test.tsx` tests for C7, C8 pass
- [x] Gate passes

**Tests**: unit
**Gate**: quick
**Commit**: `feat(daruma-web): a new set starts per side on a dumbbell exercise`

---

### T6: Release 0.2.0-beta.11

**What**: bump `daruma/web/package.json` to `0.2.0-beta.11`.
**Where**: `daruma/web/package.json`
**Depends on**: T5
**Requirement**: SIDE-02

**Done when**:

- [x] Build gate passes (phase end)

**Tests**: none
**Gate**: build
**Commit**: `chore(release): 0.2.0-beta.11`

---

## Checks

**C1** - A set's total is its machine's current base plus its added load: supino base 18 + 5 reads 23 kg (BASE-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aSetTotalIsTheMachinesCurrentBasePlusItsLoad' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C2** - Changing a machine's base from 20 to 18 changes the past set's total in the sessions, progression, records and Força (BASE-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChangeRewritesEveryPastTotalOnThatMachine' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C3** - A base change keeps the set's added load, reps and sets (BASE-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChangeKeepsLoadRepsAndSets' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C4** - A base change on one machine leaves another machine's sets unchanged (BASE-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChangeLeavesOtherMachinesAlone' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C5** - A newly recorded set totals with the base at that moment (BASE-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aNewSetTotalsWithTheCurrentBase' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C6** - Every HALTER exercise is per side and no other is (SIDE-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseTest#exactlyTheDumbbellExercisesArePerSide' -Dsurefire.failIfNoSpecifiedTests=true

**C7** - A new row of a dumbbell exercise starts per side, of a cable exercise not (SIDE-02, AC 2)
Proof: run daruma | ✓ workoutForm > a new row starts with the exercise's per-side default

**C8** - Toggling "por lado" on a row sends the player's choice (SIDE-03, AC 3)
Proof: run daruma | ✓ ExerciseCard > the per-side toggle sends the player's choice

**C9** - `registrar_treino` without `unilateral` stores Rosca alternada per side and Puxada frontal not (SIDE-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aSetWithoutASideTakesTheExerciseDefault' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C10** - `registrar_treino` with `unilateral: false` on Elevação lateral stores it not per side (SIDE-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aSentSideOverridesTheDefault' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C11** - `ver_catalogo` shows Elevação lateral per side and Puxada frontal not (SIDE-06, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#theCatalogSaysWhichExercisesArePerSide' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C12** - After V12 a dumbbell set stored together reads per side (PAST-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMigrationsIT#aDumbbellSetStoredTogetherReadsPerSideAfterV12' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C13** - After V12 a machine set stored together stays together (PAST-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMigrationsIT#aMachineSetStoredTogetherStaysTogetherAfterV12' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C14** - After V12, Elevação lateral 4 kg together (01/12) and 5 kg per side (12/12) form one per-side progression 4 → 5 (PAST-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#elevacaoLateralBecomesOnePerSideLineAfterV12' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C15** - The register plan says Elevação lateral is per side and Puxada frontal is not (SIDE-06 is the catalog; SIDE-02, AC 2 is the field the form reads)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#theRegisterPlanSaysWhichExercisesArePerSide' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C16** - An added set copies the side the previous set has at that moment, including after a toggle (SIDE-07, AC 7)
Proof: run daruma | ✓ ExerciseCard > an added set copies the side of the set before it

---

## Handoff

**Settled mid-build:** Lucas, on "Adicionar série" copying the previous row's side: "Pode manter a cópia." (SIDE-07, C16)
**Dispatched:** batch worker B1 (T1-T6, Sonnet) at 2abbf193, returned; Verifier (Opus) at 187d1f4c+proofs
**Walked:** none
