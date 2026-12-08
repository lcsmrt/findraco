# Daruma treino-registro Design

**Spec**: `.specs/features/daruma-treino-registro/spec.md`
**Context**: `.specs/features/daruma-treino-registro/context.md` (D1–D15, council review)
**Status**: Draft

---

## Architecture Overview

A gym gets **machines**: a named place to do one exercise, with its base weight. Every set points to a machine and
carries a unilateral mark. Two machines of the same exercise can be linked by an **equivalence** that stores both
working loads (A and B). The register screen asks the server for a **register bundle**: for the chosen gym, every
catalog exercise with its machines there, the default machine and a ready prefill per machine (own history, a
converted chain, a carried-over load, a hint, or nothing). The screen only picks from it; every rule that decides a
number lives in the backend's pure model (`training.model`) and is unit-tested. Saving answers the stored session
plus the equivalence proposals; Treino shows them, and each one confirmed is a `PUT`.

```mermaid
sequenceDiagram
    participant W as daruma-web (Registrar treino)
    participant R as RegisterService
    participant P as PrefillPlanner (pure)
    participant S as WorkoutService
    participant E as EquivalenceService
    participant DB as schema daruma
    W->>R: GET /api/daruma/training/register?gym=
    R->>DB: gyms, machines, effective sessions, equivalences
    R->>P: plan(gym, catalog, history, graph)
    P-->>R: per exercise: machines + prefill + default machine
    R-->>W: RegisterResponse
    W->>S: POST /api/daruma/training/workouts (sets with machineId, unilateral, idempotencyKey)
    S->>DB: workout_sessions (schema_version 2) + workout_sets (machine_id, unilateral)
    S->>P: proposals(new session, history before it)
    S-->>W: WorkoutSavedResponse (session + proposals)
    W->>W: navigate to Treino with the proposals in router state
    W->>E: PUT /api/daruma/training/equivalences (A, repsA, B, repsB)
    E->>DB: upsert machine_equivalences (pair ordered a < b)
```

Claude keeps its path: `registrar_treino` resolves the machine by name, or by the last one used in that gym, or
creates it; `cadastrar_academia` upserts machines by name and never deletes.

### Approaches considered

| Approach | What | Verdict |
| -------- | ---- | ------- |
| **A. Server bundle (chosen)** | One `GET /register?gym=` returns every exercise's machines and prefills, computed by a pure planner | Every rule (chain, rounding, working load, carry-over, hint) runs in a unit-tested layer; the screen is a picker; one request per gym change. |
| B. Client computes | Ship raw history and equivalences; the web computes prefills | Duplicates the domain in TS, and the MCP path would need the same rules again in Java. |
| C. Per-exercise endpoint | `GET /prefill?machine=` on each exercise and machine switch | Many round trips in a gym with weak signal; same rules as A, worse on a phone. |

