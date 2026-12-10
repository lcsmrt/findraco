# Daruma Níveis Design

**Spec**: `.specs/features/daruma-niveis/spec.md` (approved 2026-12-09)
**Status**: Draft

---

## Architecture Overview

Every level is decided in the backend's pure model (`character.model`) and only shown by the screens and the narration:

1. **One ladder (Rules v6).** Each attribute yields a **position** 0-100 through a piecewise-linear **ruler**. The
   pure `Ladder` turns a position into a **level**: one of 32 steps, 8 tiers × divisions IV-I. Tier starts, rulers and
   anchors live in `Rules`, so a later formula is a new rules version. Nothing is stored: a level is recomputed on
   every read, so it falls when its measure falls (NIV-01 AC6).
2. **The next step as a measure.** The ruler is inverted at the next step's start position. That gives the load,
   VO2max, Vigor score or pages that reach the next division (NIV-05 AC4, NIV-06).
3. **One contract.** `SheetResponse` carries the ladder, a `LevelResponse` per attribute and per lift, the
   next-step measure, a `missing` reason for an attribute with no level, and the monthly series as levels.
   `ver_ficha` narrates the same names, and the web shows them.

```mermaid
sequenceDiagram
    participant W as daruma-web (Ficha)
    participant S as SheetResponse.of
    participant E as AttributeEngine (pure)
    participant L as Ladder + Ruler (pure)
    W->>S: GET /api/daruma/character/sheet
    S->>E: vigor / forca / resistencia / sabedoria (asOf today), monthlySeries
    E->>L: ruler.position(measure) -> Ladder.level(position, tierStarts)
    E->>L: Ladder.nextStart(level) -> ruler.value(nextStart) -> next measure
    E-->>S: Level + next measure per attribute and lift
    S-->>W: ladder, levels, missing reasons, series of levels
    W->>W: one disclosure row per attribute; detail = ladder list, why, next step, chart
```

### Approaches considered (where the ladder lives)

| Approach | What | Verdict |
| -------- | ---- | ------- |
| **A. Backend decides position, level and next measure (chosen)** | `Ladder` and `Ruler` in `character.model`, unit-tested; the web shows names | Rules run where tests reach them (skill rule 6), and the narration and the screen read the same names. |
| B. Backend sends positions, web maps them to names | Smaller response | The ladder would exist twice (Java and TS), and the spec's success criterion says no two screens name a step differently. |
| C. Store the level on write | Fast reads | The spec says the level must fall with its measure and be recomputed under the rules in force. Rejected. |

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --------- | -------- | ---------- |
| `AttributeEngine.vigor / forca / resistencia / sabedoria / monthlySeries` | `daruma/api/.../character/model/AttributeEngine.java` | Same facts, windows, Epley, age factor and detraining. Only the ranking changes, from `Tiering` to ruler + `Ladder`. |
| `detrainedEstimate`, `bodyweightOn`, `latestWeight`, `ageOn` | same file | Forward mapping as today. The inverse reuses the age factor and bodyweight. |
| `Rules.CURRENT` + `CharacterEngineGoldenTest` | `character/model/Rules.java` | Bump to v6 with a golden entry per scenario. The pattern is the same as v5 (c2b46fe4), and the method is renamed `goldenValuesUnderRulesV6`. |
| `Tiering`, `Tier` | `character/model/` | **Removed.** Replaced by `Ladder`, `Level` and `Ruler`. |
| `SheetResponse.of`, `LiftResponse`, `DarumaNarration.sheet/lift` | `character/response/`, `mcp/tool/` | Same mapping, new fields. |
| `AgendaPanel.DayRow` disclosure | `daruma/web/src/features/week/components/AgendaPanel.tsx` | The same pattern for the attribute row: a `button` with `aria-expanded`/`aria-controls`, a chevron `Icon`, and a detail rendered only while open. |
| `Panel`, `Text`, `Icon`, `LinkButton`, `PATHS.profile`, `monthName`, `formatNumber`, `formatRatio`, `copy.chart.kg` | `daruma/web/src/components`, `lib`, `app/routing/paths.ts` | Reused as is. |
| `Sparkline`, `trimSeries` | `daruma/web/src/components/chart/` | **Kept for Treino** (`ProgressionPanel`, kg). The Ficha stops using them and gets `LadderChart`. |
| `SheetPage.test.tsx`, `sheetFixture.ts`, `sheetHandlers` | `daruma/web/src/features/sheet/`, `src/test/` | The flow tests and the fixture follow the new shape. |

### Integration Points

