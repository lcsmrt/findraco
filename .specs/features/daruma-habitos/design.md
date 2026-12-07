# Daruma v1 Design

**Spec**: `.specs/features/daruma-habitos/spec.md`
**Status**: Approved (unattended run, 2026-12-07)

---

## Architecture Overview

v1 stays inside the v0 architecture (AD-031, AD-032): root package `com.lcs.daruma`, schema `daruma` with its own role and Flyway history, `JdbcClient` on the Daruma DataSource, `@DarumaTransactional`, the Daruma MCP server at `/daruma/mcp`, the API chain at `/api/daruma/**` and the PWA in `daruma-web/`. Nothing changes in `auth`, the findraco features or the infrastructure.

What changes is the domain. v0 had one fact kind (a night's fiz/falhei/folga) and one pure engine (XP, level, HP). v1 has several fact kinds, a little configuration, and one pure **character engine** that derives status, conditions, attributes, weeks, folgas, mood and suggestions from all facts on every read. The v0 principles hold: facts are append-only (a correction is a newer fact, a removal is a removal fact), reads never write, the engine is pure and versioned by `Rules.CURRENT`, and every rule a user sees runs in the backend where the tests reach it.

```mermaid
graph TD
    CL[Claude: Daruma MCP tools] --> T[mcp.tool: one DarumaToolSet per area]
    PWA[daruma-web: Início, Ficha, Semana, Treino, forms] --> API[REST /api/daruma]
    T --> S1[sleep / checkin / training / reading / profile services]
    API --> S1
    T --> CS[character.service.CharacterService]
    API --> CS
    S1 --> F[(fact tables: append-only)]
    S1 --> C[(configuration: gyms, routines, books, plans, profile)]
    CS --> L[loads facts + config + v0 legacy nights]
    L --> E[character.model.CharacterEngine - pure, Rules v3]
    E --> R[Home / Sheet / Week / Training responses]
```

### Approaches considered

All three deliver the same scope; A is chosen.

| | A. Fact tables per kind + one pure engine, recompute on read (**chosen**) | B. Generic `facts(kind, jsonb)` table | C. Stored derived status updated on write |
|---|---|---|---|
| Fit with v0 | Same pattern as `night_facts`, same `JdbcClient` mapping | New pattern; jsonb mapping by hand | Breaks "reads never write"/"recompute on a rules bump" (D4) |
| Validation | Column checks and named constraints per kind | All in Java | Same as A |
| Rules change | Bump `Rules.CURRENT`, everything recomputes | Same | Needs a backfill job |
| Cost | ~15 small tables | 1 table, weaker schema | Stale state risk; retroactive records (H48) force recompute anyway |

---

## Code Reuse Analysis

### Existing Components to Leverage

| Component | Location | How to Use |
| --- | --- | --- |
| Player row, lock-or-create, zone resolution | `night/service/PlayerService`, `night/model/PlayerZones`, `night/repository/PlayerRepository` | Every write locks the player `FOR UPDATE` as v0 does; reads of a player with no row return the empty character |
| Time rules | `night/model/NightClock` | Keep `gameToday` (04:00 rollover), `currentNight`, `weekOf`; the v0 window functions (`recordOpen`, `weekClosed`, `folgaOpen`) are no longer used by v1 writes (U5) and are removed with v0's record path |
| Facts repository pattern | `night/repository/NightFactRepository` | Template for every fact repository: insert + select, effective = newest per key |
| v0 nights | `night_facts` | Read-only through `LegacyNightRepository` (renamed from `NightFactRepository`, insert removed) |
| MCP server, tool table, scope filter, runner, narration | `mcp/config/*`, `mcp/service/DarumaToolRunner`, `mcp/tool/DarumaToolSet`, `DarumaNarration` | New `DarumaToolSet` beans per area; the scope filter already reads scopes from the tool table |
| Problem advice and types | `shared/error/DarumaProblemAdvice`, `DarumaProblemType` | New slugs for the new refusals |
| Export and delete | `account/service/DarumaAccountService` | Extended to every new table; delete already cascades from `players` |
| IT base and tokens | `support/AbstractDarumaIT`, `DarumaTokens`, `DarumaProblemMatchers`, `McpClient` | Every new IT |
| Daruma OpenAPI group and snapshot | `findraco/shared/openapi/DarumaOpenApi`, `DarumaOpenApiSnapshotIT` | Regenerate `backend/daruma-openapi.json` in each task that changes the contract |
| PWA client, session, MSW harness, forms | `daruma-web/src/api/clients/darumaApi.ts`, `src/test/*`, `components/form/FormField` | Unchanged; new service hooks and handler factories |
| Sprite generator | `.specs/features/daruma-habitos/assets/sprites/generate.py` | Extended with the states feliz, orgulhoso, descansado; outputs copied to `daruma-web/public/sprites/` |

### Integration Points

| System | Integration Method |
| --- | --- |
| Database | Flyway `db/daruma/V3__habits.sql` adds the v1 tables; V1/V2 untouched; `night_facts` rows untouched |
| Claude | New tools on the existing Daruma MCP server; `registrar_noite` changes its arguments; `remover_folga` is removed |
| ArchUnit | The Daruma feature list in `ArchitectureTest` (`FEATURE_LAYER`, `packagesFollowTheFeatureLayout`, `featuresMeetThroughTheirServicesAndModels`, `sharedDependsOnNoFeature`) becomes `night|sleep|checkin|training|reading|profile|character|account|mcp` (`score` removed) |
| findraco harness ITs | `LogHygieneIT` Daruma case moves from `POST /api/daruma/nights` to `POST /api/daruma/sleep`; `BoundedInputsIT` gains the new requests |

---

## Components

### Package layout (backend)

```
com/lcs/daruma/
  night/      model (Player, PlayerZones, NightClock, LegacyNight), repository (PlayerRepository, LegacyNightRepository), service (PlayerService)
  sleep/      model (SleepFact, SleepTimes), repository, service (SleepService), controller (POST /sleep), request, response, exception
  checkin/    model (CheckinFact, ConditionAnswer), repository, service (CheckinService), controller (POST /checkin), request, response, exception
  training/   model (Exercise, MuscleGroup, Equipment, Gym, Routine, WorkoutSession, WorkoutSet, DayPlan), repository, service (TrainingConfigService, WorkoutService), controller (GET /training), response, exception
  reading/    model (KnowledgeArea, Book, ReadingFact), repository, service (ReadingService), response, exception
  profile/    model (Profile, Sex, Companion, Settings, BodyweightFact, Vo2maxFact, Vo2Source), repository, service (ProfileService, MeasurementService), controller (PUT /profile/companion), request, response, exception
  character/  model (pure engine, below), repository (FolgaUseRepository, RemovalRepository), service (CharacterService, FolgaService, RemovalService), controller (GET /home, /sheet, /week), response, exception
  account/    (extended)
  mcp/        tool (SleepTools, CheckinTools, TrainingTools, ReadingTools, ProfileTools, CharacterTools, RecordTools), narration
  shared/     unchanged
```

`score/` (v0 engine, `CharacterController`, `CharacterResponse`) and the v0 write path (`NightService`, `NightController`, `RecordNightRequest/Response`, `DarumaNightTools`) are removed (U2). Their tests go with them: `ScoreEngineTest`, `ScoreEngineGoldenTest`, `CharacterIT`, `NightRecordIT`, `ScorePerformanceIT`, and the night cases of `DarumaMcpToolsIT` test rules that the spec retires; each is replaced by the v1 test of the behaviour that replaces it.

### Facts and their identity

Every fact table has: `id`, `player_id` (FK cascade), `entry_key`, `recorded_at`, `time_zone`, `schema_version`, `rules_version`, `source` (`mcp`|`pwa`), `idempotency_key` (unique per player when present). The effective fact of a key is the newest row (`recorded_at`, then `id`), unless a newer row in `record_removals` names the same kind and key (spec HAB-10 AC4, edge "removed then corrected").

| Kind | Table | `entry_key` |
| --- | --- | --- |
| night | `sleep_facts` | the night date (`2026-12-06`) |
| checkin | `checkin_facts` | the game day |
| workout | `workout_sessions` (+ `workout_sets`) | `sessao` from Claude, else a server UUID returned in the reply |
| reading | `reading_facts` | a server UUID returned in the reply, or the caller's `chave` |
| weight | `bodyweight_facts` | the day |
| vo2max | `vo2max_facts` | the day |
| folga | `folga_uses` | `<habit>:<day>` |

Repositories expose `effective(playerId)` with one query per kind: `SELECT DISTINCT ON (entry_key) ... ORDER BY entry_key, recorded_at DESC, id DESC`, then drop keys whose newest removal is newer. Inserts only; no `UPDATE` or `DELETE` on fact tables.

### Sleep (`sleep`)

- `SleepTimes.resolve(LocalDate night?, LocalTime slept, LocalTime woke, Instant now, ZoneId zone) → (night, ZonedDateTime sleptAt, ZonedDateTime wokeAt)` (pure, U4): with a night, `sleptAt` = night date at `slept` if `slept ≥ 12:00`, else the next date; without a night, `wokeAt` = latest occurrence of `woke` not after now, `sleptAt` = latest occurrence of `slept` before `wokeAt`, and the night follows from `sleptAt`. `wokeAt` = first occurrence of `woke` after `sleptAt`. Refusals: `wokeAt > now` → `night-not-finished` ("Essa noite ainda não terminou."); duration < 30 min or > 16 h → `invalid-sleep-times`.
- `SleepService.record(PlayerRef, RecordSleepCommand, Instant now)`: lock, idempotency, resolve, insert, then answer `SleepRecordedResponse(night, durationMinutes, points{duration, regularity, timing}, sri?, good, wakeDriftMinutes?, home)` using the engine on the facts after the insert.
- REST `POST /api/daruma/sleep` `{night?, slept: "HH:mm", woke: "HH:mm", wakeFeeling: 1..5, idempotencyKey?}`.

### Check-in (`checkin`)

`CheckinService.record(PlayerRef, {day?, sleepQuality, stress, fatigue, soreness, answers[{condition, muscleGroup?, still}]}, now)`. Day defaults to `gameToday`; future days refused. Each answer becomes a `condition_answers` row. REST `POST /api/daruma/checkin`.

### Training (`training`)

- **Catalog** (`training.model.Exercise`, enum, code + pt-BR name + `MuscleGroup` + `Equipment` + `rulerLift` flag). Muscle groups: PEITO, COSTAS, OMBROS, BICEPS, TRICEPS, QUADRICEPS, POSTERIORES, GLUTEOS, PANTURRILHAS, ABDOMEN. Equipment: BARRA_LIVRE, HALTER, MAQUINA, CABO, PESO_CORPORAL. Starting list (≈30): agachamento livre, supino reto com barra, levantamento terra, desenvolvimento com barra (the four ruler lifts, `BARRA_LIVRE`), remada curvada com barra, supino inclinado com halteres, supino reto com halteres, crucifixo máquina, puxada frontal, remada baixa, remada unilateral com halter, barra fixa, elevação lateral, desenvolvimento com halteres, rosca direta, rosca alternada, tríceps corda, tríceps testa, mergulho, leg press, cadeira extensora, cadeira flexora, mesa flexora, stiff, elevação pélvica, afundo, panturrilha em pé, abdominal supra, prancha. A muscle group counts the sets of exercises whose primary group it is.
- **Configuration** (mutable rows, not facts): `TrainingConfigService.saveGym(name, [{exercise, baseKg}])` (replaces the gym's equipment), `saveRoutine(code, name, [{exercise, targetSets, targetReps}])` (replaces), `planWeek([{day, routineCode?}])` (upsert per day; `null` clears).
- **Sessions**: `WorkoutService.record(PlayerRef, {sessionKey?, day?, gym, routineCode?, minutes, effort, sets[{exercise, addedKg, sets, reps}]}, now)`: gym and exercises validated, base weight snapshotted per set entry, one `workout_sessions` row + its `workout_sets`. A known `sessionKey` makes a new version (HAB-03 AC8).
- REST `GET /api/daruma/training` → routines, the last 20 sessions (sets, load, effort, rendimento), progression per exercise (same gym except ruler lifts; best e1RM per session date).

### Reading (`reading`)

`KnowledgeArea` enum: FILOSOFIA, HISTORIA, CIENCIA, TECNOLOGIA, PSICOLOGIA, ECONOMIA_NEGOCIOS, SAUDE, ARTE, LITERATURA, ESPIRITUALIDADE, POLITICA_SOCIEDADE, OUTRA. `ReadingService.saveBook(...)` (create, or update by id), `record(PlayerRef, {bookId, pages, day?, key?}, now)`.

### Profile and measurements (`profile`)

`ProfileService`: `configure({birthDate?, sex?, companion?})` (upsert `player_profile`), `setTargets({effectiveFrom?, trainingPerWeek?, readingDaysPerWeek?, wake{mon..sun}?})` (a new `player_settings` row copying unspecified fields from the one in force; `effectiveFrom` defaults to the current week's Monday), `setCompanion(cat|dog)` (REST `PUT /api/daruma/profile/companion`). `MeasurementService`: `recordWeight(day?, kg)`, `recordVo2max(day?, value? | cooperDistance?, source)`.

### Character engine (`character.model`, pure)

One entry point, `CharacterEngine.compute(CharacterInput, Rules) → CharacterState`, and small pure collaborators, each with its own unit test class:

| Class | Computes | Spec |
| --- | --- | --- |
| `Rules` | Every number of U6–U18, U21; `version = 3`; `Rules.CURRENT` | HAB-11 AC5 |
| `NightScoring` | Duration, midpoint, timing point, duration point, good night | HAB-01 AC7, AC8, AC11, AC12 |
| `SleepRegularity` | SRI per night on a minute grid over the 7-night window (noon-to-noon days read on a continuous timeline, so a sleep past noon counts in the next day too (U28); a pair counts when both nights are recorded; ≥ 3 pairs) | HAB-01 AC9, AC10 |
| `StatusEngine` | Energia, Fadiga series (daily from the first v1 day of the last 120 days), Estresse, visibility flags, divergence notice, rendimento per session | HAB-05, HAB-02 AC5–AC6 |
| `ConditionEngine` | Dor muscular, Privado de sono, Sobrecarregado, Descansado with origin, effect, end, exit and whether a "still?" question is due | HAB-06, HAB-02 AC3–AC4 |
| `WeekEngine` | Per habit per week: count, target in force, good, folgas used/earned, balance (cap 3), streaks and milestones; Saúde from closed weeks; folga validation | HAB-08, HAB-05 AC6 |
| `AttributeEngine` | Vigor, Força (Epley, ruler lifts, standards, age factor, decay), Resistência (Cooper, ratings, decay), Sabedoria data, tier progress, 30-day change, 12-month series, records | HAB-07 |
| `Companion` | Mood (U20) | HAB-09 AC2–AC3 |
| `Suggestions` | Rule list S1–S6 below | HAB-09 AC9 |

`CharacterInput(today, now, zone, profile?, settingsHistory, sleep, legacyNights, checkins, answers, sessions, readings, books, weights, vo2max, folgaUses, plans)`. Every list holds effective facts only. Time windows: status and conditions read the last 120 days; weeks and Saúde read from the first v1 week; attributes read everything for records and the 12-month series.

Suggestions (Semana), each emitted once when its condition holds, in this order:
- S1 Fadiga ≥ 70 → "Fadiga alta: troque o próximo treino pesado por descanso e priorize o sono."
- S2 Energia < 40 → "Energia baixa: mire 8 h de sono nas próximas noites."
- S3 per active Dor muscular → "Evite treinar <grupo> até <dia>."
- S4 Treino short of target with days left → "Faltam <n> treinos para a meta; dias livres: <dias>."
- S5 Leitura short of target → "Faltam <n> dias de leitura para a meta."
- S6 mean absolute wake drift of the week's nights > 60 min → "Seu despertar variou <n> min em média; regularidade é o que mais pesa no sono."

**Versioning**: `CharacterEngineGoldenTest` keeps fixed inputs with expected outputs keyed by `Rules.CURRENT.version`, as v0's golden test did; a rule change without a version bump fails it.

### Rule constants (Rules v3)

Sleep: duration 7–9 h; midpoint 02:00–04:00; SRI window 7, min pairs 3, threshold 86; good = duration point and ≥ 2 points (U27); valid 30 min–16 h. Energia: need 450 min, k7 = 8/h, older window nights 8–14, threshold 5 h, kOld = 4/h. Fadiga: divisor 15; recovery 0.70 / 0.78 / 0.85 / 0.75; rest bonus 0.05; check-in weight 0.5. Visibility: Fadiga 40 (or reported ≥ 5), Estresse 50. Saúde: start 100, very bad sleep −8 (≥ 4 recorded, ≤ 2 good), second week without workout −6, good week +3. Conditions: Dor (effort ≥ 7, ≥ 4 sets, 2 extra days, extend at soreness ≥ 5), Privado (< 360 min twice, exit 2 good), Sobrecarregado (≥ 70 on 10 of 14, exit 3 days < 50), Descansado (6 of 7, 2 days grace). Rendimento bands 1.0/0.85/0.7, Privado 0.9, Descansado 1.1, cap 1.1. Weeks: Sono 5 good nights; default targets Treino 3, Leitura 5; folga cap 3; milestones 2, 4, 8, 12, 26, 52. Attributes: Vigor 90 days, min 7 nights, tiers 35/55/75/90; Epley reps 1–12; e1RM window 60 days; Força decay 1.5%/week after 3, floor 0.75; age factor +1%/year above 40; Resistência decay 1.5%/week after 2, floor 0.80; Cooper (d − 504.9) / 44.73; stale VO2max after 120 days.

**Strength standards** (bodyweight multiples of e1RM; tiers Iniciante, Novato, Intermediário, Avançado, Elite). Provisional values from Strength Level's published ratio standards; the T4 worker checks them against https://strengthlevel.com and corrects them before the golden set is written (a correction is a value, not a design change):

| Lift | Men | Women |
| --- | --- | --- |
| Agachamento livre | 0.75 / 1.25 / 1.50 / 2.25 / 2.75 | 0.50 / 0.75 / 1.25 / 1.50 / 2.00 |
| Supino reto com barra | 0.50 / 0.75 / 1.25 / 1.75 / 2.00 | 0.25 / 0.50 / 0.75 / 1.00 / 1.50 |
| Levantamento terra | 1.00 / 1.50 / 2.00 / 2.50 / 3.00 | 0.50 / 1.00 / 1.25 / 1.75 / 2.50 |
| Desenvolvimento com barra | 0.40 / 0.55 / 0.80 / 1.05 / 1.35 | 0.20 / 0.35 / 0.50 / 0.75 / 1.00 |

Força overall = mean over lifts with data of the continuous tier position (tier index + fraction to the next threshold). It ranks Força and feeds the chart; the Ficha shows the tier of that position (rounded down) and each lift's ratio to bodyweight, never the bare position (U25).

**VO2max ratings** (Cooper Institute, ml/kg/min; thresholds for Regular (40th) / Bom (60th) / Excelente (80th) / Superior (95th); below Regular = Fraco). From the Cooper Institute table as reprinted by Garmin (spec Sources). 20–29 and 30–39 are given here; the T4 worker copies the other age bands (40–79) from the same page:

| Age | Men | Women |
| --- | --- | --- |
| 20–29 | 41.7 / 45.4 / 51.1 / 55.4 | 36.1 / 39.5 / 43.9 / 49.6 |
| 30–39 | 40.5 / 44.0 / 48.3 / 54.0 | 34.4 / 37.8 / 42.4 / 47.4 |

### Read models (`character.service.CharacterService`, REST and MCP)

`CharacterService` loads the input with one query per kind (effective facts only), runs the engine once and maps the state to the responses. All read endpoints take the `Time-Zone` header as v0 does.

| Endpoint / tool | Response |
| --- | --- |
| `GET /api/daruma/home`, `ver_personagem` | `HomeResponse(rulesVersion, companion{animal, mood}, energia{value?, band, reason}, saude{value}, fadiga?{value}, estresse?{value}, notice?, conditions[{code, name, muscleGroup?, kind BUFF/DEBUFF, origin, effect, endsOn?, exit}], stillQuestions[{condition, muscleGroup, text}], today{night?{night, points, good}, checkin bool, workouts n, pages n}, habits[{habit, done, target, folgas}], achievements[{kind, text, date}])` |
| `GET /api/daruma/sheet`, `ver_ficha` | `SheetResponse(rulesVersion, profile{animal, sex?, age?, bodyweight?}, profileMissing bool, vigor, forca{overall, lifts[{exercise, e1rm, ratio?, tier?, progress?}]}, resistencia{vo2max?, source?, measuredOn?, stale, tier?, progress?}, sabedoria{totalPages, byArea[], booksFinished}, records[], series{vigor[12], forca[12], resistencia[12]})`, each attribute with `tier`, `nextTier`, `progressPercent`, `change30d` |
| `GET /api/daruma/week?start=`, `ver_semana` | `WeekResponse(rulesVersion, start, isSunday, days[7]{date, plannedRoutine?, wakeTarget?, night?{points, good, wakeDriftMinutes?}, legacy?{result}, checkin, workouts, pages, folgas[habit]}, habits[{habit, done, target, good, folgaUsed, folgaEarned}], suggestions[], summary?{weekStart, habits[], saudeChange, milestones[], records[]})` - `summary` is the last closed week, or on Sunday the week ending |
| `GET /api/daruma/training`, `ver_treino` | `TrainingResponse(gyms[], routines[], sessions[], progression[])` |
| `ver_catalogo` | exercises with group and equipment, ruler lifts, areas |

### MCP tools (`mcp.tool`)

| Tool | Scope | Arguments |
| --- | --- | --- |
| `registrar_noite` | write | `dormiu` (HH:mm), `acordou` (HH:mm), `como_acordou` (1–5), `noite?`, `chave?` |
| `registrar_checkin` | write | `qualidade_sono`, `estresse`, `fadiga`, `dor` (1–7), `ainda?` [{`condicao`, `grupo`, `ativa`}], `dia?`, `chave?` |
| `registrar_treino` | write | `academia`, `minutos`, `esforco`, `series` [{`exercicio`, `carga_kg`, `series`, `repeticoes`}], `rotina?`, `dia?`, `sessao?`, `chave?` |
| `registrar_leitura` | write | `livro` (id), `paginas`, `dia?`, `chave?` |
| `registrar_peso` | write | `kg`, `dia?` |
| `registrar_vo2max` | write | `fonte` (laboratorio/relogio/cooper), `valor?` or `distancia_m?`, `dia?` |
| `usar_folga` | write | `habito` (sono/treino/leitura), `dia` |
| `remover_registro` | write | `tipo` (noite/checkin/treino/leitura/peso/vo2max), `chave` |
| `configurar_perfil` | write | `nascimento?`, `sexo?`, `animal?` |
| `configurar_metas` | write | `treinos_semana?`, `dias_leitura_semana?`, `despertar?` {seg..dom: HH:mm or null}, `a_partir_de?` |
| `cadastrar_academia` | write | `nome`, `equipamentos` [{`exercicio`, `peso_base_kg`}] |
| `definir_rotina` | write | `codigo`, `nome`, `exercicios` [{`exercicio`, `series`, `repeticoes`}] |
| `planejar_semana` | write | `dias` [{`dia`, `rotina?`}] |
| `cadastrar_livro` | write | `titulo`, `autor`, `paginas`, `area`, `genero?`, `dificuldade?`, `id?` |
| `ver_personagem`, `ver_ficha`, `ver_semana`, `ver_treino`, `ver_catalogo` | read | `semana?` for `ver_semana` |

Exercise arguments accept the catalog code or its pt-BR name, case- and accent-insensitive. Every write reply carries the structured result and a template `narracao` (`DarumaNarration`, extended per tool).

### Daruma PWA (`daruma-web/`)

- **Look** (H29–H31, U22): `@fontsource/pixelify-sans` for headings and numbers, `@fontsource-variable/nunito` for body; a cozy fantasy palette (warm parchment panels, deep night background, gold accents) as tokens in `index.css`; pixel-style panels (2 px borders, no blur, square corners); no scenery. Fraunces is removed.
- **Companion**: `components/companion/Companion.tsx` renders `/sprites/<animal>-<mood>.svg` at an integer scale (`image-rendering: pixelated`). Sprites: the six approved SVGs plus `feliz`, `orgulhoso`, `descansado` for each animal, produced by `generate.py` (extended in the same style: open eyes and a smile; pride with a small star emote; rest with soft closed eyes and a "z" emote drawn awake-calm, distinct from cansado).
- **Routes**: `/` Início, `/ficha`, `/semana`, `/treino`, `/noite` (form), `/checkin` (form), `/conta`, `/entrar`. Tabs Início / Ficha / Semana; Treino from cards on Início and Ficha; Conta from the header.
- **Features**: `features/home` (HomePage + views), `features/sleep` (NightFormPage), `features/checkin` (CheckinFormPage), `features/sheet` (SheetPage, AttributeCard, AreaChart as a small inline SVG area chart, no library), `features/training` (TrainingPage), `features/week` (WeekPage). `features/character` is removed.
- **Data**: service hooks `useHomeService`, `useSheetService`, `useWeekService`, `useTrainingService`, `useSleepService`, `useCheckinService`, `useProfileService` with MSW handler factories; `dtos.ts` extended by hand from `daruma-openapi.json` (v0 convention). Every value on screen comes from a response (spec HAB-09 AC14).

---

## Data Models

```sql
-- db/daruma/V3__habits.sql (V1, V2 and night_facts untouched)
CREATE TABLE player_profile (
  player_id bigint CONSTRAINT pk_player_profile PRIMARY KEY CONSTRAINT fk_player_profile_player_id REFERENCES players (id) ON DELETE CASCADE,
  birth_date date, sex char(1) CONSTRAINT ck_player_profile_sex CHECK (sex IN ('M','F')),
  companion varchar(8) NOT NULL DEFAULT 'cat' CONSTRAINT ck_player_profile_companion CHECK (companion IN ('cat','dog')),
  updated_at timestamptz NOT NULL);
CREATE TABLE player_settings (id ... PK, player_id FK cascade, effective_from date NOT NULL, recorded_at timestamptz NOT NULL,
  training_per_week smallint NOT NULL CHECK 1..7, reading_days_per_week smallint NOT NULL CHECK 1..7,
  wake_mon time, wake_tue time, wake_wed time, wake_thu time, wake_fri time, wake_sat time, wake_sun time);
-- fact tables: common columns id, player_id (FK cascade, indexed with entry_key, recorded_at), entry_key varchar(64),
-- recorded_at, time_zone, schema_version, rules_version, source CHECK (mcp|pwa), idempotency_key + partial unique index
CREATE TABLE sleep_facts (<common>, night date NOT NULL, slept_at timestamptz NOT NULL, woke_at timestamptz NOT NULL,
  wake_feeling smallint NOT NULL CHECK 1..5, CHECK (woke_at > slept_at));
CREATE TABLE checkin_facts (<common>, day date NOT NULL, sleep_quality, stress, fatigue, soreness smallint NOT NULL CHECK 1..7);
CREATE TABLE condition_answers (id, player_id, day date, condition varchar(32), muscle_group varchar(16), still boolean, recorded_at, time_zone);
CREATE TABLE gyms (id, player_id, name varchar(60), created_at, UNIQUE (player_id, lower(name)) as uk index);
CREATE TABLE gym_equipment (gym_id FK cascade, exercise varchar(48), base_kg numeric(6,2) CHECK >= 0, PK (gym_id, exercise));
CREATE TABLE routines (id, player_id, code varchar(8), name varchar(60), UNIQUE (player_id, code));
CREATE TABLE routine_items (routine_id FK cascade, position smallint, exercise varchar(48), target_sets smallint, target_reps smallint, PK (routine_id, position));
CREATE TABLE day_plans (player_id FK cascade, day date, routine_code varchar(8), PK (player_id, day));
CREATE TABLE workout_sessions (<common>, day date, gym_id FK (no cascade from gyms: gyms are never deleted), routine_code varchar(8),
  minutes smallint CHECK 1..600, effort smallint CHECK 0..10);
CREATE TABLE workout_sets (id, session_id FK cascade, position smallint, exercise varchar(48), base_kg numeric(6,2),
  added_kg numeric(6,2) CHECK 0..500, sets smallint CHECK 1..20, reps smallint CHECK 1..100);
CREATE TABLE books (id, player_id, title varchar(200), author varchar(120), total_pages smallint CHECK 1..5000, area varchar(32),
  genre varchar(60), difficulty smallint CHECK 1..5, created_at, CHECK (genre IS NOT NULL OR difficulty IS NOT NULL));
CREATE TABLE reading_facts (<common>, day date, book_id FK, pages smallint CHECK 1..2000);
CREATE TABLE bodyweight_facts (<common>, day date, kg numeric(5,2) CHECK 30..300);
CREATE TABLE vo2max_facts (<common>, day date, value numeric(4,1) CHECK 10..90, source varchar(8) CHECK (lab|watch|cooper), cooper_distance_m smallint);
CREATE TABLE folga_uses (<common>, habit varchar(8) CHECK (sleep|training|reading), day date);
CREATE TABLE record_removals (id, player_id, kind varchar(16), entry_key varchar(64), recorded_at, time_zone, source, idempotency_key);
```

Exact DDL follows v0's conventions (named `pk_`, `fk_`, `ck_`, `uk_`, `idx_` constraints, indexed foreign keys) and is checked by `DarumaMigrationsIT`. Every table hangs from `players` through `ON DELETE CASCADE` (directly or through its parent), so v0's delete stays one statement.

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| --- | --- | --- |
| Rule refusals (night not finished, invalid times, future day, unknown gym, exercise or book, folga refusals) | `XxxExceptions` → 422 `urn:daruma:problem:<slug>` via `DarumaProblemAdvice`; MCP runner returns the Portuguese message as an error result | Claude reads the message; PWA maps slug → copy |
| Out-of-range input | Request validation → 422 with `field` | Form shows the field error |
| Idempotent retry | 200 with the stored result | Same answer |
| Missing profile for a ruler | Not an error: response carries `profileMissing` and no tier | "Complete o perfil (peso, nascimento, sexo)" |
| API unreachable from a PWA form | No response | "Sem conexão — nada foi registrado.", inputs kept |

---

## Testing Strategy (mapped to the spec)

| Criteria | Test |
| --- | --- |
| HAB-01 AC2–AC4 (resolution, refusals) | `SleepTimesTest` (unit) |
| HAB-01 AC7–AC12 | `NightScoringTest`, `SleepRegularityTest` (unit) |
| HAB-01 AC1, AC5, AC6, AC13, AC14, AC15 | `SleepRecordIT` |
| HAB-02 | `CheckinRecordIT`; `StatusEngineTest`; `ConditionEngineTest` |
| HAB-03 | `TrainingConfigIT`, `WorkoutRecordIT`; `AttributeEngineTest` for progression rules |
| HAB-04 | `ReadingRecordIT`; `WeekEngineTest` for reading days |
| HAB-05 | `StatusEngineTest`, `WeekEngineTest` (Saúde), `HomeIT` (visibility) |
| HAB-06 | `ConditionEngineTest` |
| HAB-07 | `AttributeEngineTest`, `MeasurementIT` (VO2max), `SheetIT` (profile missing) |
| HAB-08 | `WeekEngineTest`, `FolgaIT` |
| HAB-09 | daruma-web flow tests per page (`HomePage`, `NightFormPage`, `CheckinFormPage`, `SheetPage`, `TrainingPage`, `WeekPage`), `CompanionTest` for the sprite path; visual look by walk |
| HAB-10 | `DarumaMcpToolsIT` (tool list, narration, removal, catalog), `DarumaToolScopeIT`, `ReadRoutesAuthIT` (read routes) |
| HAB-11 | `LegacyNightsMigrationIT`, `DarumaAccountIT`, `CharacterEngineGoldenTest`, `ArchitectureTest`, `CharacterPerformanceIT`, `LogHygieneIT` |

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| --- | --- | --- | --- |
| R1. The engine recomputes everything on every read; ten years of sets and the 12-month series could exceed the budget | `character.model` | Slow Início/Ficha | Linear passes; status reads 120 days; series reuse one sorted pass; `CharacterPerformanceIT` (U23) guards it |
| R2. SRI on a minute grid is 10 080 cells per night | `SleepRegularity` | CPU on long histories | Computed only for nights the response needs (last 120 days) and via interval overlap equal to the grid; the unit test compares both on fixtures |
| R3. Strength standards and the VO2max table are typed from secondary sources | `Rules` | Wrong tier | Worker verifies against the cited pages; values live in `Rules`, a correction is a version bump (D4) |
| R4. Removing v0's engine deletes its tests | `score`, `night` | Coverage loss reads like test deletion | Retired by spec decision U2; each removed test is replaced by the v1 test of the behaviour that replaces it, listed in the task |
| R5. `registrar_noite` changes its arguments under a connected Claude | MCP | Claude calls the old shape once | Tool description and schema change together; an old-shape call fails with a field error naming `dormiu`/`acordou` |
| R6. Retroactive records change closed weeks, folgas and Saúde | `WeekEngine` | A folga balance can drop after a correction; a spent folga could exceed the balance | Balance recomputed from facts; `usar_folga` validates at write; the engine counts a folga use only while the balance at its week's start funds it, and Semana marks an unfunded one "folga sem saldo" instead of counting it |
| R7. Fontsource package names | `daruma-web/package.json` | Install fails | Verify `@fontsource/pixelify-sans` and `@fontsource-variable/nunito` at install; fallback `@fontsource/silkscreen` for the pixel face, recorded in the task |
| R8. Fifteen new tables in one migration | `V3__habits.sql` | A failed migration stops findraco too (AD-031 shared fate) | `DarumaMigrationsIT` and `LegacyNightsMigrationIT` run it on Testcontainers in CI before deploy |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| --- | --- | --- |
| Removal of a fact | A `record_removals` row, never a `DELETE` | Facts stay append-only (v0 foundation); a correction after a removal is simply newer |
| Session corrections | New session version under the same `entry_key`, with its own set rows | Keeps sets immutable and the history of a session |
| Base weight | Snapshotted on each set entry | A gym's base change never rewrites progression (U24) |
| Targets | Versioned rows by `effective_from` | Changing N never rewrites past weeks (HAB-08 AC8) |
| Scaled gains | Shown as rendimento, never applied to measured attributes | H49 "o app não pode mentir" (U14) |
| Chart | Inline SVG area chart | One chart type; no chart library for twelve points |

No new project-level decision (AD) is needed: v1 conforms to AD-031 and AD-032 and to v0's facts-and-rules approach.