Approach A was chosen without a round trip to Lucas (planning run); it delivers the same scope as B and C and is
confirmed with the tasks approval.

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --------- | -------- | ---------- |
| Effective-session read | `training/repository/WorkoutRepository.effective` | Source of every history question (last session on a machine, last gym, last machine used); a correction is already the effective version (edge "corrected through Claude"). |
| Fact stamp | `night/model/FactStamp` | Gains an `of(..., schemaVersion)` overload; workouts are stamped `schema_version = 2`. |
| Idempotent record | `WorkoutService.record` + `uk_workout_sessions_player_id_idempotency_key` | The app path reuses it; a replay answers the stored session (TRR-04 AC15). |
| Catalog enum | `training/model/Exercise` | Gains eight entries; `Equipment` decides who gets an equivalence (MAQUINA, CABO). |
| Engine | `character/model/AttributeEngine` | `progression()` keys by machine and side; `forca` and `bestE1rm` for ruler lifts skip unilateral sets. |
| Migration IT pattern | `shared/config/LegacyNightsMigrationIT` | Migrate to V3 in a throwaway schema, seed production-shaped rows, migrate to latest, assert. |
| MCP tool shape | `mcp/tool/TrainingTools`, `DarumaToolArguments`, `DarumaNarration` | New optional arguments `maquina`, `unilateral`; narration lists machines and equivalences. |
| Record mutation | `daruma-web/src/api/services/useRecordMutation.ts` | Pattern for the save hook; the workout hook takes the key from the draft instead of the signature map. |
| Form pattern | `features/sleep/NightFormPage.tsx`, `nightForm.ts`, `NightFormView.tsx` | Container + pure form module + view; zod schema, `FormField`/`SelectField`, `useFieldArray`. |
| Router-state notice | `lib/recordedNotice.ts` | Same mechanism carries the proposals to Treino. |
| Design system | `daruma-web/src/components/README.md` | `Panel`, `Button`, `LinkButton`, `FormField` (`inputMode="decimal"`), `SelectField`, `Notice`, `EmptyState`, `ActionRow.secondaryAction`, `Icon check`/`x`. |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| Schema `daruma` | V4 (expand: `machines`, `machine_equivalences`, `workout_sets.machine_id` nullable, `unilateral`, backfill) and V5 (contract: `machine_id NOT NULL`, drop `gym_equipment`). |
| REST | `GET /api/daruma/training/register`, `POST /api/daruma/training/workouts`, `POST /api/daruma/training/gyms`, `POST /api/daruma/training/machines`, `PATCH /api/daruma/training/machines/{id}`, `PUT /api/daruma/training/equivalences`; `GET /api/daruma/training` gains machines, equivalences, set machine and side. `backend/daruma-openapi.json` regenerated in each task that changes the contract. |
| MCP | `cadastrar_academia` (`maquina` per item, upsert), `registrar_treino` (`maquina`, `unilateral` per set, load convention in the description), `ver_treino` (machines, equivalences). |
| Export | `AccountExportRepository.TABLES`: `gym_equipment` out, `machines` and `machine_equivalences` in. |
| daruma-web | Route `PATHS.registerWorkout = "/treino/registrar"` (`?rotina=&dia=`); Treino's primary `LinkButton`; Início's planned-workout `ActionRow.secondaryAction`. |

---

## Components

### Backend: schema and catalog

