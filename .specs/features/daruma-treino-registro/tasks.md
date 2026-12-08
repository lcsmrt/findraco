# Daruma treino-registro Tasks

**Approved**: 2026-12-08 - user: "1. Aprovo"

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-treino-registro/spec.md` (approved 2026-12-08)
**Design**: `.specs/features/daruma-treino-registro/design.md`
**Status**: Draft
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --project=unit --project=tooling --reporter=verbose

Backend proofs are lone Maven commands selecting one test method in the exact `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and groups them into one build; surefire and failsafe fail when the filter selects nothing. daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`. Test class and method names and the `describe`/`it` texts are the ones the Checks name: a worker that renames one, or finds the reporter prints the line in another shape, updates its check in the same commit and keeps the test's identity.

Machine limits: 7.5 GB RAM. Never run two test runners at once (Maven and Vitest, or two Maven builds); a worker waits for one run to end before starting the next. Never push.

Product answers folded in (context D16, D17): e1RM records per machine and side (T6); a machine is edited on the register screen (T24, T28) and on Treino (T31).

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-habitos/tasks.md` and `daruma-ui-review/tasks.md` (Daruma's matrix), AD-033 (story per component). Lean testing (user preference): test only behaviour that would really break; no trivial or duplicated tests.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`, `training.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; every branch of `EquivalenceGraph`, `WorkingLoad`, `LoadRounding`, `PrefillPlanner`, `ProposalPlanner` | `backend/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma migrations | integration (`*MigrationIT`, throwaway schema as `LegacyNightsMigrationIT`) | Seed at V3 in production's shape (base weights, superseded version, removed session), migrate, assert rows | `backend/src/test/java/com/lcs/daruma/shared/config/*MigrationIT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Daruma endpoints, MCP tools, read models | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: status, problem `type`, body fields, rows in schema `daruma` | `backend/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Contract snapshot | integration (existing) | Regenerated in every task that changes a request or response | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web service hooks | unit (MSW) | Method, path, body and key of each new hook | `daruma-web/src/api/services/*.test.ts` | Run daruma |
| daruma-web business rules (`features/*/utils/`, `lib/`) | unit | Each branch; the Checks' criteria | `daruma-web/src/**/*.test.ts` | Run daruma |
| daruma-web design-system components | story (catalog, a11y in error mode) + unit for stated behaviour | Every component has a story; README row | `daruma-web/src/components/**/{Xxx.test.tsx,Xxx.stories.tsx}` | Run daruma; stories: `pnpm exec vitest run --project=storybook` |
| daruma-web presentational components | story per state it handles (a11y in error mode) | One story per state | `daruma-web/src/features/**/Xxx.stories.tsx` | `cd daruma-web && pnpm exec vitest run --project=storybook` |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules; ready signal by `findByText`) | The page's decisions the Checks assign | `daruma-web/src/**/*Page.test.tsx` | Run daruma |
| SQL migrations alone, copy, responses, requests | none | build gate; behaviour proven by the ITs above | - | Build |

## Gate Check Commands

> Gate policy (user): per task only the tests of the files it touched (quick); the whole suite once, at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma-web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | Phases 1-3: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phases 4-6: `cd daruma-web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1 | T1-T5 | Sonnet | Catalog, the two migrations (SQL given in design) and the machine write paths |
| B2 | 2 | T6-T10 | Opus | Core domain: engine keys, equivalence chain, prefill and proposal rules |
| B3 | 3 | T11-T15 | Sonnet | Endpoints and MCP over the planners of B2 |
| B4 | 4 | T16-T19 | Sonnet | daruma-web contract, Treino and Início entries |
| B5 | 5 | T20-T26 | Sonnet | Form rules, draft and the screen's components |
| B6 | 6 | T27-T31 | Sonnet | The register screen, the proposals and the machines on Treino |
| Verifier | - | after T31 | Opus | Author ≠ verifier |

Model rule (user): workers on Sonnet; Opus only for the Verifier or a batch that is core-domain or ambiguous (B2).

### Phase 1: Catalog and machines in the schema

```
T1 → T2 → T3 → T4 → T5
```

### Phase 2: Engine and planners

```
T6 → T7 → T8 → T9 → T10
```

### Phase 3: Endpoints and Claude

```
T11 → T12 → T13 → T14 → T15
```

### Phase 4: daruma-web contract, Treino and Início

```
T16 → T17 → T18 → T19
```

### Phase 5: Register screen rules and components

```
T20 → T21 → T22 → T23 → T24 → T25 → T26
```

### Phase 6: Register screen and proposals

```
T27 → T28 → T29 → T30 → T31
```

---

## Task Breakdown

### T1: Eight exercises in the catalog

**What**: Add the eight entries of design "Backend: schema and catalog" to `Exercise` (none a ruler lift) and `Equipment.convertible()` (MAQUINA, CABO). `ExerciseCatalogTest` gains the new-entries test and keeps `onlyTheFourFreeBarbellLiftsAreRulers`; `DarumaMcpToolsIT` gains the `ver_catalogo` test.
**Where**: `backend/src/main/java/com/lcs/daruma/training/model/Exercise.java`
**Depends on**: None
**Reuses**: `ExerciseCatalogTest`, `CatalogResponse.of`
**Requirement**: TRR-01 (AC1-AC3)

**Done when**:

- [x] C1, C2, C3 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): catalog gains the exercises Lucas does`

---

### T2: Machines and equivalences in the schema (V4, expand)

**What**: `db/daruma/V4__training_machines.sql` exactly as design "Data Models": `machines`, `machine_equivalences`, `workout_sets.machine_id` (nullable) and `unilateral`, the index, and the backfill from `gym_equipment` and from every version of every recorded set, names from the frozen list of the 29 V3 codes. `TrainingMachinesMigrationIT` (throwaway schema, as `LegacyNightsMigrationIT`): migrate to V3, seed production's shape (Bernal with no equipment, Bulk Fit with Supino 20 kg, one session per gym, one superseded version and one removed session with an exercise found nowhere else), migrate to V4, assert machines, names, bases and that every set has its machine.
**Where**: `backend/src/main/resources/db/daruma/V4__training_machines.sql`
**Depends on**: T1
**Reuses**: `LegacyNightsMigrationIT` pattern
**Requirement**: TRR-02 (AC2)

**Done when**:

- [x] C5 test green
- [x] Every existing IT still green (the columns are additive)
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): machines per gym and exercise, backfilled from past sets`

---

### T3: cadastrar_academia upserts machines by name

**What**: `MachineRepository` (`ofGym`, `ofPlayer`, `find`, `create`, `upsertByName`, `update`, `equivalences`, `upsertEquivalence` per design); `TrainingConfigService.saveGym` upserts each item by `(gym, exercise, lower(name))` with `maquina` defaulting to the exercise's name, refuses a repeated `(exercise, name)` in one call, deletes nothing, and keeps writing `gym_equipment` until T5 (transitional dual write); `createGym(ref, name)`; `TrainingConfigRepository.gyms` reads machines into `GymResponse(name, machines[MachineResponse])`; `cadastrar_academia` schema item `maquina?` and its description (upsert, never removes); `DarumaNarration.gym` names the machines. Existing `TrainingConfigIT#gymReplacesItsBaseWeights` is rewritten to the upsert rule, never loosened. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/TrainingConfigService.java`
**Depends on**: T2
**Reuses**: `TrainingConfigRepository.gymNamed`, `TrainingTools` schema strings
**Requirement**: TRR-02 (AC9)

**Done when**:

- [x] C13 test green
- [x] `DarumaOpenApiSnapshotIT` green with the regenerated snapshot
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): cadastrar_academia creates or updates machines and never removes one`

---

### T4: Recording resolves the machine and the unilateral mark

**What**: `WorkoutSetEntry` gains `machineId?`, `machine?`, `unilateral`; `WorkoutService.record` resolves the machine per design (id, name, only one, last used in that gym, lowest id, or a new one with base 0), snapshots its base, stores `unilateral`, stamps `schema_version = 2` through `FactStamp.of(..., schemaVersion)`; `TrainingExceptions.MachineNotFoundException` (422 `machine-not-found`, detail naming the gym's machines for the exercise) and the slug in `DarumaProblemType`; `WorkoutRepository` inserts and reads `machine_id`, machine name and `unilateral` (a `schema_version = 1` row reads bilateral); `SetInput` gains `machineId`, `machine`, `unilateral`; `WorkoutSetResponse` gains `machine`, `unilateral`; `baseWeights` from `gym_equipment` is gone. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/WorkoutService.java`
**Depends on**: T3
**Reuses**: `WorkoutRepository.effective`, `WorkoutRecordIT` helpers
**Requirement**: TRR-02 (AC3-AC5), TRR-03 (AC1, AC5)

**Done when**:

- [x] C7, C8, C9, C14, C19 tests green
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): every set lands on a machine and can be unilateral`

---

### T5: Contract the schema (V5) and export machines

**What**: `db/daruma/V5__training_machines_contract.sql` (`machine_id SET NOT NULL`, `DROP TABLE gym_equipment`); remove the `gym_equipment` dual write of T3; `AccountExportRepository.TABLES` drops `gym_equipment` and adds `machines` (joined through `gyms`) and `machine_equivalences` (joined through `machines`, `gyms`); `TrainingMachinesMigrationIT` gains the V5 test; `TrainingConfigIT` and `DarumaAccountIT` read machines instead of `gym_equipment`.
**Where**: `backend/src/main/resources/db/daruma/V5__training_machines_contract.sql`
**Depends on**: T4
**Reuses**: `AccountExportRepository.own` pattern
**Requirement**: TRR-02 (AC2)

**Done when**:

- [x] C6 test green
- [x] Gate check passes: build (`./mvnw -B verify`, the whole backend)

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): every set requires its machine; gym_equipment retired`

---

### T6: Progression per machine and side; Força without unilateral sets

**What**: `AttributeEngine.progression()` keyed by exercise, machine id and side, except bilateral ruler lifts, which keep the cross-gym line; `bestE1rm` used by `forca` skips unilateral sets; `records` uses the progression's key (exercise, machine, side; bilateral ruler lifts across gyms) per D17; `PersonalRecord`, `CharacterEngine`'s record key and `RecordResponse` carry the machine and the side; `ExerciseProgression` and `ProgressionResponse` gain `machine` and `unilateral`. `CharacterEngineGoldenTest` stays green on v4; if its outputs move, bump `Rules.CURRENT` to v5 with its golden entry.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `AttributeEngineTest` fixtures, `ExerciseProgression`
**Requirement**: TRR-02 (AC6), TRR-03 (AC2, AC3), context D17

**Done when**:

- [x] C10, C15, C16, C66 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): one progression line per machine and side`

---

### T7: Working load, rounding and the equivalence chain

**What**: `training.model.WorkingLoad` (bilateral sets; most sets, heavier on a tie; reps most done at that load, higher on a tie), `LoadRounding.down` (multiple of 2.5, never below 0) and `EquivalenceGraph` (BFS over one exercise's pairs; first depth reaching history; most recent source on a tie; no machine twice; ratio B/A forward, A/B backward), each with its unit test.
**Where**: `backend/src/main/java/com/lcs/daruma/training/model/EquivalenceGraph.java`
**Depends on**: T6
**Reuses**: `SetInput`
**Requirement**: TRR-05 (AC1, AC5), Edge Cases 1

**Done when**:

- [x] C53, C54, C62 tests green; `WorkingLoadTest` covers the 17.5/27.5/20/20 example (20 kg x10) and both ties
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): working load and conversion through the shortest equivalence chain`

---

### T8: Prefill planner

**What**: `training.model.PrefillPlanner.plan` per design: per catalog exercise the gym's machines, the default machine, and per machine a `Prefill` of kind OWN, CHAIN, CARRY, HINT or NONE, plus `newMachine`; hint text "Última vez: <added working load> kg em <machine> (<gym>)".
**Where**: `backend/src/main/java/com/lcs/daruma/training/model/PrefillPlanner.java`
**Depends on**: T7
**Reuses**: `WorkingLoad`, `LoadRounding`, `EquivalenceGraph`
**Requirement**: TRR-04 (AC4, AC4a, AC5, AC5a, AC6)

**Done when**:

- [x] C27, C28, C31, C32, C33 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): prefill each machine from its history, a chain or the last time`

---

### T9: Proposal planner

**What**: `training.model.ProposalPlanner.proposals(saved, before)` per design: convertible exercises whose machine has no earlier session and that have a session on another machine; A from the most recent such session, B from the saved one; none when either working load is empty.
**Where**: `backend/src/main/java/com/lcs/daruma/training/model/ProposalPlanner.java`
**Depends on**: T8
**Reuses**: `WorkingLoad`
**Requirement**: TRR-05 (AC1, AC1a)

**Done when**:

- [x] C47, C49 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): propose the de-para on a machine's first session`

---

### T10: Treino and ver_treino show machines, sides and equivalences

**What**: `TrainingResponse` gains `equivalences[EquivalenceResponse(exercise, machineA, gymA, loadA, repsA, machineB, gymB, loadB, repsB)]`; `TrainingReadService` fills it from `MachineRepository.equivalences`; `DarumaNarration` writes "por lado" and "em <machine>" for sets, and `training` lists each gym's machines with base weight and the equivalences. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/TrainingReadService.java`
**Depends on**: T9
**Reuses**: `TrainingReadIT`, `DarumaNarrationTest`, `DarumaMcpToolsIT`
**Requirement**: TRR-03 (AC4), TRR-06 (AC4)

**Done when**:

- [x] C18, C61 tests green
- [x] Gate check passes: build (`./mvnw -B verify`)

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): Treino and ver_treino list machines, sides and equivalences`

---

### T11: Register bundle endpoint

**What**: `RegisterService.register(ref, gym?)` and `GET /api/daruma/training/register?gym=` (`TrainingRoutes.REGISTER`) answering `RegisterResponse(gameDay, gym?, gyms, routines, exercises[ExercisePlanResponse])` per design; the chosen gym is the one asked, else the last effective session's, else the first by name, else none. `TrainingRegisterIT`. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/RegisterService.java`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `PrefillPlanner`, `WorkoutService.sessionsOf`, `TrainingConfigService`, `NightClock` for the game day
**Requirement**: TRR-04 (AC1), Edge Cases 4

**Done when**:

- [x] C23, C65 tests green
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): register bundle with machines and prefills per gym`

---

### T12: Record a workout from the app with proposals

**What**: `POST /api/daruma/training/workouts` (`RecordWorkoutRequest`, `RecordSetRequest` bounded per design) through `WorkoutService.recordFromApp` with `source = pwa`, answering `WorkoutSavedResponse(session, proposals)`; a replay of the key answers the stored session with its proposals. `WorkoutAppIT`. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/controller/TrainingController.java`
**Depends on**: T11
**Reuses**: `WorkoutService.record`, `ProposalPlanner`, `SleepController` shape
**Requirement**: TRR-04 (AC12, AC13, AC15), TRR-05 (AC1)

**Done when**:

- [x] C40, C44 tests green; out-of-bounds minutes, effort, load and reps answer 422 `validation-failed` and store nothing
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): record a workout from the app`

---

### T13: Gyms and machines from the app

**What**: `MachineService` and `POST /api/daruma/training/gyms` (`CreateGymRequest`), `POST /api/daruma/training/machines` (`CreateMachineRequest`), `PATCH /api/daruma/training/machines/{id}` (`UpdateMachineRequest`), answering `GymResponse` / `MachineResponse`; name 1-60, base 0-500; a repeated name ignoring case → 409 `machine-name-taken` (`MachineNameTakenException`, slug added); another player's machine → 404. `MachineIT`. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/MachineService.java`
**Depends on**: T12
**Reuses**: `MachineRepository`, `TrainingConfigService.createGym`
**Requirement**: TRR-02 (AC1, AC7, AC8), TRR-04 (AC9, AC16)

**Done when**:

- [x] C4, C11, C12 tests green; a new gym by an existing name answers that gym
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): create gyms and create or rename machines in the app`

---

### T14: Save an equivalence

**What**: `EquivalenceService.save` and `PUT /api/daruma/training/equivalences` (`SaveEquivalenceRequest`): both machines of the player and the same exercise, loads above 0, pair ordered `a < b` swapping A and B, upsert; `EquivalenceInvalidException` (422 `equivalence-invalid`, "As duas cargas precisam ser maiores que 0."). `EquivalenceIT`. OpenAPI snapshot regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/EquivalenceService.java`
**Depends on**: T13
**Reuses**: `MachineRepository.upsertEquivalence`
**Requirement**: TRR-05 (AC2, AC6, AC7)

**Done when**:

- [x] C50, C55, C56 tests green
- [x] Gate check passes: quick

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): store the de-para between two machines`

---

### T15: registrar_treino takes the machine and the side

**What**: `registrar_treino` set schema gains `maquina` (string ≤60) and `unilateral` (boolean); `carga_kg` described per dumbbell for dumbbells and added to the base for barbells and machines; the tool description says a set without `maquina` goes to the machine last used in that gym. `DarumaMcpToolsIT` tests.
**Where**: `backend/src/main/java/com/lcs/daruma/mcp/tool/TrainingTools.java`
**Depends on**: T14
**Reuses**: `DarumaToolArguments`, `WorkoutService.record`
**Requirement**: TRR-03 (AC6), TRR-06 (AC1-AC3)

**Done when**:

- [x] C21, C58, C59, C60 tests green
- [x] Gate check passes: build (`./mvnw -B verify`)

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): Claude records sets on a named machine and per side`

---

### T16: daruma-web contract for the register screen

**What**: `dtos.ts` per the regenerated `backend/daruma-openapi.json` (`RegisterResponse`, `ExercisePlanResponse`, `PrefillResponse`, `RecordWorkoutRequest`, `WorkoutSavedResponse`, `EquivalenceProposalResponse`, `MachineResponse`, `SaveEquivalenceRequest`, `GymResponse.machines`, `TrainingResponse.equivalences`, set `machine`/`unilateral`, progression `machine`/`unilateral`); `useTrainingService.ts` gains `useGetRegister`, `useRecordWorkout` (key taken from the input), `useCreateGym`, `useCreateMachine`, `useUpdateMachine`, `useSaveEquivalence`, each invalidating `DARUMA_KEY` on success; `training.handlers.ts` factories; `buildRegister` in `src/test/trainingFixture.ts`; existing fixtures follow the new shapes.
**Where**: `daruma-web/src/api/services/useTrainingService.ts`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `useRecordMutation.ts`, `useSleepService.ts`, `recordRequests`
**Requirement**: TRR-04 (AC12, AC16, AC9), TRR-05 (AC2)

**Done when**:

- [x] `useTrainingService.test.ts` asserts method, path and body of each new hook
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): training services for registering workouts`

---

### T17: A Daruma 409 speaks its detail

**What**: `recordErrorMessage` shows the detail of a Daruma problem on 409 as it does on 422 (a taken machine name); other statuses keep the generic line.
**Where**: `daruma-web/src/lib/recordError.ts`
**Depends on**: T16
**Reuses**: `recordError.test.ts`
**Requirement**: TRR-02 (AC8)

**Done when**:

- [x] `recordError.test.ts` covers 409 with and without a Daruma detail
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): a clash answer shows its own sentence`

---

### T18: Treino shows machines and sides and opens the register

**What**: `PATHS.registerWorkout = "/treino/registrar"`; Treino gets a primary `LinkButton` "Registrar treino" to it (also on the empty state); `SessionsPanel` set line "<exercise>: <sets> × <reps> com <load> kg[ por lado] · <machine>"; `ProgressionPanel` heading "<exercise> · <machine> (<gym>)[ · unilateral]"; copy in `copy/pt-BR.ts`.
**Where**: `daruma-web/src/features/training/TrainingView.tsx`
**Depends on**: T17
**Reuses**: `LinkButton`, `copy.chart.kg`
**Requirement**: TRR-03 (AC4), TRR-04 (AC1)

**Done when**:

- [x] C17 test green; `TrainingPage.test.tsx` asserts the "Registrar treino" link to `/treino/registrar`
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): Treino names the machine and the side`

---

### T19: Início offers Registrar treino on the planned routine

**What**: `TodayPanel`'s planned-routine `ActionRow` gets `secondaryAction` "Registrar treino" → `/treino/registrar?rotina=<code>&dia=<gameDay>` while a routine is planned.
**Where**: `daruma-web/src/features/home/components/TodayPanel.tsx`
**Depends on**: T18
**Reuses**: `ActionRow.secondaryAction`, `HomePage.test.tsx`
**Requirement**: TRR-04 (AC2)

**Done when**:

- [x] C24 test green
- [x] Gate check passes: build (`pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): register the planned workout from Início`

---

### T20: Workout form rules

**What**: `features/training/utils/workoutForm.ts` per design: zod schema (minutes 1-600, effort 0-10; checked rows load 0-500 and reps 1-100, each error on its own path), `exerciseRows` (one row per set; HINT/NONE empty with the routine target as reps placeholder), `listFor(routine, register)`, `swapExercise`, `addExercise`, `toRequest` (checked rows only, consecutive equal rows merged into `sets = n`).
**Where**: `daruma-web/src/features/training/utils/workoutForm.ts`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `nightForm.ts` shape, `buildRegister`
**Requirement**: TRR-04 (AC3, AC4b, AC7, AC13), Edge Cases 2

**Done when**:

- [x] C29, C34, C63 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): the rules of the workout form`

---

### T21: Workout draft on the device

**What**: `features/training/utils/workoutDraft.ts`: `loadDraft`, `saveDraft`, `clearDraft` on `localStorage["daruma.workoutDraft.v1"]`, each access in try/catch; the draft carries an idempotency key made once per draft; a malformed draft reads as none.
**Where**: `daruma-web/src/features/training/utils/workoutDraft.ts`
**Depends on**: T20
**Reuses**: -
**Requirement**: TRR-04 (AC15, AC17)

**Done when**:

- [x] `workoutDraft.test.ts` covers save/load round trip, the kept key, clear, malformed and a throwing storage
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): keep the workout draft until saved or discarded`

---

### T22: CheckToggle in the design system

**What**: `components/form/CheckToggle.tsx` (44 px square, raised when off and pressed when on, `Icon check`, `aria-pressed`, required `label`), story (off, on, disabled), README row, unit test of `aria-pressed` toggling.
**Where**: `daruma-web/src/components/form/CheckToggle.tsx`
**Depends on**: T21
**Reuses**: `pixel-raised`, `pixel-pressed`, `Icon`, `YesNoField` pressed look
**Requirement**: TRR-04 (AC4b)

**Done when**:

- [x] Story runs under axe; `designSystem.test.ts` green (story sibling, README row)
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): a check toggle for done sets`

---

### T23: SetRow

**What**: `features/training/components/SetRow.tsx`: `CheckToggle` "Feita", load (`FormField inputMode="decimal"`, suffix "kg por halter" for HALTER, "kg além da base" otherwise, plus "por lado" when unilateral), reps with placeholder, "Unilateral" toggle, remove button; stories: prefilled, empty with placeholder, unilateral, with errors.
**Where**: `daruma-web/src/features/training/components/SetRow.tsx`
**Depends on**: T22
**Reuses**: `FormField`, `CheckToggle`, `YesNoField`
**Requirement**: TRR-03 (AC4, AC6), TRR-04 (AC4b, AC11)

**Done when**:

- [x] Stories run under axe
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): a set row with check, load, reps and side`

---

### T24: ExerciseCard

**What**: `features/training/components/ExerciseCard.tsx`: exercise name, machine `SelectField` when the gym has more than one machine, hint line, its `SetRow`s, "Adicionar série", "Outra máquina", "Editar máquina", "Trocar exercício" (catalog `SelectField`), "Remover"; stories: one machine with history, two machines, hint, never recorded, swapping.
**Where**: `daruma-web/src/features/training/components/ExerciseCard.tsx`
**Depends on**: T23
**Reuses**: `Panel`, `SelectField`, `Button` outline, `SetRow`
**Requirement**: TRR-04 (AC4c, AC6, AC8, AC9, AC11)

**Done when**:

- [x] Stories run under axe
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): an exercise card with its machine and sets`

---

### T25: MachineForm

**What**: `features/training/components/MachineForm.tsx`: name (1-60) and base kg (0-500) with zod, for creating ("Outra máquina") and editing ("Editar máquina"), error line from the server; stories: create, edit, name taken.
**Where**: `daruma-web/src/features/training/components/MachineForm.tsx`
**Depends on**: T24
**Reuses**: `FormField`, `Button`
**Requirement**: TRR-02 (AC7, AC8), TRR-04 (AC9)

**Done when**:

- [x] Stories run under axe
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): name a machine and its base weight`

---

### T26: GymPicker

**What**: `features/training/components/GymPicker.tsx`: `SelectField` of the gyms and "Nova academia" opening an inline name field with "Criar"; stories: two gyms, no gym, creating.
**Where**: `daruma-web/src/features/training/components/GymPicker.tsx`
**Depends on**: T25
**Reuses**: `SelectField`, `FormField`, `Button`
**Requirement**: TRR-04 (AC16)

**Done when**:

- [x] Stories run under axe
- [x] Gate check passes: build (`pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): pick or create the gym`

---

### T27: RegisterWorkoutView

**What**: `features/training/RegisterWorkoutView.tsx`: RHF + zod from `workoutForm.ts`, day field, `GymPicker`, routine `SelectField`, exercises through `useFieldArray` of `ExerciseCard`, "Adicionar exercício", minutes, effort `RatingField` 0-10, primary "Salvar treino", outline "Descartar", error `Notice` with "Tentar de novo"; values reported up for the draft; stories: prefilled routine, empty routine, errors, failed save.
**Where**: `daruma-web/src/features/training/RegisterWorkoutView.tsx`
**Depends on**: None (its phase runs after the previous one)
**Reuses**: `NightFormView.tsx` shape, the phase 5 components
**Requirement**: TRR-04 (AC3, AC10, AC13, AC14)

**Done when**:

- [x] Stories run under axe; the view stays under 60 code lines before its `return` (a hook in `features/training/` takes the rest)
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): the register workout form`

---

### T28: RegisterWorkoutPage and its route

**What**: `features/training/RegisterWorkoutPage.tsx` + route `PATHS.registerWorkout` in `AppRouter` (lights the Ficha tab like Treino): reads `?rotina&dia`, the draft and `useGetRegister(gym)`; rebuilds the list on gym or routine change; creates gyms and machines through the hooks; saves with the draft's key, clears the draft, navigates to Treino with `{ proposals }` in router state; "Descartar" clears the draft and resets. Flow test `RegisterWorkoutPage.test.tsx` (ready signal by `findByText`).
**Where**: `daruma-web/src/features/training/RegisterWorkoutPage.tsx`
**Depends on**: T27
**Reuses**: `NightFormPage.tsx`, `recordErrorMessage`, `workoutDraft.ts`
**Requirement**: TRR-03 (AC6), TRR-04 (AC1-AC4c, AC8-AC17), Edge Cases 3, context D16