| System | Integration Method |
| ------ | ------------------ |
| REST (contract change) | The `SheetResponse` family changes shape (Data Models). `daruma/api/daruma-openapi.json` is regenerated in the same commit (`-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true`, CLAUDE.md). |
| MCP | `ver_ficha` (`DarumaNarration.sheet`) narrates tier and division names, the next step and the ladder. No other tool narrates attribute tiers (`ver_personagem`/Home has none). |
| Schema | None. Every level is derived on read. |
| Rules version | v5 → v6. `rulesVersion` asserts move to 6 in `SheetIT`, `HomeIT`, `CharacterReadsIT`, `DarumaMcpServerIT`, `DarumaToolScopeIT` and `DarumaAccountIT` (stored facts keep their own version; only the read version moves). |
| daruma-web release | `daruma/web/package.json` `0.2.0-beta.5` → `0.2.0-beta.6` in its own `chore(release): daruma-web 0.2.0-beta.6` commit (CLAUDE.md; the PWA shows `__APP_VERSION__`). |

---

## Components

### Backend: the ladder (character.model, new, pure)

- **`Ladder`** (`character/model/Ladder.java`, final class, static):
  - `public static final List<String> TIERS = List.of("Iniciante", "Praticante", "Intermediário", "Experiente",
    "Avançado", "Mestre", "Grão-mestre", "Lenda")`.
  - `static final List<String> DIVISIONS = List.of("IV", "III", "II", "I")`, where index 0 is the lowest.
  - `static Level level(double position, List<Double> tierStarts)`:
    - The position is clamped to [0, 100].
    - The tier is the last start ≤ position, so a value exactly on a start is that tier (edge case).
    - The tier's range is [start_t, start_{t+1}), and the last tier's range is [99.5, 100].
    - The division is `min(3, floor((p − start_t) / (width_t / 4)))`, so a value on a start is IV and 100 is Lenda I.
  - `static OptionalDouble nextStart(Level level, List<Double> tierStarts)` returns the start position of `step + 1`,
    or empty at step 31.
  - `static double stepStart(int step, List<Double> tierStarts)` = `start_t + (step % 4) × width_t / 4`.
- **`Level`** (`character/model/Level.java`, record) `(double position, int step)`, with step 0..31 (0 = Iniciante IV,
  31 = Lenda I). Methods:
  - `tier()`: `TIERS.get(step / 4)`.
  - `division()`: `DIVISIONS.get(step % 4)`.
  - `name()`: `tier() + " " + division()`, for example "Intermediário II".
  - `Optional<String> next()`: the name of `step + 1`, empty at 31.
- **`Ruler`** (`character/model/Ruler.java`, record) `(List<Double> values, List<Double> positions)`. Values strictly
  increase, and both lists have the same size.
  - `double position(double value)`: piecewise-linear, clamped to `positions.first()`/`positions.last()` outside the
    values.
  - `double value(double position)`: the inverse, piecewise-linear over the same points.

### Backend: positions and next measures (AttributeEngine)

All numbers come from `Rules.Levels` (Data Models). `L = rules.levels()`.