- **Exercise** (`training/model/Exercise.java`): eight entries, none a ruler lift —
  `DESENVOLVIMENTO_MAQUINA` ("Desenvolvimento na máquina", OMBROS, MAQUINA), `SUPINO_MAQUINA` ("Supino na
  máquina", PEITO, MAQUINA), `ROSCA_MARTELO` ("Rosca martelo", BICEPS, HALTER), `ROSCA_DIRETA_HALTERES` ("Rosca
  direta com halteres", BICEPS, HALTER), `ABDOMINAL_INFRA` ("Abdominal infra", ABDOMEN, PESO_CORPORAL),
  `ABDOMINAL_MAQUINA` ("Abdominal na máquina", ABDOMEN, MAQUINA), `ABDOMINAL_ARGOLAS` ("Abdominal nas argolas",
  ABDOMEN, PESO_CORPORAL), `PANTURRILHA_SENTADA` ("Panturrilha sentada", PANTURRILHAS, MAQUINA). `Equipment` gains
  `boolean convertible()` (true for MAQUINA and CABO).
- **V4__training_machines.sql**, **V5__training_machines_contract.sql** (`db/daruma/`): see Data Models.

### Backend: training (repositories and services)

- **MachineRepository** (`training/repository/MachineRepository.java`, new)
  - `List<Machine> ofGym(long gymId)`, `List<Machine> ofPlayer(long playerId)`, `Optional<Machine> find(long playerId, long machineId)`
  - `Machine create(long gymId, Exercise exercise, String name, double baseKg, Instant now)` — unique violation mapped to `MachineNameTakenException`
  - `Machine upsertByName(long gymId, Exercise exercise, String name, double baseKg, Instant now)` — `INSERT … ON CONFLICT (gym_id, exercise, lower(name)) DO UPDATE SET base_kg, name`
  - `void update(long machineId, String name, double baseKg)`
  - `List<Equivalence> equivalences(long playerId)`, `void upsertEquivalence(Equivalence e, Instant now)` — `ON CONFLICT (machine_a_id, machine_b_id) DO UPDATE`
- **TrainingConfigService.saveGym** (modify): each item `(exercicio, maquina?, peso_base_kg)` is upserted by
  `(gym, exercise, lower(name))`, name defaulting to the exercise's display name; a repeated `(exercise, name)` in one
  call is refused (`InvalidValueException`); nothing is deleted. Until V5 it also writes `gym_equipment` (transitional
  dual write, removed with the table). `createGym(ref, name)` for the app (AC16; an existing name answers that gym).
- **MachineService** (`training/service/MachineService.java`, new): `create(ref, gym, exercise, name, baseKg)`,
  `update(ref, machineId, name, baseKg)`; name 1–60 chars, base 0–500; duplicate → 409 `machine-name-taken`;
  a machine of another player → 404.
- **WorkoutService.record** (modify): resolves each set's machine — by `machineId` (must be of the gym and exercise,
  else 422 `machine-not-found`), by `machine` name ignoring case (no match → 422 `machine-not-found`, detail naming
  the gym's machines for that exercise, TRR-06 AC2), else the only machine, else the last used in that gym for that
  exercise (lowest id when none was used), else a new machine named after the exercise with base 0. Snapshots the
  machine's base into `base_kg`; stores `unilateral`; stamps `schema_version = 2`. `recordFromApp` returns
  `WorkoutSavedResponse(session, proposals)`.
- **EquivalenceService** (`training/service/EquivalenceService.java`, new): `save(ref, request)` — both machines of
  the player and of the same exercise, both loads `> 0` (else 422 `equivalence-invalid`, "As duas cargas precisam ser
  maiores que 0."), ordered `a < b` swapping A/B, upsert (replace, AC6).
- **RegisterService** (`training/service/RegisterService.java`, new): `register(ref, gymName?)` — chosen gym = the
  one asked, else the gym of the last effective session, else the first gym by name, else none; loads machines,
  effective sessions and equivalences; delegates to `PrefillPlanner`.

### Backend: pure model (`training/model`, unit-tested, no Spring)

- **WorkingLoad** `static Optional<WorkingLoad> of(List<SetInput> sets)` — over one exercise on one machine in one
  session, bilateral sets only (none → empty): the total kg done in the most sets (sum of `sets` per total), the
  heavier on a tie; reps = the reps done most at that load, the higher on a tie. Example: 17,5×10, 27,5×8, 20×10,
  20×10 → 20 kg ×10.
- **EquivalenceGraph** `Optional<Chain> shortestTo(long target, Set<Long> withHistory, Map<Long, LocalDate> lastUsed)` —
  BFS over the stored pairs of one exercise; the first depth that reaches machines with history wins; among them the
  most recently used; a path never visits a machine twice; `Chain.ratio()` multiplies `B/A` forward and `A/B` backward.
- **LoadRounding** `static double down(double kg)` — down to a multiple of 2.5, never below 0.
- **PrefillPlanner** `List<ExercisePlan> plan(Gym gym, List<Machine> machines, List<WorkoutInput> history, List<Equivalence> eqs)` —
  for every catalog exercise: the gym's machines for it, the default machine (last used in that gym, else the only
  one, else none) and per machine one `Prefill` of kind:
  - `OWN`: the sets (added kg, reps, unilateral) of the last session on that machine (TRR-04 AC4);
  - `CHAIN`: convertible exercise, no own session, a chain reaches it — each set of the source machine's last
    session as total × ratio − this machine's base, rounded down; reps and mark kept (AC5);
  - `CARRY`: non-convertible exercise, no own session — the sets of the exercise's most recent session on any
    machine, as they are (AC5a);
  - `HINT`: no own session, no chain — no load, hint "Última vez: <added working load> kg em <machine> (<gym>)" from
    the most recent session on any machine (AC6);
  - `NONE`: never recorded (AC7).
  Plus `newMachine`: the prefill a new machine of this exercise would get (CARRY, HINT or NONE). Sets sorted by
  position; a routine listing an exercise twice reads the same plan twice (edge case).
- **ProposalPlanner** `List<EquivalenceProposal> proposals(WorkoutInput saved, List<WorkoutInput> before)` — for each
  convertible exercise of the saved session whose machine has no session in `before` and that has a session in
  `before` on another machine: A = working load of the most recent such session (its machine and gym), B = working load
  just saved; none when either working load is empty (TRR-05 AC1, AC1a).

### Backend: engine

- **SetInput** gains `long machineId`, `String machine`, `boolean unilateral` (the repository fills them).
- **AttributeEngine** (modify): `progression()` key = exercise | machine id | side for every exercise, except a
  bilateral ruler lift, which keeps the cross-gym line (`gym` null, `machine` null) (TRR-02 AC6, TRR-03 AC2);
  `bestE1rm` used by `forca` skips unilateral sets (TRR-03 AC3). `ExerciseProgression` gains `machine` and
  `unilateral`. No `Rules` value changes and every stored set reads bilateral, so `Rules.CURRENT` stays v4; if the
  golden test's outputs move, the task bumps to v5 with the golden entry.
- **Personal records** (D17, "Por máquina"): `records()` uses the same key as `progression()` — exercise, machine and
  side, except a bilateral ruler lift, which keeps one record across gyms. `PersonalRecord` gains `machine` and
  `unilateral`; `CharacterEngine`'s record key and `RecordResponse` follow ("Mesa flexora (Bernal Espaço Fitness)",
  "· unilateral").

