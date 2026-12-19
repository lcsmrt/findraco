# Daruma Evolução Design

## Shape

One read, one truth: `GET /api/training` (`TrainingResponse`) carries the Evolução data, so the page, the Treino page and `ver_treino` read the same object (EVO-07 AC3). `progression` is replaced by `evolution` (one entry per progression line) and `recentRecords` (the 5 newest). Both are computed in a new pure engine, `EvolutionEngine`, built by `CharacterEngine` next to `AttributeEngine`, from the same sessions and weights.

```
WorkoutRepository ──SetInput(+warmup)──► CharacterEngine ─► AttributeEngine (Força, achievements: skip warm-ups)
                                                       └─► EvolutionEngine ─► CharacterState.evolution / recentRecords
TrainingReadService ─► TrainingResponse{evolution, recentRecords} ─► web EvolutionPage · DarumaNarration.training
SheetResponse ─► records without HEAVIEST_SET; ForcaResponse{+measuredCount, rulerLiftCount, unmeasured}
```

## API

### Warm-up storage (EVO-04)

- `V13__warmup_sets.sql`: `ALTER TABLE workout_sets ADD COLUMN warmup boolean NOT NULL DEFAULT false` (old rows are working sets, AC4).
- `SetInput` gains `boolean warmup` as its last component; the 8- and 5-argument constructors stay and pass `false`, so existing callers and tests keep compiling.
- `RecordSetRequest`, `WorkoutSetEntry` gain `@Nullable Boolean warmup`; `WorkoutService` stores `Boolean.TRUE.equals(entry.warmup())`; `WORKOUT_SCHEMA_VERSION` 3.
- `registrar_treino` set schema gains `aquecimento` (boolean); `TrainingTools` maps it.
- `WorkoutSetResponse` gains `boolean warmup`; the narration's `sets` writes " (aquecimento)".

### Warm-ups out of the rules (EVO-04 AC5, EVO-01 AC9)

Skip `set.warmup()` in `AttributeEngine.bestEstimate`, `lastBilateralSet`, `bestPerLine` (heaviest-set records/achievements), `NextLoad`, `PrefillPlanner` (the `Done` sets) and `ProposalPlanner`.

### `EvolutionEngine` (character.model, pure)

- `Strength.epley(total, reps)` (one rep = load) and `Strength.band(total, reps)` → `[low, high]` by the spec formula; `margin = (high − low) / 2 / estimate`.
- `ProgressionLine` (moved out of `AttributeEngine` as a package-private top-level record, same rules) groups sets.
- For each line: working sets with total > 0 (bodyweight lines: bodyweight on the day + added; with no weight recorded at all the line is `bodyweightMissing` and gets no points).
- Two views per line, `UP_TO_TEN` (reps ≤ 10) and `ALL`: points (day, estimate, low, high, line, source kg as shown, reps, bodyweight used), `headline` (best point of [today−59, today], else the last point with `stale`), `changeKg` (headline − first point, null with one point), `hiddenSets` (count of working set entries left out by the filter).
- Records per line (working sets, total > 0, as told: added load for bodyweight): per reps the heaviest, earliest on tie, minus dominated rows; `recentRecords` = the 5 newest across lines (ties by line order).
- Ordering of lines = today's progression order.

### Responses

- `EvolutionLineResponse(exercise, name, gym, machine, unilateral, bodyweight, rulerLift, bodyweightMissing, upToTen, all, records)`, `EvolutionViewResponse(points, headline, changeKg, hiddenSets)`, `StrengthPointResponse`, `StrengthHeadlineResponse(estimateKg, lowKg, highKg, marginPercent, kg, reps, day, bodyweightKg, stale)`, `RepRecordResponse(reps, kg, day)`, `RecentRecordResponse(name, rulerLift, bodyweight, reps, kg, day)`.
- `ProgressionResponse`, `ProgressPointResponse`, `ExerciseProgression`, `ProgressPoint`, `AttributeEngine.progression()` are deleted.
- `SheetResponse.records` drops `HEAVIEST_SET` (EVO-05 AC6); `WeekResponse` keeps them (week summary celebrations, out of scope).
- `ForcaResponse` gains `measuredCount`, `rulerLiftCount` and `unmeasured: List<UnmeasuredLiftResponse(exercise, name)>`, ruler lifts with no bilateral set at all (EVO-06).
- `daruma-openapi.json` regenerated.

### Narration (EVO-07)

`DarumaNarration.training` appends "Força estimada (até 10 reps): Supino reto 40 kg ±7%, de 30 kg × 10 em 03/12; …" for lines with a non-stale `UP_TO_TEN` headline, then "Recordes: Supino reto 8×40 kg, 10×35 kg; …". `ver_treino` description updated.

## Web

- `dtos.ts`: the new types; `TrainingResponse.progression` → `evolution`, `recentRecords`; `WorkoutSetResponse.warmup`; set request `warmup`; `ForcaResponse` additions.
- Route `PATHS.evolution = "/treino/evolucao"` → `EvolutionPage` (container: `useTraining`, loading/error like `TrainingPage`) → `EvolutionView` (tabs Força/Recordes, filter state local).
- Components in `features/training/components/`: `StrengthChart` (SVG: time-scaled x, band rects, step line, dots; tokens only), `StrengthCard` (header with Força tag, headline/change/margin, notes, "Como foi estimado" `<details>`), `RepFilter`, `RecordsTab`. Each with a story; logic (`chartGeometry`) in `utils/` with a unit test.
- `TrainingView`: `ProgressionPanel` removed, a `LinkButton` "Evolução".
- Register form: `warmup` in `workoutForm` schema/payload, a `CheckToggle` "Aquecimento" in `SetRow`; `SessionsPanel` marks warm-up sets.
- Ficha `AttributeDetails` (Força): unmeasured lifts "Ainda não medido" and "Média de N dos 6 levantamentos".
- `package.json` prerelease bump in its own commit.
