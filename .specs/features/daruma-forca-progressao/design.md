# Daruma Força and Progression Design

**Spec**: `.specs/features/daruma-forca-progressao/spec.md` (approved 2026-12-08)
**Status**: Draft

---

## Architecture Overview

Three changes, all decided in the backend's pure model and only shown by the screens:

1. **Força (Rules v5).** Six ruler lifts. Epley stays inside `AttributeEngine` for ruler sets of 1-10 reps, and it
   leaves the engine only as a bodyweight ratio, a tier and the set it was estimated from. The 1RM in kg is never
   returned.
2. **Records and progression.** A record is the heaviest total load, with ties broken by more reps. The Treino
   progression is the heaviest total load per session. Both are keyed by line as today: exercise, machine and side,
   with a bilateral ruler lift on one line across gyms.
3. **Next load.** `RegisterService` computes the hold-back reason from the character's status. `PrefillPlanner`
   passes the last session's sets on the machine through the pure `NextLoad` rule, once for each routine that lists
   the exercise. Each machine prefill then carries one suggestion per routine (the suggested rows and the reason
   line). The screen applies the suggestion of the routine it lists from, which is a lookup and not a rule.

```mermaid
sequenceDiagram
    participant W as daruma-web (Registrar treino)
    participant R as RegisterService
    participant C as CharacterService.view
    participant P as PrefillPlanner (pure)
    participant N as NextLoad (pure)
    W->>R: GET /api/daruma/training/register?gym=
    R->>C: status + conditions of the game day
    C-->>R: CharacterView
    R->>N: holdBack(status, conditions, rules)
    R->>P: plan(gym, machines, history, equivalences, routines, holdBack, rules)
    P->>N: suggest(lastSetsOnMachine, equipment, targetReps, holdBack, rules) per routine listing the exercise
    P-->>R: per machine: prefill + suggestions[routine]
    R-->>W: RegisterResponse
    W->>W: rows of a routine-listed entry take suggestions[routine].sets, the card shows its line
```

### Approaches considered (suggestion)

| Approach | What | Verdict |
| -------- | ---- | ------- |
| **A. Suggestions per routine in the bundle (chosen)** | Every OWN/CARRY prefill carries `suggestions[]`, one per routine that lists the exercise, with rows and line | Rules run in the backend under unit tests. The screen keeps choosing the routine inside the form with no refetch, and the bundle grows by a few rows. |
| B. `?routine=` on GET /register | The bundle is built for one routine | The routine is a form field (`useRegisterWorkoutForm`). Changing it would refetch and remount the form, which loses typed values. |
| C. Web compares reps with target | The bundle sends the last sets and the step, and the web decides | Puts a rule the user sees in the browser (skill rule 6), and the hold-back would still need the server. |

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --------- | -------- | ---------- |
| `AttributeEngine.forca / detrainedE1rm / bestE1rm` | `character/model/AttributeEngine.java` | Same 60-day best and detraining (U15). The best now carries its source set, and barra fixa adds bodyweight. |
| `AttributeEngine.Line`, `records`, `progression`, `bestPerLine` | same file | Same keys. The per-line value changes from Epley to the heaviest set (kg, reps). |
| `Tiering.rank`, `Tier` | `character/model/Tiering.java` | Unchanged; progress toward the next tier (AC4) comes from it. |
| `Rules.CURRENT`, `CharacterEngineGoldenTest` | `character/model/Rules.java` | Versioned bump (see Rules v5). Follows c2b46fe4: `version` 4→5, a new golden entry per scenario, the test method renamed `goldenValuesUnderRulesV5`, and `rulesVersion` asserts moved to 5 in `SheetIT`, `HomeIT`, `CharacterReadsIT`, `SleepRecordIT`, `TrainingReadIT`. |
| `PrefillPlanner` Kinds and `rows()` | `training/model/PrefillPlanner.java` | Suggestions attach to OWN and CARRY prefills only (AC6). |
| `WorkingLoad`, `Kg.format` | `training/model/` | `Kg.format` writes the line's loads ("32,5"). |
| `CharacterService.view` from a training service | `training/service/TrainingReadService.java:57` | This precedent lets `RegisterService` read the status. |
| `RecordResponse.of` label | `character/response/RecordResponse.java` | Keeps "<machine> (<gym>) · unilateral" and gains reps. |
| Sheet and Treino screens | `daruma-web/src/features/sheet/components/AttributePanels.tsx`, `RecordsPanel.tsx`, `features/training/components/ProgressionPanel.tsx` | Same panels with new copy. |
| Register form | `features/training/utils/workoutForm.ts`, `useRegisterWorkoutForm.ts`, `components/ExerciseCard.tsx` | `rowsOf` takes the routine's suggestion, and the card shows its line where the hint line sits. |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| REST (contract change) | `LiftResponse` and `RecordResponse` change shape, `ProgressPointResponse.e1rm` becomes `kg`, and `PrefillResponse` gains `suggestions`. `backend/daruma-openapi.json` is regenerated in the same task (`-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true`). |
| MCP | `ver_ficha` (`DarumaNarration.sheet`) narrates ratios, tiers, source sets and records as "60 kg × 12". Record achievements (`CharacterEngine.recordText`) read "Recorde em X: 60 kg × 12.". No suggestion goes over MCP (spec, out of scope). |
| Schema | None. Every value is derived on read. |
| daruma-web | `dtos.ts` mirrors the contract. The release bump goes to `0.2.0-beta.2` (the app shows `__APP_VERSION__`; CLAUDE.md rule, precedent `6e6c7882`). |