### Backend: controllers and MCP

- **TrainingController** (modify) and **TrainingRoutes**: `REGISTER`, `WORKOUTS`, `GYMS`, `MACHINES`,
  `MACHINE` (`/machines/{id}`), `EQUIVALENCES`. Requests (records, bounded): `RecordWorkoutRequest(day?, gym 1–60,
  routine? ≤8, minutes 1–600, effort 0–10, sets ≤60 of RecordSetRequest(exercise, machineId?, addedKg 0–500, sets
  1–20, reps 1–100, unilateral), idempotencyKey ≤64)`, `CreateGymRequest(name)`, `CreateMachineRequest(gym, exercise,
  name, baseKg)`, `UpdateMachineRequest(name, baseKg)`, `SaveEquivalenceRequest(machineA, loadA, repsA, machineB,
  loadB, repsB)`.
- **Responses**: `RegisterResponse(gameDay, gym?, gyms[], routines[], exercises[ExercisePlanResponse])`,
  `ExercisePlanResponse(code, name, equipment, convertible, defaultMachineId?, machines[MachinePlanResponse],
  newMachine PrefillResponse)`, `MachinePlanResponse(id, name, baseKg, prefill)`, `PrefillResponse(kind,
  sets[{addedKg?, reps?, unilateral}], hint?)`, `WorkoutSavedResponse(session, proposals[EquivalenceProposalResponse
  (exercise, fromMachineId, fromMachine, fromGym, loadA, repsA, toMachineId, toMachine, loadB, repsB)])`,
  `MachineResponse(id, gym, exercise, name, baseKg)`. `GymResponse(name, machines[MachineResponse])` replaces
  `equipment`; `TrainingResponse` gains `equivalences[EquivalenceResponse]`; `WorkoutSetResponse` gains `machine`,
  `unilateral`; `ProgressionResponse` gains `machine`, `unilateral`.
- **TrainingTools** (modify): `cadastrar_academia` item `maquina?` and the upsert text; `registrar_treino` set
  `maquina?`, `unilateral?`, and `carga_kg` described as "por halter nos exercícios de halter; nos de barra ou máquina,
  o que foi colocado além do peso base"; no proposals on this path (D9).