| Attribute | Position | Level | Next measure (at `Ladder.nextStart`) |
| --------- | -------- | ----- | ----------------------------------- |
| Vigor | the score itself (0-100), from 7 nights as today | `Ladder.level(score)` | `nextValue` = the next start, rounded **up** to 0.1 |
| Força, per lift | ratio (today's formula: detrained estimate / bodyweight × age factor) through the lift ruler | per lift | `nextKg` (below) |
| Força, overall | **mean of the lifts' positions** over the lifts with a level | `Ladder.level(mean)` | none, only the next name |
| Resistência | detrained VO2max through the sex/age-band ruler | as today, needs sex + birth date | `nextVo2max` = `ruler.value(nextStart)`, rounded **up** to 0.1 |
| Sabedoria | pages read in the last `L.sabedoriaDays` (365) days, through the pages ruler | always present (0 pages = Iniciante IV) | `nextPages` = `ceil(ruler.value(nextStart))` |

- **Força lift ruler**: values `[0, t1, t2, t3, t4, t5, t5 × L.strengthTopFactor]` and positions
  `[0, 5, 20, 50, 80, 95, 100]`.
  - `t1..t5` are the lift's existing `standards.strength[lift][sex]`, the Beginner…Elite bodyweight multiples.
  - `5, 20, 50, 80, 95` are `L.strengthPercentiles`.
  - A ratio above the last value caps at 100, which is Lenda I (edge case).
- **Resistência ruler**: values `[L.vo2FloorMlKgMin, v40, v60, v80, v95, v95 × L.vo2TopFactor]` and positions
  `[0, 40, 60, 80, 95, 100]`.
  - `v40..v95` are the existing Cooper values for the sex and age band.
  - `40, 60, 80, 95` are `L.vo2Percentiles`.
  - A VO2max below the floor is 0.
- **Sabedoria ruler**: values `L.sabedoriaPages` and positions `L.tierStarts + [100]`.
- **`nextKg`** (NIV-05 AC4), for a lift with a level that is below step 31:
  1. `ratio* = ruler.value(nextStart)`.
  2. `estimate* = ratio* × bodyweight(asOf) / ageFactor`. A set done today has detraining factor 1, which is what the
     forward mapping applies to a fresh set. The bodyweight and the age factor are the ones the ratio uses.
  3. `load* = estimate*` for reps = 1, else `estimate* / (1 + reps / 30)`, at the **source set's reps**.
  4. For a bodyweight lift (barra fixa, `Equipment.PESO_CORPORAL`), `load* −= bodyweight` (the added load), floored at 0.
  5. `nextKg = ceil(load* / 2.5) × 2.5`. The step is `rules.progression().stepKg()`, so no new constant.
- **Rounding up** uses a 1e-9 tolerance (`ceil(x / unit − 1e-9) × unit`), so float noise on an exact value never
  adds a whole unit.
- **Monthly series**: one `Optional<Level>` per month end for Vigor, Força (overall), Resistência and **Sabedoria**
  (new, the same 365-day window as of that day). `MonthlySeries(vigor, forca, resistencia, sabedoria)`.
- **30-day change: removed.** Nothing but the Ficha's "±N em 30 dias" line and the narration reads it. Positions make
  it a fraction of a division, which is the "percentage next to the level" the spec rules out (NIV-02 AC5). Removed
  with it: `AttributeChanges`, `AttributeEngine.changes`, `CharacterState.changes`, `change30d` in every response, the
  `CHANGE_DAYS` constant, the web line, and the tests of that behaviour
  (`everyTieredAttributeCarriesTheNextTierProgressAndTheChangeAgainstThirtyDaysBefore`,
  `vigorAndResistenciaChangeAgainstThirtyDaysBefore`). The behaviour is gone, not the guard.
- **Model records** (replace fields):
  - `Vigor(OptionalDouble value, int nights, Optional<Level> level, OptionalDouble nextValue)`
  - `LiftResult(Exercise exercise, Optional<SourceSet> source, LocalDate lastSetOn, OptionalDouble ratio,
    Optional<Level> level, OptionalDouble nextKg, boolean needsShortSet)`
  - `Forca(List<LiftResult> lifts, Optional<Level> level, boolean profileMissing)`. `overall` is gone, and the
    position is `level.position()`.
  - `Resistencia(OptionalDouble vo2max, String source, LocalDate measuredOn, boolean stale, Optional<Level> level,
    OptionalDouble nextVo2max, boolean profileMissing)`. `profileMissing` means sex or birth date is missing.
  - `Sabedoria(int totalPages, int pagesYear, Map<KnowledgeArea, Integer> pagesByArea, int booksFinished, Level level,
    OptionalInt nextPages)`. `totalPages`, `pagesByArea` and `booksFinished` stay all-time.
- The constants `VIGOR_TIERS`, `FORCA_TIERS` and `RESISTENCIA_TIERS` are deleted.

### Backend: responses (character.response)

- **`LevelResponse`** (new) `(String name, String tier, String division, int step, double position,
  @Nullable String next)`. Here `step` is 1..32 for people, `next` is null at Lenda I, and it is built by
  `LevelResponse.of(Level)`.
- **`LadderResponse`** (new) `(List<String> tiers, List<Double> starts)`. It is the ladder the detail lists and the
  chart draws its reference lines from.
- **`LevelMissing`** (new enum) `PROFILE, RULER_SET, VO2MAX`: why an attribute has no level.
- **`SheetResponse`** `(int rulesVersion, SheetProfileResponse profile, LadderResponse ladder, VigorResponse vigor,
  ForcaResponse forca, ResistenciaResponse resistencia, SabediriaResponse sabedoria, List<RecordResponse> records,
  SeriesResponse series)`. `profileMissing` leaves the top level, and its meaning moves to `forca.missing = PROFILE`.
- **`VigorResponse`** `(@Nullable Double value, int nights, int minNights, @Nullable LevelResponse level,
  @Nullable Double nextValue)`. `minNights = rules.attributes().vigorMinNights()` (7).
- **`ForcaResponse`** `(@Nullable LevelResponse level, @Nullable LevelMissing missing, List<LiftResponse> lifts)`:
  - `missing = PROFILE` when `forca.profileMissing()`.
  - `RULER_SET` when the profile is complete and no lift has a level (no ruler set, or only sets above 10 reps).
  - Null when there is a level.
- **`LiftResponse`** `(Exercise exercise, String name, @Nullable Double setKg, @Nullable Integer setReps,
  boolean bodyweight, LocalDate lastSetOn, @Nullable Double ratio, @Nullable LevelResponse level,
  @Nullable Double nextKg, boolean needsShortSet)`.
- **`ResistenciaResponse`** `(@Nullable Double vo2max, @Nullable String source, @Nullable LocalDate measuredOn,
  boolean stale, @Nullable LevelResponse level, @Nullable LevelMissing missing, @Nullable Double nextVo2max)`:
  - `missing = PROFILE` when sex or birth date is missing. Profile comes first: the Perfil holds both.
  - Else `VO2MAX` when there is no measure.
  - Else null.
- **`SabediriaResponse`** `(int totalPages, int pagesYear, List<AreaPagesResponse> byArea, int booksFinished,
  LevelResponse level, @Nullable Integer nextPages)`.
- **`SeriesPointResponse`** (new) `(double position, String name)`.
- **`SeriesResponse`** `(List<String> months, List<@Nullable SeriesPointResponse> vigor, forca, resistencia,
  sabedoria)`.
- `Rules` reaches `SheetResponse.of` as `Rules.CURRENT` for the ladder and `minNights`, as the view is computed
  under `Rules.CURRENT`.

### Backend: narration (`DarumaNarration.sheet`, `ver_ficha`)

Parts are joined by "; ", and the narration ends with ".". Numbers use `decimal()` (pt-BR comma) and `Kg.format`.
"N%" = `min(99, floor(position))`.

| Case | Text |
| ---- | ---- |
| Vigor with level | `Vigor Experiente III (72,4/100 em 40 noites; próximo: Experiente II com 72,5)` |
| Vigor without | `Vigor sem nível: registre 7 noites (3/7)` |
| Força with level | `Força Praticante I (acima de ~43% de quem treina; próximo: Intermediário IV)` |
| Força PROFILE | `Força sem nível: complete o perfil (peso, nascimento, sexo)` |
| Força RULER_SET | `Força sem nível: faça uma série de até 10 repetições de um levantamento de régua` |
| Resistência with level | `Resistência Intermediário IV (VO2max 42,5, acima de ~51% das pessoas do seu sexo e idade; próximo: Intermediário III com 43)` |
| Resistência PROFILE / VO2MAX | `Resistência sem nível: complete o perfil (peso, nascimento, sexo)` / `Resistência sem nível: registre um VO2max` |
| Sabedoria | `Sabedoria Praticante III (600 páginas em 365 dias, 2 livros terminados; próximo: Praticante II com 875 páginas)` |
| At Lenda I | `…; topo da escada)` in place of `próximo: …` |
| Lift with level | `Supino reto com barra Praticante III, ×0,95 do peso, estimado de 65 kg × 5; 70 kg × 5 → Praticante II`. Barra fixa: `peso do corpo + 5 kg × 8 → …`, and `peso do corpo × 8 → …` when `nextKg` is 0. A lift at Lenda I has no arrow. |
| Lift without level | Unchanged: `needsShortSet` text, or `<name> 25 kg × 10` with the profile missing |
| End | ` Escada: Iniciante, Praticante, Intermediário, Experiente, Avançado, Mestre, Grão-mestre, Lenda, cada um de IV a I.` |

The old "Faltam peso, nascimento ou sexo para ranquear a Força." sentence is removed (Força's PROFILE part says it).
Records are unchanged.

### daruma-web: the Ficha

- **`dtos.ts`** mirrors the contract:
  - `LevelResponse`, `LadderResponse`, `LevelMissing = "PROFILE" | "RULER_SET" | "VO2MAX"`, and
    `SeriesPoint = { position: number; name: string }`.
  - `TierFields` is deleted.
  - `sheetFixture.ts` follows. Its default player is: Vigor 72,4 Experiente III (next Experiente II at 72,5); Força
    Praticante I at position 43.02 (next Intermediário IV) with one lift Supino Praticante III, 65 kg × 5, ratio 0,95, `nextKg` 70,
    next Praticante II; Resistência 42,5 Intermediário IV at position 51.43 (next Intermediário III), `nextVo2max` 43; Sabedoria
    600/365 days Praticante III at position 28.4, `nextPages` 875; a
    series with ≥ 3 months on Vigor.
- **`features/sheet/components/AttributesPanel.tsx`** (new; replaces `AttributeCard.tsx` and `AttributePanels.tsx`):
  - One `Panel` titled "Atributos" holds a `<ul>` of four `AttributeRow`s, in the order Vigor, Força, Resistência,
    Sabedoria.
  - Each row gets its line and its detail from the four detail components.
- **`AttributeRow.tsx`** (new): props `{ title, level?: LevelResponse | null, empty?: { text: string; to?: string },
  children }`.
  - **With a level**, the row is a `button type="button"` with `aria-expanded` and `aria-controls` (the
    `AgendaPanel.DayRow` pattern, `min-h-11`).
    - It is labelled by one `Text` line: `Força · Praticante I · próximo: Intermediário IV`, or
      `Força · Lenda I · topo da escada` at Lenda I (NIV-02 AC3-4).
    - A chevron `Icon` shows the state.
    - The detail (`children`) is rendered only while open. A second tap closes it (NIV-04 AC8).
    - No `Meter` and no percentage on the line (NIV-02 AC5).
  - **Without a level**, it is one non-interactive line `Vigor · <empty.text>`. When `empty.to` is set, the text is a
    react-router `Link` to it (profile).
- **Empty lines** (NIV-07): every empty case replaces the level line, so "Sem nível ainda" is never shown (AC6).

  | Case | Line |
  | ---- | ---- |
  | Vigor `level == null` | `Registre 7 noites para ganhar o primeiro nível (3/7)`, from `nights`/`minNights` |
  | Força `missing = PROFILE` | `Complete o perfil (peso, nascimento, sexo)` → `PATHS.profile` |
  | Força `missing = RULER_SET` | `Faça uma série de até 10 repetições de agachamento livre, supino reto, levantamento terra, desenvolvimento, remada curvada ou barra fixa` |
  | Resistência `missing = PROFILE` | `Complete o perfil (peso, nascimento, sexo)` → `PATHS.profile` |
  | Resistência `missing = VO2MAX` | `Registre um VO2max no Perfil` → `PATHS.profile` |
  | Sabedoria `pagesYear == 0` | Its level line (`Iniciante IV · próximo: Iniciante III`), and `Cada página lida conta` as a secondary line under it (AC5) |

  The Ficha's top panel loses its `profileMissing` notice and `LinkButton`, because the rows carry it.
- **Detail** (children of an open row). Each detail holds, in order:
  1. **`LadderList.tsx`** (new): an `<ol aria-label="Escada">` with the 8 `ladder.tiers` in order, lowest first.
     His tier's item reads `Praticante I` (tier + division), carries `aria-current="step"` and uses the `label`
     variant with the accent token. The others use `secondary` (NIV-04 AC1).
  2. **Why line** (NIV-04 AC2), with `N = min(99, floor(position))`:
     - Força: `Acima de ~N% de quem treina`.
     - Resistência: `Acima de ~N% das pessoas do seu sexo e idade`.
     - Vigor: `Vigor 72,4/100 em 40 noites`.
     - Sabedoria: `600 páginas nos últimos 365 dias · 2 livros terminados`.
  3. **Next step**:
     - **Força**: one `<li>` per lift (NIV-05 AC3-4):
       - With a level: `Supino reto com barra · Praticante III · ×0,95 do peso, estimado de 65 kg × 5`, and a second
         `Text` line `70 kg × 5 → Praticante II`. Barra fixa reads `peso do corpo + 5 kg × 8 → …`, or
         `peso do corpo × 8 → …` at 0. A lift at Lenda I has no second line.
       - `needsShortSet` keeps `… · Faça uma série de até 10 repetições para medir` (spec edge case: mixed lifts).
     - **Resistência**: the existing `VO2max 42,5 ml/kg/min · teste de Cooper, 03/10/2026 · medida antiga`, and
       `VO2max 43 → Intermediário III` (NIV-06 AC5).
     - **Vigor**: `Vigor 72,5 → Experiente II` (AC6).
     - **Sabedoria**: `875 páginas em 365 dias → Praticante II`, then the existing per-area lines under
       `Por área, desde o início` (AC7).
     - At Lenda I, no next line.
  4. **`LadderChart`** (below).
- **`features/sheet/utils/seriesView.ts`** (new, pure, unit-tested) decides what the chart area shows (NIV-08):
  `seriesView(months: string[], points: (SeriesPoint | null)[]): SeriesView`, where `n` = the months with a value.
  - `n = 0` → `{ kind: "none" }`.
  - `n ≥ 2` and every point has the same `name` → `{ kind: "stable", name, since: firstMonth }`. It renders as
    `estável em Praticante II desde nov` (AC3).
  - `n < 3` → `{ kind: "text", points: [{ month, name }] }`. It renders as `nov Praticante II → dez Intermediário IV`
    (AC2), and one point renders as `dez Praticante II`.
  - Else → `{ kind: "chart", columns: [{ slot, height, month, name }] }`:
    - `slot` is the month's index among **all** `months` (12), not among the months with a value.
    - `height` is the position (0-100).
- **`LadderChart.tsx`** (new) renders a `SeriesView`. For `chart`:
  - An `<svg role="img" aria-label="Força nos últimos 12 meses">` with `viewBox="0 0 {months.length} 100"`,
    `preserveAspectRatio="none"`, `shapeRendering="crispEdges"` and class `h-16 w-full`.
  - One horizontal reference `<line>` per tier start > 0, from `ladder.starts`, with a token stroke class
    (`stroke-border`).
  - One `<rect x={slot + 0.15} width={0.7} y={100 − height} height={height}>` per column, so every column has the
    same width whatever the count (AC4). Each rect has `<title>nov: Praticante II</title>`.
  - The first and last month labels sit under it as `caption`s. The y-axis is fixed at 0-100 (AC1).
  - Text, stable and none render a `Text variant="secondary"` line, or nothing.
- **`copy/pt-BR.ts`** `sheet`:
  - Added: `attributesTitle`, `line(title, level, next)`, `topOfLadder`, `ladderLabel`, `why.{forca,resistencia,vigor,
    sabedoria}`, `next(measure, name)`, `empty.{nights,profile,rulerSet,vo2max,firstPage}`, `chart.stable`,
    `chart.text`, `sabedoria.byAreaTitle`.
  - Removed: `noTier`, `tier`, `change30d`, `profileMissing`, `completeProfile`, `forca.overall`.
- **Removed files**: `AttributeCard.tsx` and `AttributePanels.tsx`. `Sparkline`/`trimSeries` stay for Treino.

---

## Data Models

### Rules v6 (`Rules.CURRENT`)

| Change | v5 | v6 |
| ------ | -- | -- |
| `version` | 5 | 6 |
| `attributes.vigorTiers` | 35, 55, 75, 90 | removed (Vigor ranks on the ladder) |
| new `Levels` record, `rules.levels()` | - | see below |

```java
/** The one ladder: tier starts on the 0-100 position, and the rulers that turn each measure into a position. */
public record Levels(
        List<Double> tierStarts,          // 0, 20, 50, 65, 80, 95, 99, 99.5
        List<Double> strengthPercentiles, // 5, 20, 50, 80, 95   (Strength Level: Beginner..Elite)
        double strengthTopFactor,         // 1.5  -> position 100 at 1.5 x the Elite ratio
        List<Double> vo2Percentiles,      // 40, 60, 80, 95      (Cooper columns already in Standards)
        double vo2FloorMlKgMin,           // 15.0 -> position 0
        double vo2TopFactor,              // 1.5  -> position 100 at 1.5 x the 95th-percentile VO2max
        int sabedoriaDays,                // 365
        List<Double> sabedoriaPages) {}   // 0, 250, 1500, 3000, 6000, 12000, 20000, 25000, 36500
```

**The numbers are provisional.** The spec puts formula refinement out of scope, and each number below is one value
in `Rules`, so it can change in a later rules version.

| Number | Value | Why |
| ------ | ----- | --- |
| Tier starts | 0, 20, 50, 65, 80, 95, 99, 99.5 | Spec AC2 (user): Praticante at the top 80 %, Intermediário at the median, Avançado at the top 20 %, Mestre at the top 5 %, Grão-mestre at the top 1 %, Lenda at the top 0.5 % |
| Força 0 anchor | ratio 0 → position 0 | Spec ("ratio 0 = 0") |
| Força percentile points | Beginner…Elite → 5, 20, 50, 80, 95 | Strength Level FAQ (spec Sources) |
| Força top | position 100 at 1.5 × Elite ratio, linear from Elite (95) | Elite is only the 95th percentile of Strength Level's lifters. 1.5 × Elite lands near the best raw lifts by bodyweight: bench M 3.0×, deadlift M 4.5×, squat M 4.1×. Elite (95) is Mestre IV, Grão-mestre (99) starts at 1.4 × Elite and Lenda (99.5) at 1.45 × Elite, so the top two tiers stay near world class instead of a few hundredths above Elite. That is a judgement, not a sourced figure. |
| Resistência floor | 15 ml/kg/min → position 0, for every sex and age | About 15-18 ml/kg/min is commonly cited as the minimum aerobic capacity for independent living. The design takes the low end so no band's floor crosses its 40th point (lowest: F 70+ 25.9). Not verified against a primary source this session. |
| Resistência top | position 100 at 1.5 × the band's 95th value (M 20s: 83.1) | Elite endurance athletes measure about 70-85. The same factor as Força keeps one rule. |
| Sabedoria pages (per 365 days) | 0, 250, 1 500, 3 000, 6 000, 12 000, 20 000, 25 000 at the tier starts; 36 500 at 100 | At about 300 pages a book: Praticante (top 80 %) ≈ 1 book a year (the user's 250); Intermediário (the median) ≈ 5 books; Experiente ≈ 10; Avançado (top 20 %) ≈ 20; Mestre (top 5 %) ≈ 40; Grão-mestre (top 1 %) ≈ 65; Lenda (top 0.5 %) ≈ 80. 100 is 100 pages every day. Survey-style medians of a handful of books a year inform the middle; the ends are judgement, not sourced. |

### Worked values (the checks use these)

- **Força, bench, male, 80 kg, 30 years** (age factor 1). Ruler `[0, .50, .75, 1.25, 1.75, 2.00, 3.00]` →
  `[0, 5, 20, 50, 80, 95, 100]`.
  - 65 kg × 5: estimate 75.83, ratio 0.9479, position 31.875 → **Praticante III**.
    - Next: Praticante II at 35 → ratio 1.0 → estimate 80 → load at 5 reps 68.57 → **70 kg × 5**.
  - The same set 63 days later (9 weeks, 6 past the grace: factor 1 − 0.015 × 6 = 0.91): ratio 0.8626, position
    26.76 → **Praticante IV**. The level falls.
  - At 50 years (factor 1.10): ratio 1.0427, position 37.56 → **Praticante II**.
    - Next: Praticante I at 42.5 → ratio 1.125 → estimate 81.82 → load 70.13 → **72,5 kg × 5**.
  - Ratio 2.5 (200 kg × 1) → position 97.5 → **Mestre II**. Ratio ≥ 3.0 (240 kg × 1) → 100 → **Lenda I**, no next.
- **Força overall**: the bench above (31.875) plus a squat of 110 kg × 5 (estimate 128.33, ratio 1.604, position
  54.17, Intermediário III) → mean 43.02 → **Praticante I**.
- **Barra fixa, male, 80 kg**: 0 kg added × 8 → estimate 101.33, ratio 1.2667, position 28.0 → **Praticante III**.
  - Next: Praticante II at 35 → ratio 1.325 → estimate 106 → total at 8 reps 83.68 → added 3.68 →
    **peso do corpo + 5 kg × 8**.
- **Resistência, male, 30-39 band** `[40.5, 44.0, 48.3, 54.0]`. Ruler `[15, 40.5, 44.0, 48.3, 54.0, 81.0]`.
  - 42.5 → position 51.43 → **Intermediário IV**. Next III at 53.75 → VO2max 42.906 → **43,0**.
  - 25.0 → 15.69 → **Iniciante I**.
  - ≤ 15 → **Iniciante IV**; ≥ 81 → **Lenda I**.
- **Vigor**: 7 nights of 2 points (66.67) → **Experiente IV**, next III at 68.75 → **68,8**. 72.4 → **Experiente III**,
  next Experiente II at 72.5 → **72,5**.
- **Sabedoria**: 600 pages in the last 365 days and 300 pages 400 days ago → `pagesYear` 600 → position 28.4 →
  **Praticante III**. Next II at 35 → **875** pages. 0 pages → **Iniciante IV**, next Iniciante III at 5 → **63**.
- **Ladder** edges: 0 → Iniciante IV; 7.258 → Iniciante III; 20 → Praticante IV; 50 → Intermediário IV; 97.5 →
  Mestre II; 99 → Grão-mestre IV; 99.5 → Lenda IV; 100 → Lenda I. Division widths: Iniciante 5, Praticante 7.5,
  Intermediário/Experiente/Avançado 3.75, Mestre 1, Grão-mestre and Lenda 0.125.

### Golden test

`CharacterEngineGoldenTest` gains entry 6 for each scenario, and the method becomes `goldenValuesUnderRulesV6`. The
summary prints:

- `vigor=<score> <level name>@<position>`
- `forca=<level name>@<position> <lift>:<ratio>:<set>:<level name>@<position>:<nextKg>`
- `resistencia=<vo2> <level name>@<position>:<nextVo2>`
- `sabedoria=<total>/<pagesYear>/<books> <level name>@<position>`

The v3-v5 entries stay as they are. The summary format changes, so old entries are no longer comparable; the test
compares the current version's entry only, as today.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Profile lacks bodyweight, birth date or sex | `forca.missing = PROFILE`. The lifts list their sets without a level, as today | Força row: "Complete o perfil (peso, nascimento, sexo)" linking to Perfil |
| Profile lacks sex or birth date | `resistencia.missing = PROFILE` | The same line on the Resistência row |
| No VO2max | `resistencia.missing = VO2MAX` | "Registre um VO2max no Perfil" |
| Fewer than 7 nights in 90 days | `vigor.level = null` | "Registre 7 noites para ganhar o primeiro nível (N/7)" |
| No lift with a level, profile complete | `forca.missing = RULER_SET` | The six ruler lifts and "até 10 repetições" |
| Some lifts with a level, some needing a short set | The level is the mean over the lifts with a level, and the others keep `needsShortSet` | The detail shows their "até 10 repetições" line |
| A measure above the ruler's last value | The position is capped at 100 | Lenda I, "topo da escada" |
| Lift at Lenda I | `nextKg` empty | No arrow line |
| Barra fixa target needs less than bodyweight | `nextKg` floored at 0 | "peso do corpo × 8 → …" |

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| AC 2 and AC 3 overlap when 2 months share a division | `seriesView` | Ambiguous output | Same division with ≥ 2 points → "estável em X desde <mês>", which names both months' state. Different divisions with < 3 points → text. |
| The Força top factor, the VO2max floor and top, and the pages cut points are judgements, not sourced percentiles | `Rules.Levels` | Levels above Grão-mestre and near Iniciante IV are rough | Marked provisional here. One value each in `Rules`, changed with a version bump (the spec's out-of-scope "refining the formulas"). |
| Strength Level's population is people who log lifts, not everyone | Força why-line | "acima de ~N%" reads as all people | The copy says "de quem treina", and Resistência's says "das pessoas do seu sexo e idade" (spec AC 2). |
| The monthly series adds Sabedoria: a 365-day scan × 12 months | `AttributeEngine.monthlySeries` | A few ms per read | Removing `changes()` saves two Força, two Vigor and two Resistência computations per read. `CharacterPerformanceIT` bounds full-history reads and runs in the phase build. |
| Float noise at a division boundary | `Ladder.level`, the round-ups | Off-by-one division or +0.1 in a next measure | Checks avoid exact boundaries except where the edge case is the subject (`LadderTest` uses exact starts). Round-ups use a 1e-9 tolerance. |
| Removing `change30d` and `profileMissing` drops fields the web reads | `dtos.ts`, `AttributeCard.tsx`, `SheetView.tsx` | Web compile breaks between phases | The backend phase ends with the contract. The web phase's first task that touches `dtos.ts` also rewrites every consumer in the same commit (T5). |
| Tests run one at a time (7.5 GB RAM) | all tasks | OOM if Maven and Vitest overlap | Stated in tasks.md. |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Where levels are decided | Backend: `Ladder`, `Level` and `Ruler` in `character.model`; the response carries names | One source of names for the screen and Claude (success criterion). Rules run where unit tests reach them. |
| The ladder in the response | `ladder: { tiers, starts }` | The detail list and the chart's reference lines read it, and no names are duplicated in TS. |
| Força overall | Mean of the lifts' positions (0-100) | Spec. The next step for the overall is only its name; the actionable measure is per lift. |
| Next load reps | The source set's reps, a fresh set (no detraining), rounded up to 2.5 kg | Spec AC 4. A set done today resets detraining in the forward mapping. |
| Next measure rounding | VO2max and Vigor up to 0.1, pages up to an integer, load up to 2.5 kg | "Reaches" means at least the start. Up, never down. |
| 30-day change | Removed everywhere | Nothing else reads it. In positions it would be a fraction of a division next to the level (AC 5). |
| Resistência missing order | PROFILE before VO2MAX; PROFILE only for sex or birth date | Resistência ranks without a bodyweight, so a ranked Resistência is never hidden behind a missing weight. AC 2's line text is kept as written. |
| Sabedoria in the series | Added (365 days as of each month end) | The same ladder on every attribute (Goals). It costs one more scan. |
| The Ficha chart | New `LadderChart` in `features/sheet` | `Sparkline` keeps serving Treino's kg chart, whose auto-scaled axis is a separate topic. |
| Feature components without stories | `AttributeRow`, `LadderList`, `LadderChart` and the details have no story; `SheetPage.test.tsx` covers them | The daruma-web precedent: `AgendaPanel` and `AttributeCard` live in `features/` without stories. AD-033's story rule covers `src/components/`. |
| Disclosure state | Local `useState` per row, several may be open | The `AgendaPanel` precedent. Nothing persists. |
| Rules version | One bump to v6 | Project pattern: any rule value change bumps the version with a golden entry. |
| Release | `daruma-web` `0.2.0-beta.5` → `0.2.0-beta.6` in its own `chore(release)` commit | CLAUDE.md. |

No project-level decision changes. The design conforms to AD-038 (app layout: `daruma/api`, `daruma/web`), AD-033
(design system: tokens, `Text`, `Icon`; no new `src/components/` primitive) and the committed-contract rule
(`daruma-openapi.json` regenerated with the contract change).