---

## Components

### Backend: Força (character.model)

- **Exercise** (modify): `REMADA_CURVADA_BARRA` and `BARRA_FIXA` become `rulerLift = true`. Javadoc: six ruler
  lifts. `ExerciseCatalogTest#onlyTheFourFreeBarbellLiftsAreRulers` becomes `theSixRulerLifts`.
- **AttributeEngine.forca** (modify):
  - Reads only bilateral sets of the ruler lifts with 1 ≤ reps ≤ `epleyMaxReps` (now 10).
  - Barra fixa load = bodyweight in force on the session day (else the first weight recorded after it) + the set's
    total.
  - Keeps the best estimate of the 60-day window, else the last session's, and the U15 detraining factor. It also
    keeps **the set that gave it**.
  - A ruler lift with bilateral sets but none of 1-10 reps is listed with no ratio, no tier and `needsShortSet = true`
    (AC5).
  - Ratio = detrained estimate / bodyweight(asOf) × age factor, ranked against the sex standard (AC2, unchanged
    formula).
- **LiftResult** (replace fields): `(Exercise exercise, Optional<SourceSet> source, LocalDate lastSetOn,
  OptionalDouble ratio, Optional<Tier> tier, boolean needsShortSet)`. **SourceSet** `(double kg, int reps,
  boolean bodyweight)`: for barra fixa, `kg` is the added load and `bodyweight = true`; otherwise it is the total
  load. The estimate itself stays private to the engine.
- **Rules v5**: see Data Models.

### Backend: records and progression (character.model)

- **RecordKind**: `E1RM` becomes `HEAVIEST_SET`.
- **PersonalRecord**: gains `int reps` (0 for the other kinds).
- **AttributeEngine.records / progression / bestPerLine**:
  - The per-line best of a session is the set with the heaviest `totalKg()` and, at that load, the most reps.
  - Sets with total 0 are skipped, as today.
  - A record is replaced only by a heavier set or, at equal load, more reps (AC1).
  - Progression points hold that load per session day (AC2).
- **ProgressPoint** `(LocalDate day, double kg)`.
- **ExerciseProgression**: the Javadoc says heaviest load.
- **CharacterEngine**: the achievement "better than before" uses the same order (load, then reps). `recordText` for
  `HEAVIEST_SET` reads "Recorde em <exercise>: <Kg.format(kg)> kg × <reps>.".

### Backend: responses and narration

- **LiftResponse** `(exercise, name, @Nullable Double setKg, @Nullable Integer setReps, boolean bodyweight,
  LocalDate lastSetOn, @Nullable Double ratio, tier?, nextTier?, progressPercent?, boolean needsShortSet)`. There is
  no `e1rm`.