- **DarumaNarration** (modify): sets with "por lado" when unilateral and "em <machine>"; `training` lists each gym's
  machines with base weight and the equivalences ("20 kg ×10 em Cadeira extensora (Bernal) ≈ 15 kg ×10 em Cadeira
  extensora (Bulk Fit)").

### daruma-web

- **Service layer** (`src/api/services/useTrainingService.ts`, `training.handlers.ts`, `dtos.ts`): `useGetRegister(gym)`
  (`["daruma","training","register",gym]`), `useRecordWorkout()` (key from the input), `useCreateGym`,
  `useCreateMachine`, `useUpdateMachine`, `useSaveEquivalence`; each with MSW handler factories; fixtures in
  `src/test/trainingFixture.ts` (`buildRegister`).
- **workoutForm.ts** (`features/training/utils/`, unit): zod schema (minutes 1–600, effort 0–10; on checked sets
  load 0–500 and reps 1–100, each error on its own path); `exerciseRows(plan, machineId, target)` expands entries into
  one row per set (prefill kinds → values; HINT/NONE → empty load, reps placeholder = routine target); `listFor
  (routine, register)`; `swapExercise`, `addExercise`; `toRequest(values)` — checked rows only, consecutive equal rows
  of one exercise/machine/side merged into `sets = n`.
- **workoutDraft.ts** (`features/training/utils/`, unit): `loadDraft()`, `saveDraft(values)`, `clearDraft()` on
  `localStorage["daruma.workoutDraft.v1"]`, every access in try/catch; the draft holds the form values and the
  screen's idempotency key (made once per draft), so a reload and a second save send the same key.
- **CheckToggle** (`components/form/CheckToggle.tsx`, design system, story + README row): a 44 px pressed/raised
  square with `Icon check`, `aria-pressed`, label "Feita".
- **SetRow** (`features/training/components/SetRow.tsx`, story): ✓, load (`inputMode="decimal"`, suffix "kg", "por
  lado" when unilateral, "por halter" for HALTER), reps, "Unilateral" toggle, remove.
- **ExerciseCard** (`features/training/components/ExerciseCard.tsx`, story): name, machine `SelectField` when the gym
  has more than one machine (AC8), hint line, set rows, "Adicionar série", "Outra máquina", "Editar máquina",
  "Trocar exercício", "Remover".
- **MachineForm** (`features/training/components/MachineForm.tsx`, story): name + base kg; create and edit.
- **GymPicker** (`features/training/components/GymPicker.tsx`, story): `SelectField` of gyms + "Nova academia" inline name.
- **RegisterWorkoutView** (`features/training/RegisterWorkoutView.tsx`, story): day, gym, routine, exercise list
  (`useFieldArray`), "Adicionar exercício" (catalog `SelectField`), minutes, effort, primary "Salvar treino", outline
  "Descartar", error `Notice` + "Tentar de novo".
- **RegisterWorkoutPage** (`features/training/RegisterWorkoutPage.tsx`, flow test): reads `?rotina&dia`, the draft
  and the register bundle; rebuilds the list when gym or routine changes; saves, clears the draft and navigates to
  Treino with `{ proposals }` in router state.
- **EquivalenceProposals** (`features/training/components/EquivalenceProposals.tsx`, story): one card per proposal,
  "<A> kg x<repsA> em <machine> (<gym>) ≈ <B> kg x<repsB> aqui", A and B editable, "Salvar", "Agora não"; a saved or
  dismissed card leaves the list; 0 or empty refused in place.
- **TrainingView / SessionsPanel / ProgressionPanel** (modify): "Registrar treino" `LinkButton` (primary; Treino has
  none today), set lines "… com 40 kg por lado · Mesa flexora", progression heading "<exercise> · <machine> (<gym>)"
  plus " · unilateral"; proposals panel on top when router state has them.
- **MachinesPanel** (`features/training/components/MachinesPanel.tsx`, story; D16): on Treino, each gym with its
  machines (exercise, name, base kg) and "Editar" opening `MachineForm` (rename, base weight) through
  `useUpdateMachine`. The register screen keeps its own "Editar máquina" (D16: both places).
- **TodayPanel** (modify): with a planned routine, `secondaryAction` "Registrar treino" →
  `/treino/registrar?rotina=<code>&dia=<gameDay>`.

---

## Data Models

### machines (V4)

```sql
CREATE TABLE machines (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_machines PRIMARY KEY,
  gym_id bigint NOT NULL CONSTRAINT fk_machines_gym_id REFERENCES gyms (id) ON DELETE CASCADE,
  exercise varchar(48) NOT NULL,
  name varchar(60) NOT NULL,
  base_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machines_base_kg CHECK (base_kg BETWEEN 0 AND 500),
  created_at timestamptz NOT NULL
);
CREATE UNIQUE INDEX uk_machines_gym_id_exercise_name ON machines (gym_id, exercise, lower(name));
```

### machine_equivalences (V4)

```sql
CREATE TABLE machine_equivalences (
  id bigint GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_machine_equivalences PRIMARY KEY,
  machine_a_id bigint NOT NULL CONSTRAINT fk_machine_equivalences_machine_a_id REFERENCES machines (id) ON DELETE CASCADE,
  machine_b_id bigint NOT NULL CONSTRAINT fk_machine_equivalences_machine_b_id REFERENCES machines (id) ON DELETE CASCADE,
  load_a_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machine_equivalences_load_a_kg CHECK (load_a_kg > 0 AND load_a_kg <= 1000),
  reps_a smallint NOT NULL CONSTRAINT ck_machine_equivalences_reps_a CHECK (reps_a BETWEEN 1 AND 100),
  load_b_kg numeric(6, 2) NOT NULL CONSTRAINT ck_machine_equivalences_load_b_kg CHECK (load_b_kg > 0 AND load_b_kg <= 1000),
  reps_b smallint NOT NULL CONSTRAINT ck_machine_equivalences_reps_b CHECK (reps_b BETWEEN 1 AND 100),
  recorded_at timestamptz NOT NULL,
  CONSTRAINT ck_machine_equivalences_order CHECK (machine_a_id < machine_b_id),
  CONSTRAINT uk_machine_equivalences_pair UNIQUE (machine_a_id, machine_b_id)
);
CREATE INDEX idx_machine_equivalences_machine_b_id ON machine_equivalences (machine_b_id);
```

A and B are **total** kg (base + added) with their reps; the ratio is derived, never stored. An equivalence is
configuration (like a gym), replaced in place; the session facts it was proposed from stay untouched.

### workout_sets (V4 expand, V5 contract)

```sql
-- V4
ALTER TABLE workout_sets ADD COLUMN machine_id bigint CONSTRAINT fk_workout_sets_machine_id REFERENCES machines (id);
ALTER TABLE workout_sets ADD COLUMN unilateral boolean NOT NULL DEFAULT false;
CREATE INDEX idx_workout_sets_machine_id ON workout_sets (machine_id);
-- V5
ALTER TABLE workout_sets ALTER COLUMN machine_id SET NOT NULL;
DROP TABLE gym_equipment;
```

### Backfill (V4, production-safe)

```sql
WITH names (code, name) AS (VALUES
  ('AGACHAMENTO_LIVRE', 'Agachamento livre'), ... -- the 29 codes of the catalog at V3, with their display names
), pairs AS (
  SELECT gym_id, exercise FROM gym_equipment
  UNION
  SELECT s.gym_id, w.exercise FROM workout_sets w JOIN workout_sessions s ON s.id = w.session_id  -- every version
)
INSERT INTO machines (gym_id, exercise, name, base_kg, created_at)
SELECT p.gym_id, p.exercise, COALESCE(n.name, p.exercise), COALESCE(e.base_kg, 0), now()
FROM pairs p
LEFT JOIN gym_equipment e ON e.gym_id = p.gym_id AND e.exercise = p.exercise
LEFT JOIN names n ON n.code = p.exercise;

UPDATE workout_sets w SET machine_id = m.id
FROM workout_sessions s, machines m
WHERE s.id = w.session_id AND m.gym_id = s.gym_id AND m.exercise = w.exercise;
```

`pairs` reads every version of every session (superseded and removed ones too), so every set gets a machine and V5's
`NOT NULL` holds. Flyway runs each migration in one transaction: a failure leaves V3's data as it was. On production
(one player, gyms Bernal Espaço Fitness and Bulk Fit, two sessions) this makes Bulk Fit: Supino reto com barra (20 kg),
Puxada frontal, Elevação lateral; Bernal: Cadeira extensora, Leg press, Cadeira flexora, Panturrilha em pé (0 kg each).
Past sets keep their snapshotted `base_kg`.

### Fact schema version

`FactStamp.of(..., int schemaVersion)`; `WorkoutService` stamps `WORKOUT_SCHEMA_VERSION = 2`. The reader treats a
row with `schema_version = 1` as bilateral regardless of the column (TRR-03 AC5); the column default already reads
false for them.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Machine name repeats one of the gym and exercise (ignoring case) | 409 `machine-name-taken`; `recordErrorMessage` shows a Daruma 409 detail too | "Já existe a máquina <name> para <exercise> nesta academia." beside the name field |
| `registrar_treino` names an unknown machine | 422 `machine-not-found`, nothing stored | Claude reads "Máquina não encontrada: X. Em <gym>, <exercise> tem: A, B." |
| `machineId` of another gym, exercise or player | 422 `machine-not-found` (404 on `PATCH /machines/{id}` for another player) | Error notice; nothing stored |
| Equivalence with a load 0 or empty | zod in the card; 422 `equivalence-invalid` on the server | "As duas cargas precisam ser maiores que 0." on the card |
| Equivalence between different exercises | 422 `equivalence-invalid` | Not reachable from the screen |
| Fields out of bounds on save | zod marks each field (AC13); `@Valid` 422 `validation-failed` server-side | Each wrong field marked, nothing sent |
| Save fails (offline, 5xx) | Form and draft kept; `Notice` error + "Tentar de novo" resends with the same key | Nothing typed is lost (AC14) |
| Double "Salvar treino" | Button disabled while pending; same idempotency key from the draft | One workout (AC15) |
| `localStorage` blocked | Draft calls swallow the error | Screen works without the draft |

New slugs need their copy only where the web branches on them; the detail is the server's text.

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| `cadastrar_academia` deletes every base weight it is not given | `training/repository/TrainingConfigRepository.java:59` (`replaceEquipment`) | With machines holding history, a call naming one machine would erase the rest | `upsertByName`, never `DELETE` (TRR-02 AC9); IT calls it twice with different items and asserts both machines and their sets remain. |
| Dropping `gym_equipment` breaks the export and three ITs | `account/repository/AccountExportRepository.java:32`, `TrainingConfigIT:46`, `TrainingConfigIT:94` | Build red, export 500 | Expand/contract: V4 adds, code moves (dual write until then), V5 drops in the task that switches the export and those tests. |
| A set with no machine after the backfill | V4 backfill | V5 `NOT NULL` fails the deploy | `pairs` reads every version (removed and superseded too); the migration IT seeds a removed session and a superseded version and asserts zero nulls before V5. |
| Backfill names from a frozen list | V4 `names` CTE | A code outside the list gets its code as name | The list is all 29 codes present at V3 (the only ones data can hold); COALESCE keeps it safe; rename exists. |
| Prefill reads all effective sessions in memory | `RegisterService` | Grows with history | One player, ~150 sessions a year; `CharacterPerformanceIT` already bounds full-history reads; revisit if a second player appears. |
| Machine base weights start at 0 (Bernal) | production data | Converted loads would be off by the real base | "Editar máquina" on the screen sets the base; ratios use totals, so a later base change does not rewrite a stored equivalence. |
| The register view is the largest form in daruma-web | `RegisterWorkoutView` | Component over the 60-line rule | Logic in `workoutForm.ts`; `ExerciseCard`, `SetRow`, `GymPicker`, `MachineForm` split out; a `useRegisterWorkout` hook in the page if the container grows. |
| `findByRole` ready signals flake under load | daruma-web page tests (handoff of daruma-ui-review, note 22) | Random red runs | New page tests wait on `findByText` and query roles after. |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Where prefill and conversion run | Backend pure model, delivered as one bundle per gym | Rules where tests reach; one request per gym change; the MCP path shares them. |
| Machine identity on the wire | `machineId` from the app, `maquina` name from Claude | Ids survive a rename (AC7); Claude speaks names. |
| Equivalence storage | A, repsA, B, repsB as totals, pair ordered `a < b`, unique | Council: keep both numbers; ordering makes "replace for the pair" one unique key. |
| Working load for a proposal | Bilateral sets only; no proposal when either side has none | Per-side loads are not comparable to bilateral ones (D11); the spec's examples are bilateral. |
| Hint load | The added working load (what the field takes) | The hint sits next to the load field and speaks its convention. |
| Draft idempotency key | Made once per draft and stored with it | A reload after a lost answer resends the same key: one workout (AC15, AC17). |
| Saved set entries | Consecutive equal checked rows merged into `sets = n` | Treino and the engine read entries as today; one row per set only on screen. |
| Machine with many and none used yet | Lowest id | Deterministic; only reachable when Claude records before the app. |
| Rename and base edit | "Editar máquina" on the register screen and "Editar" in Treino's machines panel | D16: Lucas wants both ("Acho interessante ambos"); one `MachineForm` and one `PATCH` serve both. |
| Migration in two steps | V4 expand + backfill, V5 contract | Every task's commit stays green; both run in one deploy. |

No project-level decision changes; AD-031 (Daruma isolation, own Flyway history) and AD-033 (design system, story per
component) are conformed to.

---

## Product answers folded in

1. **Personal records** — per machine and side, like the progression (D17, "Por máquina").
2. **Editing a machine** — on the register screen and on Treino (D16, "Acho interessante ambos").