**Done when**:

- [x] C20, C22, C25, C26, C30, C35, C36, C37, C38, C39, C41, C42, C43, C45, C46, C64, C67 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): register a workout in the app`

---

### T29: EquivalenceProposals

**What**: `features/training/components/EquivalenceProposals.tsx`: one card per proposal with "<A> kg x<repsA> em <machine> (<gym>) ≈ <B> kg x<repsB> aqui", A and B as decimal fields, "Salvar" and "Agora não", "As duas cargas precisam ser maiores que 0." on 0 or empty; stories: one, two, refused.
**Where**: `daruma-web/src/features/training/components/EquivalenceProposals.tsx`
**Depends on**: T28
**Reuses**: `Panel`, `FormField`, `Button`
**Requirement**: TRR-05 (AC1, AC3, AC4, AC7)

**Done when**:

- [x] Stories run under axe
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): proposal cards for the de-para`

---

### T30: Treino shows the proposals and saves them

**What**: `TrainingPage` reads `{ proposals }` from router state (a guard like `recordedNoticeOf`, in `features/training/utils/`), shows `EquivalenceProposals` above the sessions, saves with `useSaveEquivalence`, drops a card on save or "Agora não".
**Where**: `daruma-web/src/features/training/TrainingPage.tsx`
**Depends on**: T29
**Reuses**: `lib/recordedNotice.ts` pattern
**Requirement**: TRR-05 (AC1-AC4, AC7)

**Done when**:

- [x] C48, C51, C52, C57 tests green
- [x] Gate check passes: quick

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma-web): confirm the de-para on Treino`

---

### T31: Treino lists the machines and edits them

**What**: `features/training/components/MachinesPanel.tsx` (D16): on Treino, each gym with its machines (exercise, name, base kg) and "Editar" opening `MachineForm` to rename and set the base weight through `useUpdateMachine`; a taken name shows the server's sentence; story (gyms with machines, editing, name taken); `TrainingPage.test.tsx` flow.
**Where**: `daruma-web/src/features/training/components/MachinesPanel.tsx`
**Depends on**: T30
**Reuses**: `MachineForm`, `Panel`, `recordErrorMessage`
**Requirement**: TRR-02 (AC7, AC8), context D16

**Done when**:

- [x] C68 test green; story runs under axe
- [x] Gate check passes: build (`pnpm lint && pnpm build && pnpm test`)

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma-web): see and edit the machines on Treino`

---

## Checks