- **RecordResponse** `(kind, label, value, unit, @Nullable Integer reps, date)`. `reps` is set for `HEAVIEST_SET`.
- **ProgressPointResponse** `(day, kg)`.
- **SheetResponse.lift** maps the new fields.
- **DarumaNarration.sheet**:
  - Each lift reads "<name> ×0,54 do peso (Iniciante), estimado de 25 kg × 10". Barra fixa reads "… estimado de peso
    do corpo + 5 kg × 8", or "peso do corpo × 8" when nothing was added.
  - With `needsShortSet` it reads "<name> sem medida: faça uma série de até 10 repetições".
  - With no ratio (profile missing) it reads "<name> 25 kg × 10".
  - Records read "<label> 60 kg × 12 em 30/11".
- `DarumaNarration.training` needs no change: it narrates no progression.

### Backend: next load (training.model + service)

- **NextLoad** (`training/model/NextLoad.java`, new, pure):
  - `static Optional<String> holdBack(Status status, List<Condition> conditions, Rules rules)`:
    - It returns the reasons that apply, in this order, joined by ", ": "Energia baixa" when Energia has a value
      below `rules.rendimento().energiaMidFrom()` (40), "Fadiga alta" when `fadiga ≥ rules.rendimento().fadigaLowFrom()`
      (70), and "Privado de sono" when that condition is active.
    - Energia "sem dados" holds nothing back.
    - These are the same bands rendimento uses (U14), so no new threshold is added.
  - `static Optional<Suggestion> suggest(List<SetInput> lastSets, Equipment equipment, int targetReps,
    Optional<String> holdBack, Rules rules)`. `lastSets` are the exercise's sets on the prefilled machine in that
    session. It decides as follows:
    - Step = `rules.progression().stepKg()` (2.5) for BARRA_LIVRE, MAQUINA and CABO, and `dumbbellStepKg()` (1.0) for
      HALTER. PESO_CORPORAL gets no suggestion.
    - Top = the heaviest `totalKg()` among `lastSets`. Judged = the sets at top, whether bilateral or unilateral, with
      unilateral reps per side (edge cases). n = the sum of their `sets`.
    - Every judged set has reps ≥ target, with no hold-back (AC1). The rows at top get `addedKg + step` and keep
      their reps. Line: "Bateu {n}×{target} com {added} kg: sobe para {added+step} kg".
    - Every judged set has reps ≥ target, with a hold-back (AC3). The rows stay as they are. Line: "Mantém {added} kg
      hoje: {reason}".
    - Some judged set has reps < target (AC2). The rows stay as they are. Line: "Mantém {added} kg e busca {target}
      repetições".
    - `{added}` is the added load of the top sets (what the field holds), written by `Kg.format`.
  - `record Suggestion(List<PrefillPlanner.PrefillSet> sets, String line)`.
- **PrefillPlanner.plan** (modify): new parameters are `List<RoutineEntry-by-routine>` (code → entries) and
  `Optional<String> holdBack, Rules rules`.
  - OWN and CARRY prefills get `suggestions: List<RoutineSuggestion(String routine, List<PrefillSet> sets,
    String line)>`, one for each routine whose entries name the exercise (`Exercise.fromName`). The first entry's
    `targetReps` is used when a routine repeats it.
  - CHAIN, HINT, NONE and `newMachine` get an empty list (AC4, AC6).
  - The prefill's own `sets` stay the last session as it was (AC4: no suggestion means "as today").
- **RegisterService.register** (modify): it reads `characters.view(ref, zoneHeader)` and gets the hold-back from
  `NextLoad.holdBack(state.status(), state.conditions(), Rules.CURRENT)`. The routines come from
  `config.routinesOf(id)`, which already supplies the bundle.
- **PrefillResponse** gains `List<SuggestionResponse> suggestions`, with `SuggestionResponse(String routine,
  List<PrefillSetResponse> sets, String line)`.

### daruma-web

- **dtos.ts**:
  - `LiftResponse`: `setKg`, `setReps`, `bodyweight` and `needsShortSet` replace `e1rm`.
  - `RecordResponse`: kind `"HEAVIEST_SET" | …` and `reps?`.
  - Progression points: `{ day, kg }`.
  - `PrefillResponse.suggestions: SuggestionResponse[]`.
  - Fixtures (`sheetFixture.ts`, `trainingFixture.ts`) follow the new shapes.
- **ForcaCard** (`AttributePanels.tsx`): each lift renders "<name> · ×0,54 do peso, estimado de 25 kg × 10 · <tier>".
  Barra fixa reads "peso do corpo + 5 kg × 8". `needsShortSet` renders "<name> · Faça uma série de até 10 repetições
  para medir". With no ratio it shows "<name> · 25 kg × 10". Copy lives in `copy/pt-BR.ts`
  (`sheet.forca.lift/ratio/estimatedFrom/bodyweight/needsShortSet`), and `e1RM` leaves the copy.
- **RecordsPanel**: a `HEAVIEST_SET` row reads "<label>: 60 kg × 12 · <date>".
- **ProgressionPanel**: draws `point.kg`.
- **workoutForm.ts**:
  - The entry gains `routine: string | null`, the routine it was listed from. It is optional in the loose draft
    shape, so a stored draft still parses.
  - `rowsOf(prefill, target, routine)` uses `prefill.suggestions.find(s => s.routine === routine)?.sets` when
    present.
  - `listFor` passes the routine code. `entryFor` from `addExercise`/`swapExercise` passes `null` (AC4), and a
    machine switch keeps the entry's `routine`.
  - `suggestionLine(plan, machineId, routine)` returns the line or null.
- **ExerciseCard**: reads the entry's `routine` and shows `suggestionLine` as a secondary line in the hint's place
  (the same Text, no new component).
- Rows stay unchecked (`done: false`): nothing is stored until Lucas checks the sets and saves (AC5, unchanged
  mechanism).

---

## Data Models

### Rules v5 (`Rules.CURRENT`)

| Change | v4 | v5 |
| ------ | -- | -- |
| `version` | 4 | 5 |
| `attributes.epleyMaxReps` | 12 | 10 |
| `standards.strength[REMADA_CURVADA_BARRA]` | - | M 0.50, 0.75, 1.00, 1.50, 1.75; F 0.30, 0.45, 0.70, 0.95, 1.25 |
| `standards.strength[BARRA_FIXA]` (bodyweight + added) | - | M 0.95, 1.20, 1.45, 1.70, 2.00; F 0.75, 0.95, 1.15, 1.40, 1.65 |
| new `Progression(double stepKg, double dumbbellStepKg)` | - | 2.5, 1.0 |