**C1** - The catalog offers Desenvolvimento na máquina (Ombros, Máquina), Supino na máquina (Peito, Máquina), Rosca martelo (Bíceps, Halter), Rosca direta com halteres (Bíceps, Halter), Abdominal infra (Abdômen, Peso corporal), Abdominal na máquina (Abdômen, Máquina), Abdominal nas argolas (Abdômen, Peso corporal) and Panturrilha sentada (Panturrilhas, Máquina) (TRR-01, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseCatalogTest#holdsTheEightNewExercisesWithGroupAndEquipment' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - The ruler lifts are still exactly Agachamento livre, Supino reto com barra, Levantamento terra and Desenvolvimento com barra; none of the eight new ones is a ruler lift (TRR-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseCatalogTest#onlyTheFourFreeBarbellLiftsAreRulers' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - `ver_catalogo` lists Rosca martelo under Bíceps together with the existing exercises (TRR-01, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verCatalogoListsTheNewExercises' -Dsurefire.skip=true

**C4** - A gym holds two named machines of Cadeira flexora, each with its base weight; a base of 500 is accepted and 501 refused with 422 (TRR-02, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#gymHoldsSeveralNamedMachinesPerExerciseWithBase' -Dsurefire.skip=true

**C5** - Migrating a V3 database with base weights, a superseded version and a removed session creates one machine per gym and exercise named after the exercise, with the stored base (0 when none), and attaches every set of every version to it (TRR-02, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingMachinesMigrationIT#buildsOneMachinePerGymAndExerciseAndAttachesEverySet' -Dsurefire.skip=true

**C6** - After V5 no set is left without a machine and `gym_equipment` is gone (TRR-02, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingMachinesMigrationIT#contractLeavesNoSetWithoutMachine' -Dsurefire.skip=true

**C7** - A set of an exercise whose gym has exactly one machine for it is attached to that machine (TRR-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#setGoesToTheOnlyMachineOfItsExercise' -Dsurefire.skip=true

**C8** - Through Claude with no machine named, in a gym with two flexoras, the set goes to the flexora last used in that gym (TRR-02, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#claudeWithoutMachineUsesTheLastUsedInThatGym' -Dsurefire.skip=true

**C9** - The first set of an exercise in a gym with no machine for it creates a machine named after the exercise with base 0 and attaches the set to it (TRR-02, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#firstSetOfAnExerciseWithoutMachineCreatesOneWithBaseZero' -Dsurefire.skip=true

**C10** - Progression gives one line per machine for Cadeira flexora on two machines of one gym, and one cross-gym line for Supino reto com barra done in two gyms (TRR-02, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsPerMachineAndRulerLiftsStayAcrossGyms' -Dsurefire.failIfNoSpecifiedTests=true

**C11** - Renaming Flexora to Cadeira flexora keeps its sets, its progression line and its equivalences under the new name (TRR-02, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#renameKeepsSetsHistoryAndEquivalences' -Dsurefire.skip=true

**C12** - Creating or renaming to "mesa FLEXORA" when "Mesa flexora" exists for that gym and exercise answers 409 `machine-name-taken` (TRR-02, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#repeatedNameIgnoringCaseIsRefused' -Dsurefire.skip=true

**C13** - `cadastrar_academia` called twice for one gym with different items creates or updates machines by name and removes none; their sets remain (TRR-02, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#cadastrarAcademiaUpsertsMachinesByNameAndNeverRemoves' -Dsurefire.skip=true

**C14** - A set recorded unilateral is stored with `unilateral = true` and its load and reps as told (per side) (TRR-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#unilateralSetIsStoredPerSide' -Dsurefire.skip=true

**C15** - Panturrilha em pé 40 kg x8 unilateral and 60 kg 2x12 bilateral on one machine and day give two progression lines (TRR-03, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#unilateralSetsMakeTheirOwnLine' -Dsurefire.failIfNoSpecifiedTests=true

**C16** - A unilateral Agachamento livre heavier than every bilateral one leaves Força's e1RM unchanged (TRR-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#unilateralSetsAreLeftOutOfForca' -Dsurefire.failIfNoSpecifiedTests=true

**C17** - Treino writes "por lado" after a unilateral set's load (TRR-03, AC 4)
Proof: run daruma | ✓ TrainingPage > writes por lado after a unilateral load

**C18** - Claude's narration of a workout and of Treino writes "por lado" after a unilateral set's load (TRR-03, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#setsSayPorLadoWhenUnilateral' -Dsurefire.failIfNoSpecifiedTests=true

**C19** - A `schema_version = 1` set is read bilateral, and a new session is stamped `schema_version = 2` (TRR-03, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#schemaVersionOneSetsReadAsBilateral' -Dsurefire.skip=true

**C20** - The register screen labels a dumbbell load "kg por halter" and a barbell or machine load "kg além da base" (TRR-03, AC 6)
Proof: run daruma | ✓ RegisterWorkoutPage > labels a dumbbell load per dumbbell and a machine load as added to its base

**C21** - `registrar_treino` describes `carga_kg` as per dumbbell for dumbbells and as added to the base for barbells and machines (TRR-03, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTreinoDescribesTheLoadConvention' -Dsurefire.skip=true

**C22** - "Registrar treino" on Treino opens the register screen with today as the day and the gym of the last workout chosen (TRR-04, AC 1)
Proof: run daruma | ✓ RegisterWorkoutPage > opens from Treino with today and the gym of the last workout

**C23** - The register bundle chooses the gym of the last effective workout when no gym is asked (TRR-04, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#choosesTheGymOfTheLastWorkout' -Dsurefire.skip=true

**C24** - Início's planned-workout row offers "Registrar treino" linking to `/treino/registrar?rotina=B&dia=<game day>` (TRR-04, AC 2)
Proof: run daruma | ✓ HomePage > offers Registrar treino on the planned routine with its routine and day

**C25** - Opened with `?rotina=B&dia=2026-12-08`, the screen has routine B and that day chosen (TRR-04, AC 2)
Proof: run daruma | ✓ RegisterWorkoutPage > opens with the routine and day of the link

**C26** - Choosing routine B and a gym lists B's exercises in their order, each with its sets (TRR-04, AC 3)
Proof: run daruma | ✓ RegisterWorkoutPage > lists the routine exercises in order with their sets

**C27** - A machine with a past session prefills each set with that session's load, reps and unilateral mark (TRR-04, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#ownMachinePrefillsTheLastSessionSets' -Dsurefire.failIfNoSpecifiedTests=true

**C28** - The default machine of an exercise is the one last used in that gym for it (TRR-04, AC 4a)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#defaultMachineIsTheLastUsedInThatGym' -Dsurefire.failIfNoSpecifiedTests=true

**C29** - Only checked rows reach the request; an unchecked row is left out (TRR-04, AC 4b)
Proof: run daruma | ✓ workoutForm > sends only the checked sets merging equal neighbours

**C30** - "Trocar exercício" replaces the exercise for this workout with the new one prefilled from its own history; the routine is unchanged (TRR-04, AC 4c)
Proof: run daruma | ✓ RegisterWorkoutPage > swaps an exercise for this workout only with its own prefill

**C31** - A Cadeira extensora machine with no session, linked by 20 kg ≈ 15 kg to one with history, prefills 27.5 kg as 20 kg (20.625 rounded down to 2.5) with the reps of that session (TRR-04, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#chainConvertsAndRoundsDownToTwoAndAHalf' -Dsurefire.failIfNoSpecifiedTests=true

**C32** - A dumbbell, free-barbell or bodyweight exercise on a machine with no session prefills the loads and reps of its most recent session on any machine (TRR-04, AC 5a)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#dumbbellCarriesTheLastLoadFromAnyMachine' -Dsurefire.failIfNoSpecifiedTests=true

**C33** - A machine with no session and no chain leaves the load empty with "Última vez: 40 kg em Cadeira flexora (Bernal Espaço Fitness)" (TRR-04, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#noChainLeavesLoadEmptyWithTheLastTimeHint' -Dsurefire.failIfNoSpecifiedTests=true

**C34** - An exercise never recorded leaves load and reps empty, the reps showing the routine target as placeholder (TRR-04, AC 7)
Proof: run daruma | ✓ workoutForm > leaves a never recorded exercise empty with the target as placeholder

**C35** - With two machines for an exercise, switching the machine prefills again from the one chosen (TRR-04, AC 8)
Proof: run daruma | ✓ RegisterWorkoutPage > switching machine prefills again from the one chosen

**C36** - "Outra máquina" with a name and base weight creates the machine and uses it for that exercise (TRR-04, AC 9)
Proof: run daruma | ✓ RegisterWorkoutPage > Outra máquina creates the machine and uses it

**C37** - "Adicionar exercício" appends any catalog exercise after the listed ones (TRR-04, AC 10)
Proof: run daruma | ✓ RegisterWorkoutPage > Adicionar exercício appends any catalog exercise

**C38** - Removing an exercise and a set leaves them out of the request (TRR-04, AC 11)
Proof: run daruma | ✓ RegisterWorkoutPage > removing an exercise and a set leaves them out of the request

**C39** - "Salvar treino" posts day, gym, routine, minutes, effort and the checked sets, then shows Treino with the new session at the top (TRR-04, AC 12)
Proof: run daruma | ✓ RegisterWorkoutPage > saves the workout and shows Treino with it on top

**C40** - `POST /api/daruma/training/workouts` stores the day, gym, routine, minutes, effort and every set with its machine and mark, `source = pwa` (TRR-04, AC 12)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#appRecordStoresDayGymRoutineMinutesEffortAndSets' -Dsurefire.skip=true

**C41** - Minutes 0, effort 11, a checked set without load and reps 101 mark each of those fields and send nothing (TRR-04, AC 13)
Proof: run daruma | ✓ RegisterWorkoutPage > marks each out-of-bounds field and sends nothing

**C42** - A failed save keeps every value typed and shows the error with "Tentar de novo" (TRR-04, AC 14)
Proof: run daruma | ✓ RegisterWorkoutPage > keeps everything typed and offers Tentar de novo when saving fails

**C43** - Saving twice from one screen sends the same idempotency key (TRR-04, AC 15)
Proof: run daruma | ✓ RegisterWorkoutPage > a second save sends the same key

**C44** - The same idempotency key posted twice stores one workout (TRR-04, AC 15)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#sameKeyRecordsOneWorkout' -Dsurefire.skip=true

**C45** - Unsaved input is restored when the screen opens again, and is gone after "Descartar" or a save (TRR-04, AC 17)
Proof: run daruma | ✓ RegisterWorkoutPage > restores the draft until saved or discarded

**C46** - "Nova academia" creates the gym by the name typed and chooses it (TRR-04, AC 16)
Proof: run daruma | ✓ RegisterWorkoutPage > Nova academia creates the gym and chooses it

**C47** - After saving 15 kg 3x10 on Bulk Fit's extensora, with Bernal's last at 17.5x10, 27.5x8, 20x10, 20x10, the proposal is A = 20 kg x10 (Cadeira extensora, Bernal Espaço Fitness) and B = 15 kg x10 (TRR-05, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#proposesWorkingLoadsOfTheLastOtherMachineAndThisOne' -Dsurefire.failIfNoSpecifiedTests=true

**C48** - Treino shows the proposal as "20 kg x10 em Cadeira extensora (Bernal Espaço Fitness) ≈ 15 kg x10 aqui" (TRR-05, AC 1)
Proof: run daruma | ✓ TrainingPage > shows each proposal with both working loads

**C49** - No proposal is made for dumbbell, free-barbell or bodyweight exercises (TRR-05, AC 1a)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#noProposalForDumbbellBarbellOrBodyweight' -Dsurefire.failIfNoSpecifiedTests=true

**C50** - Saving a proposal stores the pair with load A, reps A, load B and reps B (TRR-05, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#savesBothLoadsAndReps' -Dsurefire.skip=true

**C51** - Editing A to 22.5 and B to 17.5 before "Salvar" sends the edited numbers (TRR-05, AC 3)
Proof: run daruma | ✓ TrainingPage > saves the edited numbers of a proposal

**C52** - "Agora não" sends nothing and removes that proposal from the list (TRR-05, AC 4)
Proof: run daruma | ✓ TrainingPage > Agora não stores nothing and drops the proposal

**C53** - A load on X converts to Y through the shortest chain, multiplying B/A forward and A/B backward (TRR-05, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#convertsThroughTheShortestChainBothDirections' -Dsurefire.failIfNoSpecifiedTests=true

**C54** - Two chains of equal length: the one whose source machine was used most recently wins (TRR-05, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#mostRecentSourceBreaksATie' -Dsurefire.failIfNoSpecifiedTests=true

**C55** - Saving an equivalence for a pair that has one replaces it: one row, the new numbers (TRR-05, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#savingAPairAgainReplacesIt' -Dsurefire.skip=true

**C56** - An equivalence with a load of 0 answers 422 `equivalence-invalid` "As duas cargas precisam ser maiores que 0." and stores nothing (TRR-05, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#zeroLoadIsRefused' -Dsurefire.skip=true

**C57** - A proposal with a load of 0 or empty is refused on the card with "As duas cargas precisam ser maiores que 0." (TRR-05, AC 7)
Proof: run daruma | ✓ TrainingPage > refuses a proposal with a load of 0

**C58** - `registrar_treino` with maquina "Mesa flexora" at Bernal attaches the set to that machine (TRR-06, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTreinoAttachesTheNamedMachine' -Dsurefire.skip=true

**C59** - An unknown machine name refuses the workout with 422 naming the gym's machines for that exercise, and stores nothing (TRR-06, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#unknownMachineNameRefusesNamingTheGymMachines' -Dsurefire.skip=true

**C60** - `registrar_treino` with `unilateral: true` stores the set unilateral (TRR-06, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTreinoStoresUnilateral' -Dsurefire.skip=true

**C61** - `ver_treino` lists each gym's machines with base weight and the stored equivalences (TRR-06, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verTreinoListsMachinesAndEquivalences' -Dsurefire.skip=true

**C62** - A chain that would pass through a machine twice is ignored (Edge Cases, 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#ignoresPathsThatRevisitAMachine' -Dsurefire.failIfNoSpecifiedTests=true

**C63** - A routine listing an exercise twice lists it twice, each prefilled from the same last session (Edge Cases, 2)
Proof: run daruma | ✓ workoutForm > lists an exercise the routine repeats twice with the same prefill

**C64** - A routine with no exercises shows the empty list with "Adicionar exercício" (Edge Cases, 3)
Proof: run daruma | ✓ RegisterWorkoutPage > an empty routine shows Adicionar exercício

**C65** - After a session is corrected through Claude, the prefill reads the corrected version (Edge Cases, 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#prefillReadsTheCorrectedVersion' -Dsurefire.skip=true


**C66** - A record of e1RM is per exercise, machine and side: two flexoras of one gym and a unilateral Panturrilha em pé each hold their own record, and Supino reto com barra bilateral keeps one record across gyms (context D17)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordsArePerMachineAndSide' -Dsurefire.failIfNoSpecifiedTests=true

**C67** - "Editar máquina" on the register screen renames the chosen machine and sets its base weight with `PATCH /api/daruma/training/machines/{id}` (TRR-02, AC 7; context D16)
Proof: run daruma | ✓ RegisterWorkoutPage > Editar máquina renames the machine and sets its base

**C68** - Treino lists each gym's machines with base weight, and "Editar" there renames a machine and sets its base weight (TRR-02, AC 7; context D16)
Proof: run daruma | ✓ TrainingPage > edits a machine name and base weight from Treino

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build:** B1 notes: (1) `SetInput` keeps a 5-arg convenience constructor (machineId 0, machine = exercise name, bilateral) so engine tests stay as they are; its canonical order is (exercise, baseKg, addedKg, sets, reps, machineId, machine, unilateral); T6 may drop it. (2) `WorkoutSetEntry(exercise, machineId?, machine?, addedKg, sets, reps, unilateral)`; MCP passes null/false until T15. (3) `MachineRepository`, `Machine`, `Equivalence` (training/model) and `MachineResponse(id, gym, exercise display name, name, baseKg)` exist; `MachineNameTakenException`/`MachineNotFoundException` and slugs added. (4) `daruma-web` dtos still type gyms with `equipment` (T16 must switch to `machines`). (5) Existing ITs that asserted schema-wide facts (DarumaMigrationsIT, DarumaIsolationIT, CharacterPerformanceIT, TrainingReadIT, DarumaAccountIT) were updated to V4/V5, not loosened.
B2 notes: (6) `SetInput`'s 5-arg constructor kept (engine fixtures); the engine's line key also carries the gym, so fixtures with machineId 0 stay per gym. Golden test unchanged, `Rules.CURRENT` stays v4. (7) `RecordResponse` label for an e1RM record is "<machine> (<gym>)" (+ " · unilateral"), the exercise name when the line has no machine (bilateral ruler lifts). (8) Pure model in `training/model`: `WorkingLoad.of` (totals), `LoadRounding.down`, `EquivalenceGraph.shortestTo` → `Chain(source, ratio, path)`, `Kg.format` ("40", "17,5"), `PrefillPlanner.plan(long gymId, allMachines, history, equivalences)` → `ExercisePlan(exercise, machines[MachinePlan(machine, Prefill)], defaultMachineId?, newMachine)`, `Prefill(kind, sets[PrefillSet(addedKg?, reps, unilateral)] one row per set, hint?)`, `ProposalPlanner.proposals(saved, before)` → `EquivalenceProposal(exercise, machineAId, machineA, gymA, loadAKg, repsA, machineBId, machineB, gymB, loadBKg, repsB)` (totals; skips `before` sessions with the saved key). (9) `TrainingResponse.equivalences[EquivalenceResponse(exercise, machineA, gymA, loadA, repsA, machineB, gymB, loadB, repsB)]` (no ids; add them if T30/T31 need them). Narration names the machine ("em <machine>") only when it differs from the exercise name, loads in added kg. B3 notes: (10) Web contract: `GET /api/daruma/training/register?gym=` -> `RegisterResponse(gameDay, gym|null, gyms[GymResponse(name, machines[MachineResponse(id, gym, exercise, name, baseKg)])], routines[RoutineResponse], exercises[ExercisePlanResponse(code, name, equipment, convertible, defaultMachineId|null, machines[MachinePlanResponse(id, name, baseKg, prefill)], newMachine)])`; `PrefillResponse(kind OWN|CHAIN|CARRY|HINT|NONE, sets[PrefillSetResponse(addedKg|null, reps, unilateral)], hint|null)`; `POST /api/daruma/training/workouts` (200, also on replay) body `RecordWorkoutRequest(day?, gym, routine?, minutes, effort, sets[RecordSetRequest(exercise code or name, machineId?, addedKg, sets, reps, unilateral)], idempotencyKey?)` -> `WorkoutSavedResponse(session[WorkoutRecordedResponse: sessionKey, day, gym, routine, minutes, effort, load, sets], proposals[EquivalenceProposalResponse(exercise, fromMachineId, fromMachine, fromGym, loadA, repsA, toMachineId, toMachine, loadB, repsB)])`; `POST /gyms {name}` -> 200 GymResponse; `POST /machines {gym, exercise, name, baseKg}` -> 201 MachineResponse; `PATCH /machines/{id} {name, baseKg}` -> 200 MachineResponse; `PUT /equivalences {machineA, loadA, repsA, machineB, loadB, repsB}` (totals; any order) -> 200 EquivalenceResponse, now with `machineAId`/`machineBId`. (11) New slug `equivalence-invalid`; `daruma-web` has no per-slug copy yet (T17 reads `detail`). (12) `MachineRepository.update` now takes the `Machine` (maps a duplicate name to 409).
**Deviations:** B2: (a) `PrefillPlanner.plan` takes `long gymId` instead of the repository's `Gym` (pure model must not import `training/repository`). (b) HINT keeps the rows of the last session with reps and side but no load (AC6 empties the load only; AC7 is the one that empties reps); when every set of that session is unilateral the hint uses them and adds "por lado". (c) T10's commit line failed check_commit (description must start lowercase); committed as `feat(daruma): ver_treino and Treino list machines, sides, equivalences`. (d) T10 changed the workout narration (sets listed after the exercise count), so `WorkoutRecordIT#sessionStoresSetsWithSnapshottedBase`'s expected prefix was updated to the new text.
B3: (i) T15's commit line failed check_commit (description must start lowercase); committed as `feat(daruma): claude records sets on a named machine and per side`. (j) `PrefillSetResponse` moved out of `PrefillResponse` (ArchitectureTest: no nested types in responses), in the T15 commit. (e) `PUT /equivalences` answers 404 `not-found` for a machine that is not the player's and 422 `equivalence-invalid` for the same machine twice or machines of two exercises (design only named the zero load). (f) `register(ref, gym, zoneHeader)` takes the zone header for the game day; an asked gym that does not exist falls through to the default choice. (g) Proposals are computed against the effective sessions of day <= the saved day, so a replay answers the same proposals. (h) `POST /gyms` answers 200 for new and existing gyms; `POST /machines` answers 201.
B4: (k) `useRecordWorkout` uses `useRecordMutation` but sends `input.idempotencyKey` when present (the draft keeps it), else the generated one. `REGISTER_KEY = [...DARUMA_KEY, "register"]`; `useGetRegister(gym?)` keys on the gym; mutations `useCreateGym/useCreateMachine/useUpdateMachine({id, body})/useSaveEquivalence` invalidate `DARUMA_KEY`. Handlers: `trainingHandlers.getRegister/recordWorkout/createGym/createMachine/updateMachine/saveEquivalence/refuse(method, path, status, slug, detail)`; fixture `buildRegister`. `PATHS.registerWorkout`; copy `training.register`, `home.today.registerWorkout`. (l) 409 detail shown only for Daruma problems (type `urn:daruma:problem:`). (m) Treino omits " · <machine>" when the machine name equals the exercise name (bilateral ruler lifts), as the narration does. (n) `TodayPanel` takes a `gameDay` prop (HomeView passes `home.gameDay`).
B5: (o) Form values are strings: `WorkoutFormValues{day,gym,routine,minutes,effort,exercises[{exercise(code),name,machineId|null,targetReps|null,rows[{done,load,reps,unilateral}]}]}`; `workoutFormSchema` is the resolver, `workoutValuesShape` the loose shape; helpers `entryFor(plan,target)`, `exerciseRows`, `listFor`, `swapExercise(entries,i,plan)`, `addExercise(entries,plan)`, `toRequest(values)` (no idempotencyKey; add the draft's), `parseKg`. `saveDraft(values)` returns the idempotency key; `loadDraft()` -> `{idempotencyKey, values}|null`. (p) `SelectField` got an optional `onValueChange`. `ExerciseCard` (control, index, plan, catalog, onMachineChange(id), onOtherMachine, onEditMachine, onSwap(code), onRemove) owns its rows' add/remove via useFieldArray; the view must replace `rows`/`machineId` on a machine switch. `MachineForm`/`GymPicker` are controlled by callbacks (`onSubmit({name, baseKg})`, `onCreate(name)`); MachineForm renders a `<form>`, so keep it outside the register `<form>`. Stories cannot import `src/test` fixtures (lint). New copy under `training.form`.
 B6: (q) `RatingField` got `min` and `asText` (effort is a text value 0-10); C41's effort 11 comes from a stored draft, since the scale cannot pick it. `useRegisterWorkoutForm` (features/training) holds the list operations; the page carries typed values through a gym change as a `Seed` (`utils/initialValues.ts`) and remounts the view while the new gym's bundle loads. `TrainingView` takes `proposals` and `machines` props. (r) T30's tests sit flat under `describe("TrainingPage")` so the proof names match.
**Dispatched:** B1 (T1–T5) worker, B2 (T6–T10) worker, B3 (T11–T15) worker, B4 (T16–T19) worker, B5 (T20–T26) worker, B6 (T27–T31) worker
**Walked:** not yet

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5 → Phase 6

Phase 1:  T1 → T2 → T3 → T4 → T5
Phase 2:  T6 → T7 → T8 → T9 → T10
Phase 3:  T11 → T12 → T13 → T14 → T15
Phase 4:  T16 → T17 → T18 → T19
Phase 5:  T20 → T21 → T22 → T23 → T24 → T25 → T26
Phase 6:  T27 → T28 → T29 → T30 → T31
```

Execution is strictly sequential. Batches B1-B6 as in the Execution Plan; the Verifier runs after T31 and `check_proofs.py`.