Thresholds are the bodyweight multiples where Iniciante, Novato, Intermediário, Avançado and Elite start (Strength
Level's Beginner…Elite), as the four existing lifts do. v5 is unreleased while this branch is open, so T3 adds
`Progression` under v5 without a second bump.

**Sources (looked up 2026-12-08):**

- Bent-over row: strengthlevel.com/strength-standards/bent-over-row/kg gives bodyweight ratios directly: male 0.50×,
  0.75×, 1.00×, 1.50×, 1.75×; female 0.30×, 0.45×, 0.70×, 0.95×, 1.25×. Confirmed.
- Pull-ups: strengthlevel.com/strength-standards/pull-ups/kg gives **no ratio**. It gives reps, or the 1RM as
  **added** weight per bodyweight (negative = assisted). The v5 ratios are derived as (bodyweight + added) /
  bodyweight at a reference bodyweight:
  - Male at 70 kg: −2, +13, +31, +50, +71 kg → 0.97, 1.19, 1.44, 1.71, 2.01.
  - Female at 60 kg: −16, −4, +9, +23, +38 kg → 0.73, 0.93, 1.15, 1.38, 1.63.
  - Both are rounded to 0.05. Across 60-90 kg male the derived ratio moves by about ±0.05 (60 kg: 0.93…2.07; 90 kg:
    0.98…1.88).
  - The page does not say outright that its added-weight 1RM excludes bodyweight. Its text ("If positive, you add on
    weight using a weight belt") implies it does. Treat this ruler as **derived, not confirmed**.
- The four existing lifts are unchanged. Commit 18095da5 recorded that their Strength Level page could not be read
  reliably then, and this feature does not revisit them.

### Golden test

`CharacterEngineGoldenTest` gains entry 5 for each scenario. Its `summary` prints each lift as
`EXERCISE:<ratio or ->:<source kg>x<reps>:<tier>@<position>` instead of the e1RM, so the golden pins no kg estimate. The
male scenario's supino 12-rep sets (if any) drop out of Força, which is the visible effect of `epleyMaxReps` 10.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Profile lacks bodyweight, birth date or sex | `profileMissing` as today; lifts listed with their source set, no ratio or tier | "Complete o perfil (peso, nascimento, sexo)" (existing) |
| Barra fixa set with no weight recorded at all | Same as profile missing (no bodyweight) | Same notice |
| Ruler lift with only sets above 10 reps | `needsShortSet`, no tier | "Faça uma série de até 10 repetições para medir" |
| Routine names an exercise outside the catalog | `Exercise.fromName` empty → no suggestion | Row prefill as today |
| Energia "sem dados" | No hold-back | Suggestion as AC1/AC2 |
| Character view fails to compute | It is the same view Treino already computes, so it fails the same way | Error screen with retry (existing) |

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| Epley on pull-ups (bodyweight + added) is less validated than on barbell lifts | `AttributeEngine.forca` | Tier off by a step for high-rep pull-ups | Capped at 10 reps like the others, and the line says "estimado" (spec's confirmed default). Revisit when Lucas does weighted sets. |
| The pull-up ruler is derived from added-weight tables at a reference bodyweight | `Rules.CURRENT` standards | The ruler drifts by about ±0.05 away from 70 kg (male) or 60 kg (female) | Documented above as derived and not confirmed. The values sit in `Rules` and change with a version bump. |
| Records, progression and the achievement key change meaning (e1RM → heaviest set) | `CharacterEngine.java:147-160` | A first read after deploy could raise "Recorde" achievements for sets that were already records | Achievements compare against `records(today - 2)` computed under the same rules, so both sides move together. `CharacterEngineTest` covers the order. |
| Remada curvada and barra fixa move to a cross-gym line once they become ruler lifts | `AttributeEngine.Line.of` | Their per-machine progression lines merge into one | Intended: a free-weight or bodyweight lift reads the same in every gym. Noted for the Treino check. |
| RegisterService now computes the full character per register read | `RegisterService.register` | A few ms more per opening | Treino already does the same (`TrainingReadService`). `CharacterPerformanceIT` bounds full-history reads. |
| A stored draft lacks the entry's `routine` | `workoutDraft.ts` / `workoutValuesShape` | A draft could fail to parse and be dropped | `routine` is optional in the loose shape and read as null. |
| Tests run one at a time (7.5 GB RAM) | all tasks | OOM if Maven and Vitest overlap | Stated in tasks.md: one runner at a time. |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Where the suggestion is decided | `NextLoad` (pure, `training.model`), called by `PrefillPlanner`, with the hold-back from `RegisterService` | Rules run where unit tests reach them, next to the prefill they change. |
| How the routine selects a suggestion | One suggestion per routine in the bundle, looked up by code on the screen | The routine stays a form field with no refetch (approach A). |
| The `{load}` in the lines | The added load, the value the field holds (per dumbbell for HALTER) | It matches the prefilled field and the existing hint ("Última vez: 30 kg"). The spec example "30 kg → 32,5 kg" reads the same. |
| CARRY prefills (free weights from another machine) | Get suggestions | Non-convertible loads carry as-is, so they compare. AC6 names chain and hint only, so CARRY is kept. |
| Bodyweight exercises (PESO_CORPORAL) | No suggestion | The spec gives steps only for barbell, machine, cable and dumbbell. Barra fixa's added weight has no agreed step. |
| Several hold-back reasons at once | All of them, joined by ", " in the order Energia, Fadiga, Privado | It tells Lucas everything that holds him back, in one line. |
| A judged set that is unilateral | Reps per side against the target | Spec edge case. A per-side load sits next to bilateral loads only when the totals are equal. |
| Barra fixa source set | `kg` = added, `bodyweight = true`; the screen writes "peso do corpo + N kg × r" | No kg figure Lucas did not lift (success criterion): bodyweight + added is not a number he typed. |
| Rules version | One bump to v5 for the whole feature | The project pattern: any rule value change bumps the version and gets a golden entry (c2b46fe4). |
| Release | `daruma-web` `0.2.0-beta.1` → `0.2.0-beta.2` in its own `chore(release): daruma-web 0.2.0-beta.2` commit | CLAUDE.md frontend bump rule. The PWA shows the version, as in precedent 6e6c7882. |

No project-level decision changes. This design conforms to AD-031 (Daruma isolation), AD-033 (design system: no new
component, text through `Text`) and AD-019-style contract snapshot (`daruma-openapi.json` regenerated with the change).
