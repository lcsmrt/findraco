# Daruma v1 Tasks

**Approved**: 2026-12-07 - user: "Quero que crie as specs, design, tasks e execute tudo até o fim. Não quero decidir nada."

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-habitos/spec.md` (approved 2026-12-07, unattended run)
**Design**: `.specs/features/daruma-habitos/design.md`
**Status**: Approved
**Build**: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; pnpm --filter daruma-web run lint; pnpm --filter daruma-web run build
**Run daruma**: cd daruma-web && pnpm exec vitest run --reporter=verbose

Backend proofs are lone Maven commands selecting one test method in the exact `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and groups them into one build; surefire and failsafe fail when the filter selects nothing. Test class and method names, and the daruma-web `describe`/`it` texts, are the ones the Checks name: a worker that renames one updates its check in the same commit.

Unattended run (user, 2026-12-07): no stop for approval between batches; every gray area found during Execute is decided by the orchestrator in favour of the spec and `context.md`, and written under Handoff `**Settled mid-build:**` as "taken on the user's behalf". Push only to the feature branch, never `main`.

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills (closed tables), `daruma-v0/tasks.md` (Daruma's own matrix: pt-BR only, no Storybook, D15). Lean testing (user preference): test only behaviour that would really break; no trivial or duplicated tests.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`, `sleep.model.SleepTimes`, `training.model` catalog) | unit (`*Test`, no Spring, fixed instants) | 1:1 to the spec criteria the Checks assign; the rule values of `Rules` v3 in one golden set | `backend/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma endpoints, MCP tools, persistence | integration (`*IT`, extends `AbstractDarumaIT`, Testcontainers) | One IT per rule or refusal the Checks assign, asserting status, `urn:daruma:problem:<slug>` and the rows in schema `daruma` | `backend/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migrations | integration | V3 naming conventions; v0 rows survive | `DarumaMigrationsIT`, `LegacyNightsMigrationIT` | same as above |
| Product boundary | ArchUnit | Existing rules over the new feature list | `ArchitectureTest` | `./mvnw -B -q test -Dtest=ArchitectureTest` |
| findraco harness lists (`LogHygieneIT`, `BoundedInputsIT`, `DarumaOpenApiSnapshotIT`) | integration (existing) | Updated in the task that adds the route or request; never weakened | existing files | `./mvnw -B -q verify -Dit.test=<Class> -Dsurefire.skip=true` |
| daruma-web service hooks | unit through MSW | One test per endpoint or mutation: method, URL, body | `daruma-web/src/api/services/*.test.ts` | Run daruma |
| daruma-web business rules in `utils/` | unit | Each branch | `daruma-web/src/**/utils/*.test.ts` | Run daruma |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only, no `vi.mock` of our modules) | The page's decisions the Checks assign | `daruma-web/src/**/*Page.test.tsx`, `AppNav.test.tsx` | Run daruma |
| daruma-web presentational components | none (no Storybook, D15) | - | - | - |
| Sprites, fonts, tokens, copy, release bump | none | build gate; look judged by the walk | - | Build |

## Gate Check Commands

> Gate policy (user): per task only the tests of the files it touched (quick); the whole suite once, at the end of each phase (build).

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma-web && pnpm exec vitest related --run <changed files>` |
| Full | n/a - folded into Build at phase end | - |
| Build | Last task of each phase | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` (Phases 1-4); `cd daruma-web && pnpm lint && pnpm build && pnpm test` (Phase 5) |

---

## Execution Plan

Phases are ordered and run sequentially - each phase completes before the next begins, and tasks within a phase execute in order.

**Batches** (one worker per batch, whole phases, run in sequence):

| Batch | Phases | Tasks | Suggested model | Why |
| ----- | ------ | ----- | --------------- | --- |
| B1 | 1-2 | T1-T8 | Sonnet | Schema, catalogs and the pure character engine: the core rules, all unit-tested |
| B2 | 3 | T9-T14 | Sonnet | Write paths per habit on v0's settled patterns (lock, idempotency, facts, tools) |
| B3 | 4 | T15-T20 | Sonnet | Read models, folga and removal, export and performance |
| B4 | 5 | T21-T28 | Sonnet | The PWA: look, companion and six screens on v0's front patterns |
| Verifier | - | after T28 | Opus | Author ≠ verifier |

Model rule (user, 2026-12-03): workers on Sonnet; Opus only for the Verifier or a batch that turns out ambiguous.

### Phase 1: Foundation

```
T1 → T2
```

### Phase 2: Character engine (pure)

```
T3 → T4 → T5 → T6 → T7 → T8
```

### Phase 3: Recording

```
T9 → T10 → T11 → T12 → T13 → T14
```

### Phase 4: Read models and Claude

```
T15 → T16 → T17 → T18 → T19 → T20
```

### Phase 5: PWA

```
T21 → T22 → T23 → T24 → T25 → T26 → T27 → T28
```

---

## Task Breakdown

### T1: V3 migration for the v1 tables

**What**: `db/daruma/V3__habits.sql` with every table of design "Data Models" (named constraints, indexed foreign keys, cascade from `players`, the common fact columns and the partial unique idempotency index per fact table); V1, V2 and `night_facts` untouched. `LegacyNightsMigrationIT` migrates a fresh `daruma` schema to V2 with Flyway's `target`, inserts v0 nights (fiz, falhei, folga, removida), migrates to the latest version and compares every column of every row. `AbstractDarumaIT` truncation covers the new tables.
**Where**: `backend/src/main/resources/db/daruma/V3__habits.sql`
**Depends on**: None
**Reuses**: `V1__create_daruma_schema.sql` conventions, `DarumaMigrationsIT`, `DarumaMigrations`
**Requirement**: HAB-11 (AC1)

**Done when**:

- [x] `LegacyNightsMigrationIT#v0NightsSurviveV3Unchanged` green (C89)
- [x] `DarumaMigrationsIT` green on the new tables
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): add the v1 habit tables`

---

### T2: Exercise and knowledge-area catalogs, feature list

**What**: `training.model.Exercise` (enum per design "Training": code, pt-BR name, `MuscleGroup`, `Equipment`, `rulerLift`), `MuscleGroup`, `Equipment`, a `fromName` lookup that accepts code or pt-BR name ignoring case and accents; `reading.model.KnowledgeArea` with pt-BR labels. `ArchitectureTest`'s Daruma feature list becomes `night|score|sleep|checkin|training|reading|profile|character|account|mcp` (`score` leaves in T15). `ExerciseCatalogTest`: exactly the four ruler lifts are `rulerLift` and `BARRA_LIVRE`; `fromName("Supino reto com barra")` and `fromName("SUPINO RETO COM BARRA")` resolve; an unknown name resolves to empty.
**Where**: `backend/src/main/java/com/lcs/daruma/training/model/Exercise.java`
**Depends on**: T1
**Reuses**: v0's `Habit`-as-code approach
**Requirement**: HAB-03 (AC3, catalog), HAB-07 (AC3, ruler lifts), HAB-11 (AC6)

**Done when**:

- [x] `ExerciseCatalogTest` green; `ArchitectureTest` green (C94)
- [x] Gate: phase 1 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma): add the exercise and knowledge-area catalogs`

---

### T3: Rules v3, night scoring and the Sleep Regularity Index

**What**: `character.model.Rules` (record with every constant of design "Rule constants", `version = 3`, `Rules.CURRENT`; the strength and VO2max tables are filled in T6); `NightScoring` (duration, midpoint in the fact's zone, duration point 7–9 h inclusive, timing point 02:00–04:00 inclusive, good at ≥ 2 points); `SleepRegularity` (SRI per night over the 7 nights ending at it, noon-to-noon minute grid, pairs of consecutive recorded nights, ≥ 3 pairs, point at ≥ 86; computed by interval overlap, equal to the grid on the test fixtures, R2).
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/SleepRegularity.java`
**Depends on**: Phase 1 complete
**Reuses**: `NightClock` (zone handling)
**Requirement**: HAB-01 (AC7-AC11), HAB-11 (AC5)

**Done when**:

- [x] `NightScoringTest`: C7, C8, C11 (boundaries 6:59/7:00/9:00/9:01 and 01:59/02:00/04:00/04:01)
- [x] `SleepRegularityTest`: C9 (identical nights → 100; a fixture with a known SRI from the formula; 85.9 vs 86), C10; grid and interval results equal on every fixture
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): score nights on duration, timing and regularity`

---

### T4: Status engine

**What**: `character.model.StatusEngine` per design: Energia (7-night debt, older large debt, "sem dados"), Fadiga daily series (recovery factors, rest-day bonus, load / 15, check-in average before the day's sessions), session load = effort × minutes, Estresse (last 3 game days), visibility flags (Fadiga ≥ 40 or reported ≥ 5; Estresse ≥ 50), divergence notice, rendimento per session (bands, Privado de sono and Descansado taken as inputs from T5's flags, cap 110%). Check-ins never enter Energia.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/StatusEngine.java`
**Depends on**: T3
**Reuses**: `NightScoring`
**Requirement**: HAB-05 (AC1-AC5, AC8, AC9), HAB-02 (AC5, AC6), HAB-03 (AC6)

**Done when**:

- [x] `StatusEngineTest`: C19, C20, C26, C35, C36, C37, C38, C39, C42, C43 (the spec's Energia example 16 → 28 is one case)
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): compute energia, fadiga and estresse`

---

### T5: Condition engine

**What**: `character.model.ConditionEngine` per U12/U13: Dor muscular per muscle group (effort ≥ 7, ≥ 4 sets of the group's exercises, through day +2, extended by soreness ≥ 5 on its last day, ended by a "não" answer), Privado de sono, Sobrecarregado (from T4's Fadiga series), Descansado (2-day grace); each `Condition(code, name, muscleGroup?, kind, origin, effect, endsOn?, exit)` with the pt-BR texts of spec and design; `stillQuestions(day)` lists body conditions without an answer that day.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/ConditionEngine.java`
**Depends on**: T4
**Reuses**: `Exercise.muscleGroup`, `StatusEngine` Fadiga series, `NightScoring`
**Requirement**: HAB-06 (AC1-AC6), HAB-02 (AC3, AC4)

**Done when**:

- [x] `ConditionEngineTest`: C17, C18, C44, C45, C46, C47, C48, C49
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): derive conditions with their exits`

---

### T6: Attribute engine

**What**: `character.model.AttributeEngine` per design: Vigor (90 days, ≥ 7 nights, tiers), Epley (1–12 reps, total load = base + added), Força (ruler lifts only, 60-day best else last, detraining to 75%, ratio to the latest bodyweight, standards by sex, +1%/year above 40, continuous overall), Resistência (latest VO2max, decay to 80% after 2 weeks without a session, Cooper ratings by age band and sex, stale after 120 days), Sabedoria (pages, pages per area, books finished), tier progress and 30-day change, personal records (best e1RM per exercise, per gym for non-ruler; longest good-night run; most pages in a day) with dates, 12 month-end values per attribute, progression per exercise (same gym except ruler lifts). Before writing the tables into `Rules`, check the strength standards against https://strengthlevel.com and copy the Cooper Institute bands 40–79 from the page in spec Sources; note any correction in the commit body (R3).
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/AttributeEngine.java`
**Depends on**: T5
**Reuses**: `NightScoring`, `Exercise`, `Rules`
**Requirement**: HAB-07 (AC1-AC3, AC6-AC11), HAB-03 (AC7, AC9)

**Done when**:

- [x] `AttributeEngineTest`: C27, C29, C50, C51, C52, C55, C56, C57, C58, C59, C60 (the spec's supino example: 70 kg e1RM, ratio 0.875, Novato, 25% to Intermediário is one case)
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): rank attributes against external rulers`

---

### T7: Week engine, folgas and Saúde

**What**: `character.model.WeekEngine`: per habit per ISO week the count (Sono good nights + funded Sono folgas; Treino sessions + folgas; Leitura days with ≥ 1 page + folgas), the target in force on the week's Monday (settings history, defaults 3 and 5), good, folgas earned (good without a folga used), balance per habit capped at 3 and funded uses (R6), good-week streaks and milestones (2, 4, 8, 12, 26, 52); Saúde from the first v1 week over closed weeks (U11); `folgaRefusal(habit, day, today)` returning none or the refusal of HAB-08 AC4.
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/WeekEngine.java`
**Depends on**: T6
**Reuses**: `NightClock.weekOf`, `NightScoring`
**Requirement**: HAB-08 (AC1, AC2, AC5, AC7, AC8), HAB-05 (AC6), HAB-04 (AC4)

**Done when**:

- [x] `WeekEngineTest`: C34, C40, C62, C63, C66, C68, C69
- [x] Gate check passes

**Tests**: unit
**Gate**: quick

**Commit**: `feat(daruma): judge weeks, earn folgas and move saude`

---

### T8: Character engine, companion mood, suggestions and the golden set

**What**: `CharacterInput`, `CharacterState`, `CharacterEngine.compute(input, rules)` composing T3–T7 (legacy v0 nights carried only for display, never scored; a v1 night of the same date hides its legacy one), `Companion.mood` (U20, achievements of the last 2 days), `Suggestions` S1–S6 in order. `CharacterEngineGoldenTest` with fixed inputs keyed by `Rules.CURRENT.version` (a rule change without a bump fails it).
**Where**: `backend/src/main/java/com/lcs/daruma/character/model/CharacterEngine.java`
**Depends on**: T7
**Reuses**: T3–T7
**Requirement**: HAB-01 (AC12), HAB-07 (AC12), HAB-08 (AC6), HAB-09 (AC2, AC3, AC9 server rules), HAB-11 (AC2, AC5)

**Done when**:

- [x] `CharacterEngineTest`: C12, C61, C67, C90, plus one test per mood and per suggestion rule
- [x] `CharacterEngineGoldenTest#rulesVersionThreeGoldenSet` (C93)
- [x] Gate: phase 2 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: unit
**Gate**: build

**Commit**: `feat(daruma): compose the character engine`

---

### T9: Profile, targets and measurements

**What**: `profile` feature: `ProfileService.configure`, `setTargets` (versioned `player_settings` row, unspecified fields copied, default effective Monday of the current week), `setCompanion`; `MeasurementService.recordWeight`, `recordVo2max` (Cooper distance converted, source stored); repositories with effective-fact queries honouring `record_removals` (design "Facts and their identity"); REST `PUT /api/daruma/profile/companion`; MCP `ProfileTools`: `configurar_perfil`, `configurar_metas`, `registrar_peso`, `registrar_vo2max` with template narrations. `daruma-openapi.json` regenerated; `BoundedInputsIT` gains the requests.
**Where**: `backend/src/main/java/com/lcs/daruma/profile/service/ProfileService.java`
**Depends on**: Phase 2 complete
**Reuses**: `PlayerService.lockOrCreate`, `DarumaToolRunner`, `DarumaNarration`, `NightFactRepository` query pattern
**Requirement**: HAB-07 (AC5), HAB-08 (AC8 storage), HAB-09 (AC4 server side)

**Done when**:

- [x] `MeasurementIT#vo2maxStoredWithSourceAndCooperConverted` (C54)
- [x] `ProfileIT`: targets stored as a new row from the given date; companion saved
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): store the profile, targets and measurements`

---

### T10: Record a night (v1)

**What**: `sleep` feature: `SleepTimes.resolve` (U4, refusals `night-not-finished`, `invalid-sleep-times`), `SleepService.record` (lock, idempotency, insert, answer `SleepRecordedResponse` with points, SRI, good and wake drift against the settings in force), `POST /api/daruma/sleep`, `registrar_noite` with the v1 arguments in `SleepTools`. Removes v0's write path: `NightService`, `NightController`, `RecordNightRequest`/`RecordNightResponse`, `DarumaNightTools` (`registrar_noite` v0 and `remover_folga`), `McpRecordNightResponse`, and the tests of those retired rules (`NightRecordIT`; the night cases of `DarumaMcpToolsIT`), replaced by `SleepRecordIT` (U2, R4). `DarumaToolScopeIT` and `LogHygieneIT#darumaRecordLogsNoFactContent` move to `registrar_noite` v1 / `POST /api/daruma/sleep`. `daruma-openapi.json` regenerated; `BoundedInputsIT` updated.
**Where**: `backend/src/main/java/com/lcs/daruma/sleep/service/SleepService.java`
**Depends on**: T9
**Reuses**: `NightClock`, `NightScoring`, `SleepRegularity`, `PlayerService`
**Requirement**: HAB-01 (AC1-AC6, AC13, AC14), HAB-10 (AC3), HAB-11 (AC8), edge "timezone"

**Done when**:

- [x] `SleepTimesTest#withoutNightTakesLatestFinishedPairAndNoonSplitsNights` (C2)
- [x] `SleepRecordIT`: C1, C3, C4, C5, C6, C13, C14, C98
- [x] `DarumaToolScopeIT` (C86) and `LogHygieneIT#darumaRecordLogsNoFactContent` (C96) green on the v1 tool and route
- [x] Gate check passes

**Tests**: unit, integration
**Gate**: quick

**Commit**: `feat(daruma): record nights with times`

---

### T11: Check-in

**What**: `checkin` feature: `CheckinService.record` (game day default, future refused, ratings 1–7, answers stored in `condition_answers`), `POST /api/daruma/checkin`, `registrar_checkin` in `CheckinTools`. `daruma-openapi.json` regenerated; `BoundedInputsIT` updated.
**Where**: `backend/src/main/java/com/lcs/daruma/checkin/service/CheckinService.java`
**Depends on**: T10
**Reuses**: T10's write pattern
**Requirement**: HAB-02 (AC1, AC2)

**Done when**:

- [x] `CheckinRecordIT`: C15, C16
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): record the morning check-in`

---

### T12: Gyms, routines and the week plan

**What**: `TrainingConfigService.saveGym` (replaces its equipment), `saveRoutine` (replaces the same code), `planWeek` (upsert per day, `null` clears); exercise names through `Exercise.fromName`, unknown → `exercise-not-in-catalog` "Exercício fora do catálogo: <nome>."; MCP `cadastrar_academia`, `definir_rotina`, `planejar_semana` in `TrainingTools`.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/TrainingConfigService.java`
**Depends on**: T11
**Reuses**: `Exercise`, `DarumaToolRunner`
**Requirement**: HAB-03 (AC1-AC3, AC10)

**Done when**:

- [x] `TrainingConfigIT`: C21, C22, C23, C30
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): configure gyms, routines and the week plan`

---

### T13: Record a workout

**What**: `WorkoutService.record` (gym by name, `gym-not-found` "Academia não cadastrada: <nome>."; exercises from the catalog; base weight snapshotted per set entry, 0 when the gym has none; session key from `sessao` or a new UUID returned; a known key inserts a new version); `registrar_treino` in `TrainingTools`.
**Where**: `backend/src/main/java/com/lcs/daruma/training/service/WorkoutService.java`
**Depends on**: T12
**Reuses**: T12's catalog lookup, T10's write pattern
**Requirement**: HAB-03 (AC4, AC5, AC8), edge "unknown gym"

**Done when**:

- [x] `WorkoutRecordIT`: C24, C25, C28, C100
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): record workouts with the gym's weights`

---

### T14: Books and reading

**What**: `reading` feature: `ReadingService.saveBook` (create or update by id; genre or difficulty required; area from `KnowledgeArea`), `record` (book must exist: `book-not-found` "Livro não cadastrado."; pages ≥ 1; game day default; entry key returned); `cadastrar_livro`, `registrar_leitura` in `ReadingTools`.
**Where**: `backend/src/main/java/com/lcs/daruma/reading/service/ReadingService.java`
**Depends on**: T13
**Reuses**: T10's write pattern
**Requirement**: HAB-04 (AC1-AC3), edge "unknown book"

**Done when**:

- [x] `ReadingRecordIT`: C31, C32, C33, C101
- [x] Gate: phase 3 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): record books and pages read`

---

### T15: Character service and Início

**What**: `CharacterService` loads `CharacterInput` (one effective-facts query per kind, legacy nights through `LegacyNightRepository`, renamed from `NightFactRepository` with its insert removed), runs the engine and maps `HomeResponse` (design "Read models"); `GET /api/daruma/home`; `ver_personagem` returns it with a template narration (status, conditions with exits, still questions, habits). Removes the v0 `score` package (`CharacterController`, `CharacterResponse`, `ScoreEngine`, `ScoreService`, `ScoreCalculator`, v0 `Rules`) and its tests (`CharacterIT`, `ScoreEngineTest`, `ScoreEngineGoldenTest`, `ScorePerformanceIT`), retired by U2 and replaced by `HomeIT`, `CharacterEngineTest` and `CharacterEngineGoldenTest`; `ArchitectureTest` drops `score` from the feature list. `daruma-openapi.json` regenerated.
**Where**: `backend/src/main/java/com/lcs/daruma/character/service/CharacterService.java`
**Depends on**: Phase 3 complete
**Reuses**: `CharacterEngine`, `PlayerZones.resolve`, every repository of Phase 3
**Requirement**: HAB-05 (AC7), HAB-09 (AC2 server side), HAB-10 (AC1 `ver_personagem`), HAB-11 (AC5), edge "no record"

**Done when**:

- [x] `HomeIT`: C41, C99
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): serve the character's home`

---

### T16: Ficha

**What**: `GET /api/daruma/sheet` → `SheetResponse` (attributes with tier, next tier, progress, 30-day change, records, 12-month series, Sabedoria data, `profileMissing`); `ver_ficha` with a template narration.
**Where**: `backend/src/main/java/com/lcs/daruma/character/controller/SheetController.java`
**Depends on**: T15
**Reuses**: `CharacterService`
**Requirement**: HAB-07 (AC4), HAB-09 (AC7 server side)

**Done when**:

- [x] `SheetIT#missingProfileShowsE1rmWithoutTier` (C53) and one happy-path response test
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): serve the character sheet`

---

### T17: Semana

**What**: `GET /api/daruma/week?start=` → `WeekResponse` (seven days with plan, wake target, night, legacy result, check-in, workouts, pages, folgas; habits; suggestions; summary of the last closed week, or on Sunday of the week ending, with `isSunday`); `ver_semana` with a template narration.
**Where**: `backend/src/main/java/com/lcs/daruma/character/controller/WeekController.java`
**Depends on**: T16
**Reuses**: `CharacterService`
**Requirement**: HAB-09 (AC9-AC11 server side), HAB-11 (AC2 display), edge "v1 wins over legacy"

**Done when**:

- [x] `WeekIT`: C79 (server half), C80, C97
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): serve the week with agenda and summary`

---

### T18: Treino read model and the catalog

**What**: `GET /api/daruma/training` → `TrainingResponse` (gyms with base weights, routines, last 20 sessions with load, effort, rendimento and sets, progression per exercise); `ver_treino` and `ver_catalogo` (exercises with group and equipment, ruler lifts, areas).
**Where**: `backend/src/main/java/com/lcs/daruma/training/controller/TrainingController.java`
**Depends on**: T17
**Reuses**: `CharacterService` (rendimento), `TrainingConfigService`, `Exercise`, `KnowledgeArea`
**Requirement**: HAB-09 (AC8 server side), HAB-10 (AC5), HAB-11 (AC5)

**Done when**:

- [x] `TrainingReadIT`: one response test (sessions carry rendimento; progression keeps gyms apart)
- [x] `CharacterReadsIT#responsesCarryRulesVersionThree` over `/home`, `/sheet`, `/week` and `/training` (C93)
- [x] `DarumaMcpToolsIT#catalogListsExercisesGroupsRulerLiftsAndAreas` (C88)
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): serve the training sheet and the catalog`

---

### T19: Folga use and record removal

**What**: `FolgaService.use(PlayerRef, habit, day, now)` (refusals from `WeekEngine.folgaRefusal` as `folga-unavailable`, `folga-out-of-window`, `day-already-counts`, player locked) and `usar_folga`; `RemovalService.remove(kind, key)` (a `record_removals` row; unknown key → 404-style refusal "Registro não encontrado.") and `remover_registro`. `DarumaMcpToolsIT` gains the tool-list and narration tests.
**Where**: `backend/src/main/java/com/lcs/daruma/character/service/FolgaService.java`
**Depends on**: T18
**Reuses**: `WeekEngine`, `PlayerService`
**Requirement**: HAB-08 (AC3, AC4), HAB-10 (AC1, AC2, AC4), edge "removed then corrected"

**Done when**:

- [x] `FolgaIT`: C64, C65
- [x] `DarumaMcpToolsIT`: C84, C85, C87, C102
- [x] Gate check passes

**Tests**: integration
**Gate**: quick

**Commit**: `feat(daruma): spend folgas and remove records`

---

### T20: Export, delete and performance

**What**: `DarumaAccountService` export carries every v1 fact and configuration row (and v0 nights) with rules version and zone per fact; delete covered by the cascade, asserted on every new table. `CharacterPerformanceIT` seeds ten years (3,650 nights and check-ins, 1,500 sessions with 8 set entries, 2,500 readings) and asserts p95 < 300 ms over 50 calls for `/home` and `/sheet` (U23, R1).
**Where**: `backend/src/main/java/com/lcs/daruma/account/service/DarumaAccountService.java`
**Depends on**: T19
**Reuses**: v0 `DarumaAccountIT`, v0 `ScorePerformanceIT` seeding approach
**Requirement**: HAB-11 (AC3, AC4, AC7)

**Done when**:

- [x] `DarumaAccountIT`: C91, C92
- [x] `CharacterPerformanceIT#tenYearsAnswerUnder300msAtP95` (C95)
- [x] Gate: phase 4 build - `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify` green

**Tests**: integration
**Gate**: build

**Commit**: `feat(daruma): export v1 data and guard the read budget`

---

### T21: Pixel look, companion sprites and tabs

**What**: Extend `.specs/features/daruma-habitos/assets/sprites/generate.py` with `feliz`, `orgulhoso`, `descansado` for cat and dog in the approved style (design "Daruma PWA"); write the twelve SVGs to `daruma-web/public/sprites/<animal>-<mood>.svg`. Fonts `@fontsource/pixelify-sans` (titles, numbers) and `@fontsource-variable/nunito` (body) replace Fraunces (R7 fallback recorded if needed); cozy fantasy tokens and pixel panel styles in `index.css`; `Heading`/`Text` variants use them. `components/companion/Companion.tsx` + `utils/spritePath.ts` (animal × mood → path, unit-tested); `AppNav` with tabs Início, Ficha, Semana and a Conta link; routes of design "Routes" (pages added by the next tasks render a placeholder until then). `dtos.ts` gains the v1 response types; `features/character` removed with its tests (U2).
**Where**: `daruma-web/src/components/companion/Companion.tsx`
**Depends on**: Phase 4 complete
**Reuses**: `generate.py`, `AppNav`, `typographyVariants`
**Requirement**: HAB-09 (AC1, AC3, AC13)

**Done when**:

- [x] `spritePath.test.ts` (C72); `AppNav.test.tsx` (C70)
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): pixel look, companion sprites and tabs`

---

### T22: Início

**What**: `useHomeService` (+ MSW factories), `features/home/HomePage` (container) and views: companion in its mood, Energia and Saúde bars, Fadiga/Estresse when present, the divergence notice, conditions with exit, the still questions linking to the check-in, today's records with links to the night and check-in forms and to Treino, habits with progress and folgas, achievements. Empty, loading and error states.
**Where**: `daruma-web/src/features/home/HomePage.tsx`
**Depends on**: T21
**Reuses**: `Companion`, `renderWithProviders`
**Requirement**: HAB-09 (AC2), HAB-05 (AC7, AC8 screen)

**Done when**:

- [x] `HomePage.test.tsx` (C71); `useHomeService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the home screen`

---

### T23: Registrar a noite

**What**: `useSleepService` (+ MSW), `features/sleep/NightFormPage` with react-hook-form + zod via `FormField`: night (default last night), dormiu, acordou, como acordou 1–5; idempotency key kept until success; success returns to Início with "Noite de <dd/mm> registrada" and the points; problem slugs mapped to copy; offline keeps inputs and submit.
**Where**: `daruma-web/src/features/sleep/NightFormPage.tsx`
**Depends on**: T22
**Reuses**: `FormField`, v0 `recordError`
**Requirement**: HAB-09 (AC5, AC12)

**Done when**:

- [x] `NightFormPage.test.tsx`: C74, C81; `useSleepService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the night form`

---

### T24: Check-in

**What**: `useCheckinService` (+ MSW), `features/checkin/CheckinFormPage`: four 1–7 ratings with their pt-BR anchors and one yes/no per still question from `HomeResponse`; success returns to Início with "Check-in registrado"; offline as T23.
**Where**: `daruma-web/src/features/checkin/CheckinFormPage.tsx`
**Depends on**: T23
**Reuses**: T23's form pattern
**Requirement**: HAB-09 (AC6)

**Done when**:

- [x] `CheckinFormPage.test.tsx` (C75); `useCheckinService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the check-in form`

---

### T25: Ficha

**What**: `useSheetService`, `useProfileService` (+ MSW), `features/sheet/SheetPage`: Vigor, Força (per lift), Resistência (source and date, stale marker), Sabedoria (data only), each with tier, progress bar, 30-day change, records, and `AreaChart` (inline SVG, 12 points); "Complete o perfil (peso, nascimento, sexo)" when missing; animal choice gato / cachorro saving through `PUT /profile/companion`; a card to Treino.
**Where**: `daruma-web/src/features/sheet/SheetPage.tsx`
**Depends on**: T24
**Reuses**: `Companion`
**Requirement**: HAB-09 (AC4, AC7)

**Done when**:

- [x] `SheetPage.test.tsx`: C73, C76; `useSheetService.test.ts`, `useProfileService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the character sheet`

---

### T26: Treino

**What**: `useTrainingService` (+ MSW), `features/training/TrainingPage`: routines with exercises and targets, recent sessions (date, gym, routine, minutes, effort, load, rendimento, sets with total load), progression per exercise in the same gym; empty state pointing to Claude ("Cadastre academia e rotina conversando com o Claude.").
**Where**: `daruma-web/src/features/training/TrainingPage.tsx`
**Depends on**: T25
**Reuses**: page pattern of T22
**Requirement**: HAB-09 (AC8)

**Done when**:

- [x] `TrainingPage.test.tsx` (C77); `useTrainingService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the training screen`

---

### T27: Semana

**What**: `useWeekService` (+ MSW), `features/week/WeekPage`: agenda of seven days (planned routine, wake target, night points and wake drift, legacy "registro antigo", check-in, workouts, pages, folgas), habits against targets, suggestions, summary of the last closed week; on Sunday the ending week's summary first with "Segunda começa uma semana nova."; arrows to the previous and next weeks.
**Where**: `daruma-web/src/features/week/WeekPage.tsx`
**Depends on**: T26
**Reuses**: page pattern of T22
**Requirement**: HAB-09 (AC9-AC11)

**Done when**:

- [x] `WeekPage.test.tsx`: C78, C79 (screen half); `useWeekService.test.ts`
- [x] Gate check passes

**Tests**: unit, flow
**Gate**: quick

**Commit**: `feat(daruma-web): add the week screen`

---

### T28: Release

**What**: `daruma-web/package.json` `0.1.0-beta.1` → `0.2.0-beta.1` in its own `chore(release)` commit; phase 5 build gate; the walk of C82 and C83 logged under Handoff `**Walked:**` with the local preview.
**Where**: `daruma-web/package.json`
**Depends on**: T27
**Reuses**: -
**Requirement**: HAB-09 (AC13, AC14)

**Done when**:

- [x] Phase 5 build gate green: `cd daruma-web && pnpm lint && pnpm build && pnpm test`
- [x] Walk logged (C82, C83)

**Tests**: none
**Gate**: build

**Commit**: `chore(release): daruma-web 0.2.0-beta.1`

---

## Manual steps (Lucas, outside the commit flow)

- **M1 - Deploy**: push, PR, CI and merge of `feat/daruma-habitos` (each needs his go-ahead; the unattended run pushes only to the branch). V3 runs at startup on production; back up first (the daily `pg_dump`).
- **M2 - Claude**: reconnect or refresh the Daruma connector so Claude sees the v1 tools; set profile, targets, gyms, routines and books by talking ("meu perfil: nasci em ..., 80 kg").
- **M3 - Phone UAT**: open Início, record a night and a check-in, look at Ficha and Semana, and give his opinion on the unattended decisions U1–U24.

---

## Checks

**C1** - `registrar_noite`/`POST /sleep` stores one fact with night, slept-at, woke-at, rating, recorded-at, zone, rules version and source (HAB-01, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#recordStoresOneImmutableNightFact' -Dsurefire.skip=true

**C2** - Without a night, the latest finished pair is taken, and a sleep time before 12:00 belongs to the previous date's night (HAB-01, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepTimesTest#withoutNightTakesLatestFinishedPairAndNoonSplitsNights' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - A wake time after now is refused with "Essa noite ainda não terminou." and stores nothing (HAB-01, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#unfinishedNightIsRefusedAndStoresNothing' -Dsurefire.skip=true

**C4** - A night of 29 min or 16 h 01 is refused with "Horários inválidos: a noite precisa durar entre 30 min e 16 h."; 30 min and 16 h are accepted (HAB-01, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#sleepOutsideThirtyMinutesToSixteenHoursIsRefused' -Dsurefire.skip=true

**C5** - A second fact for a night is the one scored and both rows stay (HAB-01, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#correctionScoresNewestAndKeepsBoth' -Dsurefire.skip=true

**C6** - A night recorded 60 days later is accepted and scores exactly like one recorded the next morning (HAB-01, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#oldNightScoresLikeNextMorning' -Dsurefire.skip=true

**C7** - The duration point is given from 7 h to 9 h inclusive and not at 6 h 59 or 9 h 01 (HAB-01, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#durationPointFromSevenToNineHoursInclusive' -Dsurefire.failIfNoSpecifiedTests=true

**C8** - The timing point is given for a midpoint from 02:00 to 04:00 inclusive in the fact's zone, not at 01:59 or 04:01 (HAB-01, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#timingPointForAMidpointFromTwoToFourInclusive' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - SRI over the 7-night window equals −100 + 200 × the same-state fraction on the minute grid, and the point is given at 86, not at 85.9 (HAB-01, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#sriMatchesTheFormulaOnAKnownFixture' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#pointAtEightySixAndNotAtEightyFiveNine' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#intervalOverlapEqualsTheMinuteGridOnEveryFixture' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#aSleepRunningPastNoonCountsInTheNextDay' -Dsurefire.failIfNoSpecifiedTests=true

**C10** - With 2 pairs of consecutive recorded nights there is no regularity point and the regularity reads "sem dados de regularidade" (HAB-01, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='SleepRegularityTest#twoPairsGiveNoIndexAndNoPoint' -Dsurefire.failIfNoSpecifiedTests=true

**C11** - A night with the duration point and 2 or 3 points is good; one with 0 or 1 points, or without the duration point, is not - constant 5 h nights are never good and Privado de sono stays (HAB-01, AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#goodWithTwoOrThreePointsAndNotWithOneOrZero' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#durationIsTheFloorOfAGoodNight' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#constantFiveHourNightsNeverEndPrivadoDeSono' -Dsurefire.failIfNoSpecifiedTests=true

**C12** - Changing only "como acordou" from 1 to 5 leaves every point, status, condition and attribute equal (HAB-01, AC 12)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#howYouWokeChangesNothingInTheDerivedState' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightScoringTest#howYouWokeNeverChangesAPoint' -Dsurefire.failIfNoSpecifiedTests=true

**C13** - With a wake target of 07:00 for that weekday, waking at 07:40 replies a drift of +40 min; with no target, no drift (HAB-01, AC 13)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#replyCarriesWakeDriftAgainstTheWeekdayTarget' -Dsurefire.skip=true

**C14** - A retry with the same idempotency key stores one fact and returns the same result (HAB-01, AC 14)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#retryWithSameKeyStoresOneFact' -Dsurefire.skip=true

**C15** - A check-in is stored for the game day (03:59 still the previous day) and a later one that day supersedes it (HAB-02, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#checkinStoredForGameDayAndSuperseded' -Dsurefire.skip=true

**C16** - A rating of 0 or 8 is refused with 422 naming the field and stores nothing (HAB-02, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CheckinRecordIT#ratingOutOfRangeIsRefusedWithField' -Dsurefire.skip=true

**C17** - A "não" answer for Dor muscular in a group ends it that day; other groups stay (HAB-02, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#aNoAnswerEndsDorThatDayAndOtherGroupsStay' -Dsurefire.failIfNoSpecifiedTests=true

**C18** - An active Dor muscular yields one "Ainda com dor em <grupo>?" question until answered that day; Privado de sono yields none (HAB-02, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#anActiveDorAsksStillOnceUntilAnsweredThatDay' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#privadoDeSonoAsksNothing' -Dsurefire.failIfNoSpecifiedTests=true

**C19** - Energia is the same with and without any check-in (HAB-02, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#energiaIsTheSameWithAndWithoutAnyCheckin' -Dsurefire.failIfNoSpecifiedTests=true

**C20** - Sleep quality 6 with Energia ≥ 70, or 2 with Energia < 40, shows the divergence notice; 4 shows none (HAB-02, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#divergenceNoticeForGoodReportOnLowSleepOrBadReportOnGoodSleep' -Dsurefire.failIfNoSpecifiedTests=true

**C21** - `cadastrar_academia` stores the gym and a second call replaces its base weights (HAB-03, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#gymReplacesItsBaseWeights' -Dsurefire.skip=true

**C22** - `definir_rotina` stores routine A and a second call with code A replaces it (HAB-03, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#routineReplacesSameCode' -Dsurefire.skip=true

**C23** - An exercise outside the catalog is refused with "Exercício fora do catálogo: <nome>." and nothing is stored (HAB-03, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#exerciseOutsideCatalogIsRefused' -Dsurefire.skip=true

**C24** - A session is stored with its set entries, each holding the gym's base weight at that moment (0 without equipment) (HAB-03, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#sessionStoresSetsWithSnapshottedBase' -Dsurefire.skip=true

**C25** - A session with an exercise outside its routine is stored (HAB-03, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#exercisesOutsideTheRoutineAreAccepted' -Dsurefire.skip=true

**C26** - Effort 8 for 60 minutes is a session load of 480 (HAB-03, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#sessionLoadIsEffortTimesMinutes' -Dsurefire.failIfNoSpecifiedTests=true

**C27** - A set with base 20 kg and added 10 kg has a total load of 30 kg (HAB-03, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aSetTotalLoadIsBasePlusAdded' -Dsurefire.failIfNoSpecifiedTests=true

**C28** - Recording with an existing session key makes the new version effective and keeps the old rows (HAB-03, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#sameSessionKeyMakesNewVersionAndKeepsOld' -Dsurefire.skip=true

**C29** - Leg press progression lists only sets of one gym; supino reto com barra compares total load across gyms (HAB-03, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsPerGymExceptForRulerLiftsWhichCompareTotalLoadAcrossGyms' -Dsurefire.failIfNoSpecifiedTests=true

**C30** - `planejar_semana` stores the named days and a second call replaces those days only (HAB-03, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#weekPlanReplacesDays' -Dsurefire.skip=true

**C31** - `cadastrar_livro` with title, author, pages, area and genre stores the book (HAB-04, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#bookIsStored' -Dsurefire.skip=true

**C32** - A book with neither genre nor difficulty, or with an unknown area, is refused with 422 and not stored (HAB-04, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#bookWithoutGenreOrDifficultyOrUnknownAreaIsRefused' -Dsurefire.skip=true

**C33** - `registrar_leitura` with 12 pages stores one fact for the game day (HAB-04, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#readingStoredForTheGameDay' -Dsurefire.skip=true

**C34** - A day with 1 page is a reading day; a day whose only reading was removed is not (HAB-04, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aDayWithOnePageIsAReadingDayAndADayWithoutReadingIsNot' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#correctionAfterRemovalIsEffectiveAgain' -Dsurefire.skip=true

**C35** - Seven 6 h nights give Energia 16, and an older debt above 5 h lowers it by 4 per hour beyond (HAB-05, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#sevenSixHourNightsGiveEnergiaSixteenAndAnEightHourNightRaisesItToTwentyEight' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#anOlderDebtAboveFiveHoursLowersEnergiaByFourPerHourBeyond' -Dsurefire.failIfNoSpecifiedTests=true

**C36** - With no v1 night among the last 7, Energia is "sem dados" (HAB-05, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#energiaIsSemDadosWithoutAV1NightAmongTheLastSeven' -Dsurefire.failIfNoSpecifiedTests=true

**C37** - Fadiga follows yesterday × the night's recovery factor (rest-day bonus included) + load / 15 (HAB-05, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#fadigaFollowsYesterdayTimesTheNightsRecoveryFactorAndTheRestDayBonus' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#recoveryFactorsForNotGoodLongNightShortNightAndUnrecordedNight' -Dsurefire.failIfNoSpecifiedTests=true

**C38** - A check-in averages Fadiga with the reported fatigue before the day's sessions and the next day continues from it (HAB-05, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#aCheckinAveragesFadigaWithTheReportedValueBeforeTheDaysSessionsAndTheNextDayContinues' -Dsurefire.failIfNoSpecifiedTests=true

**C39** - Estresse is the mean of the last 3 game days' stress ratings mapped to 0–100, and none without a check-in in them (HAB-05, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#estresseIsTheMeanOfTheLastThreeDaysAndNoneWithoutACheckin' -Dsurefire.failIfNoSpecifiedTests=true

**C40** - Saúde moves −8, −6 and +3 per closed week by the U11 rules and stays within 0–100 (HAB-05, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeMovesMinusEightMinusSixAndPlusThreePerClosedWeek' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStaysWithinZeroAndOneHundredAndStartsAtOneHundred' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStaysWithinZeroAndOneHundredAndStartsAtOneHundred' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#saudeStopsAtZeroWhenWeeksKeepFallingBelowIt' -Dsurefire.failIfNoSpecifiedTests=true

**C41** - `GET /home` always carries Energia and Saúde (HAB-05, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#homeAlwaysCarriesEnergiaAndSaude' -Dsurefire.skip=true

**C42** - Fadiga is shown at 40 (or reported fatigue 5) and hidden at 39; Estresse shown at 50 and hidden at 49 (HAB-05, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#fadigaIsShownFromFortyOrReportedFiveAndEstresseFromFifty' -Dsurefire.failIfNoSpecifiedTests=true

**C43** - Rendimento multiplies the Energia and Fadiga bands, Privado de sono and Descansado, capped at 110% (HAB-05, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='StatusEngineTest#rendimentoMultipliesTheBandsAndCapsAtOneHundredTen' -Dsurefire.failIfNoSpecifiedTests=true

**C44** - Effort 7 with 4 chest sets sets Dor muscular in PEITO through day +2; effort 6 or 3 sets does not (HAB-06, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#effortSevenWithFourChestSetsSetsDorMuscularThroughDayPlusTwo' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#effortSixOrThreeSetsDoNotSetDorMuscular' -Dsurefire.failIfNoSpecifiedTests=true

**C45** - Soreness 5 on the last day extends Dor muscular by one day; 4 does not (HAB-06, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#sorenessFiveOnTheLastDayExtendsDorByOneDayAndFourDoesNot' -Dsurefire.failIfNoSpecifiedTests=true

**C46** - Two consecutive recorded nights under 6 h set Privado de sono, which ends after 2 consecutive good nights (HAB-06, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#twoConsecutiveShortNightsSetPrivadoAndTwoGoodOnesEndIt' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#oneShortNightOrTwoWithAGapDoNotSetPrivado' -Dsurefire.failIfNoSpecifiedTests=true

**C47** - Fadiga ≥ 70 on 10 of 14 days sets Sobrecarregado (9 does not), ended by 3 days in a row under 50 (HAB-06, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#fadigaAtSeventyOnTenOfFourteenDaysSetsSobrecarregadoAndNineDoNot' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#threeDaysUnderFiftyEndSobrecarregado' -Dsurefire.failIfNoSpecifiedTests=true

**C48** - 6 good nights of 7 set Descansado, which lasts 2 days after it stops holding (HAB-06, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#sixGoodNightsOfSevenSetDescansadoThatLastsTwoDaysAfterItStopsHolding' -Dsurefire.failIfNoSpecifiedTests=true

**C49** - Every condition carries origin, effect, end and its pt-BR exit sentence (HAB-06, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ConditionEngineTest#everyConditionCarriesOriginEffectEndAndAnExitSentence' -Dsurefire.failIfNoSpecifiedTests=true

**C50** - Vigor is the mean night points × 100 / 3 over 90 days with its tier, and "dados insuficientes" under 7 nights (HAB-07, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorIsMeanPointsTimesOneHundredOverThreeWithItsTier' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorHasNoValueUnderSevenNights' -Dsurefire.failIfNoSpecifiedTests=true

**C51** - Epley gives 70 kg for 60 kg × 5, the load itself for 1 rep, and ignores 13 reps (HAB-07, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#epleyGivesSeventyForSixtyByFiveTheLoadForOneRepAndNothingAboveTwelve' -Dsurefire.failIfNoSpecifiedTests=true

**C52** - Força ranks only the four ruler lifts by e1RM / bodyweight for the sex, +1%/year above 40; a heavy leg press changes no tier (HAB-07, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#benchSixtyByFiveAtEightyKgIsNovatoAndAQuarterWayToIntermediario' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aHeavyLegPressChangesNoForcaTierAndAboveFortyAddsOnePercentPerYear' -Dsurefire.failIfNoSpecifiedTests=true

**C53** - Without bodyweight, birth date or sex, `/sheet` carries e1RMs with no tier and `profileMissing` (HAB-07, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#missingProfileShowsE1rmWithoutTier' -Dsurefire.skip=true

**C54** - `registrar_vo2max` stores value and source; a Cooper of 2 800 m stores (2800 − 504.9) / 44.73 = 51.3 (HAB-07, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MeasurementIT#vo2maxStoredWithSourceAndCooperConverted' -Dsurefire.skip=true

**C55** - Resistência ranks by the Cooper Institute band of the player's age and sex (HAB-07, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaRanksByTheCooperBandOfAgeAndSex' -Dsurefire.failIfNoSpecifiedTests=true

**C56** - Força decays 1.5%/week after 3 weeks without the lift down to 75%, Resistência after 2 weeks without a session down to 80% (HAB-07, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaDecaysAfterThreeWeeksDownToSeventyFivePercent' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaDecaysAfterTwoWeeksWithoutASessionDownToEightyPercent' -Dsurefire.failIfNoSpecifiedTests=true

**C57** - Sabedoria carries total pages, pages per area and books finished, and no score or tier (HAB-07, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#sabeoriaCarriesTotalPagesPagesPerAreaAndBooksFinished' -Dsurefire.failIfNoSpecifiedTests=true

**C58** - Each tiered attribute carries its next tier, the progress percent toward it and the change against 30 days before (HAB-07, AC 9)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#everyTieredAttributeCarriesTheNextTierProgressAndTheChangeAgainstThirtyDaysBefore' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorAndResistenciaChangeAgainstThirtyDaysBefore' -Dsurefire.failIfNoSpecifiedTests=true

**C59** - Records hold the best e1RM per exercise (per gym for non-ruler), the longest good-night run and the most pages in a day, each with its date (HAB-07, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordsHoldTheBestE1rmPerExerciseAndPerGymOffTheRulerTheLongestGoodRunAndTheMostPages' -Dsurefire.failIfNoSpecifiedTests=true

**C60** - Each attribute has 12 month-end values for the last 12 months (HAB-07, AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#theMonthlySeriesHasTwelveMonthEndValuesPerAttribute' -Dsurefire.failIfNoSpecifiedTests=true

**C61** - e1RMs, VO2max and durations are equal under Energia 10 and 100, Sobrecarregado and Descansado (HAB-07, AC 12)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#measuredValuesAreTheSameUnderAnyEnergiaOrConditionAndAV0NightScoresNothing' -Dsurefire.failIfNoSpecifiedTests=true

**C62** - A week is good at 5 good nights, N sessions and N reading days, N being the target on its Monday (HAB-08, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekIsGoodAtFiveGoodNightsTargetSessionsAndTargetReadingDays' -Dsurefire.failIfNoSpecifiedTests=true

**C63** - A good week without a folga earns one, a fourth is lost at 3 held, and a week made good by a folga earns none (HAB-08, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aGoodWeekWithoutAFolgaEarnsOneAndAFourthIsLostAtThreeHeld' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekMadeGoodByAFolgaEarnsNone' -Dsurefire.failIfNoSpecifiedTests=true

**C64** - `usar_folga` on a Sono day spends one Sono folga and the day counts for Sono's goal only (HAB-08, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FolgaIT#folgaSpentCountsForItsHabitOnly' -Dsurefire.skip=true

**C65** - `usar_folga` refuses with no balance, outside the window and on a day that already counts, with the three messages, spending nothing (HAB-08, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FolgaIT#folgaRefusals' -Dsurefire.skip=true

**C66** - A Sono folga changes no Treino or Leitura count, no Energia, Fadiga, Saúde (a Sono week made good only by a folga earns no +3) or attribute (HAB-08, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aSonoFolgaChangesNoOtherHabitAndNotSaudesSleepRule' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aSonoFolgaThatMakesTheWeekGoodAddsNoSaude' -Dsurefire.failIfNoSpecifiedTests=true

**C67** - Removing every record of a day changes no debt, bad night or missed reading day (HAB-08, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#aDayWithNoRecordIsNeutralForDebtConditionsAndReading' -Dsurefire.failIfNoSpecifiedTests=true

**C68** - Milestones are recorded at 2, 4, 8, 12, 26 and 52 good weeks in a row, and the run restarts after a week that is not good (HAB-08, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#streaksRecordMilestonesAtTwoFourEightAndTwelveAndRestartAfterAWeekThatIsNotGood' -Dsurefire.failIfNoSpecifiedTests=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#streaksRecordTheLongMilestonesAtTwentySixAndFiftyTwoWeeks' -Dsurefire.failIfNoSpecifiedTests=true

**C69** - Raising Treino's target from 3 to 4 keeps an earlier week with 3 sessions good (HAB-08, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#raisingTheTrainingTargetKeepsEarlierWeeksJudgedByTheOldOne' -Dsurefire.failIfNoSpecifiedTests=true

**C70** - The PWA shows the tabs Início, Ficha and Semana and a link to Conta (HAB-09, AC 1)
Proof: run daruma | ✓ AppNav > shows the Início, Ficha and Semana tabs and the Conta link

**C71** - Início shows the companion in its mood, Energia, Saúde, Fadiga and Estresse when sent, conditions with exits, today's records and each habit's progress and folgas (HAB-09, AC 2)
Proof: run daruma | ✓ HomePage > shows companion, status, conditions, today and habits

**C72** - The companion sprite path is `/sprites/<animal>-<mood>.svg` for both animals and all six moods (HAB-09, AC 3)
Proof: run daruma | ✓ spritePath > picks the sprite of the animal and mood

**C73** - Picking cachorro on the Ficha saves it and the companion becomes the dog (HAB-09, AC 4)
Proof: run daruma | ✓ SheetPage > saves the chosen animal

**C74** - Submitting the night form records it and Início shows "Noite de <dd/mm> registrada" with its points (HAB-09, AC 5)
Proof: run daruma | ✓ NightFormPage > records the night and returns to Início with its points

**C75** - Submitting the check-in with its still answers records it and Início shows "Check-in registrado" (HAB-09, AC 6)
Proof: run daruma | ✓ CheckinFormPage > records the check-in with the still answers

**C76** - The Ficha shows Vigor, Força, Resistência and Sabedoria with tier, bar, 30-day change, records and the 12-month chart; Força shows its tier and each lift's ratio to bodyweight, never the bare tier position (HAB-09, AC 7)
Proof: run daruma | ✓ SheetPage > shows the four attributes with tier, bar, change, records and chart

**C77** - Treino shows routines with targets, recent sessions with load, effort, rendimento and sets, and progression per exercise (HAB-09, AC 8)
Proof: run daruma | ✓ TrainingPage > shows routines, sessions and progression

**C78** - Semana shows the agenda, each habit against its target, the suggestions and the last closed week's summary (HAB-09, AC 9)
Proof: run daruma | ✓ WeekPage > shows agenda, habit progress, suggestions and summary

**C79** - On a Sunday the week ending is the summary and Semana leads with it and "Segunda começa uma semana nova." (HAB-09, AC 10)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#sundayLeadsWithTheEndingWeekSummary' -Dsurefire.skip=true
Proof: run daruma | ✓ WeekPage > leads with the ending week on Sunday

**C80** - A week with v0 nights carries them as legacy fiz, falhei or folga (HAB-09, AC 11)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#legacyNightsShownAsRegistroAntigo' -Dsurefire.skip=true

**C81** - With the API unreachable the night form shows "Sem conexão — nada foi registrado." and keeps its inputs and submit enabled (HAB-09, AC 12)
Proof: run daruma | ✓ NightFormPage > keeps the form when the API is unreachable

**C82** - Titles and numbers use the pixel font, body text the rounded font, and no scenery sits behind the companion (HAB-09, AC 13)
Proof: walk - `pnpm --filter daruma-web run build && pnpm --filter daruma-web run preview` with the API: Início, Ficha and Semana show headings and numbers in Pixelify Sans, body in Nunito, the companion on a plain panel

**C83** - No page or component computes a value, state, count, suggestion or mood: each is read from the API (HAB-09, AC 14)
Proof: walk - read `daruma-web/src/features/**`: every number, label state and list rendered comes from a response field; only formatting (dates, units) runs in the browser

**C84** - The Daruma server lists exactly the 14 write and 5 read tools of HAB-10 (HAB-10, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#toolListHoldsTheV1Tools' -Dsurefire.skip=true

**C85** - Each write tool returns its structured result and the template narration for those values (HAB-10, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#writeToolsReturnStructuredResultAndTemplateNarration' -Dsurefire.skip=true

**C86** - A write tool with a token without `daruma.write` answers 403 `insufficient_scope` and stores no row (HAB-10, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWithoutWriteScopeIs403AndStoresNothing' -Dsurefire.skip=true

**C87** - `remover_registro` on a workout makes it absent from counts and Fadiga while every row stays (HAB-10, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#removalMakesRecordAbsentAndKeepsRows' -Dsurefire.skip=true

**C88** - `ver_catalogo` lists every exercise with group and equipment, the four ruler lifts and every area (HAB-10, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#catalogListsExercisesGroupsRulerLiftsAndAreas' -Dsurefire.skip=true

**C89** - Migrating a schema holding v0 nights to V3 leaves every `night_facts` row and column unchanged (HAB-11, AC 1)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LegacyNightsMigrationIT#v0NightsSurviveV3Unchanged' -Dsurefire.skip=true

**C90** - A v0 night counts as no record for every v1 rule, and a v1 night of the same date replaces it (HAB-11, AC 2)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#aV0NightCountsAsNoRecordAndAV1NightOfTheSameDateReplacesIt' -Dsurefire.failIfNoSpecifiedTests=true

**C91** - Export returns every fact and configuration row, v0 nights included, each fact with rules version and zone (HAB-11, AC 3)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportCarriesEveryFactAndConfiguration' -Dsurefire.skip=true

**C92** - Confirmed deletion empties every Daruma table of the player and leaves every `public` row count unchanged (HAB-11, AC 4)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesV1RowsOnly' -Dsurefire.skip=true

**C93** - Home, sheet, week and training responses carry `rulesVersion` 3, and the golden set fails on a rule change without a bump (HAB-11, AC 5)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterReadsIT#responsesCarryRulesVersionThree' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#rulesVersionThreeGoldenSet' -Dsurefire.failIfNoSpecifiedTests=true

**C94** - The build fails when a Daruma class depends on a findraco class or the reverse (HAB-11, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDependOnEachOther' -Dsurefire.failIfNoSpecifiedTests=true

**C95** - With ten years of records, `/home` and `/sheet` answer under 300 ms at p95 over 50 calls (HAB-11, AC 7)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterPerformanceIT#tenYearsAnswerUnder300msAtP95' -Dsurefire.skip=true

**C96** - Recording a night logs route, status, duration and user id, and no time, rating or narration (HAB-11, AC 8)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsNoFactContent' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaWorkoutAndReadingLogNoFactContent' -Dsurefire.skip=true

**C97** - A v1 night hides the legacy night of the same date in Semana (edge "v1 wins over legacy")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#v1NightHidesLegacyOfSameDate' -Dsurefire.skip=true

**C98** - A night recorded in another zone is judged (night, midpoint) in the zone stored on its fact (edge "timezone")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#nightJudgedInTheFactsZone' -Dsurefire.skip=true

**C99** - With no record, `/home` is companion normal, Energia "sem dados", Saúde 100, no conditions, every habit 0 of its target, and nothing is written (edge "no record")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='HomeIT#emptyPlayerHome' -Dsurefire.skip=true

**C100** - A workout at an unknown gym is refused with "Academia não cadastrada: <nome>." and stores nothing (edge "unknown gym")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#unknownGymIsRefused' -Dsurefire.skip=true

**C101** - A reading of an unknown book is refused with "Livro não cadastrado." and stores nothing (edge "unknown book")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadingRecordIT#unknownBookIsRefused' -Dsurefire.skip=true

**C102** - A record removed and then recorded again with the same key is effective again (edge "removed then corrected")
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#correctionAfterRemovalIsEffectiveAgain' -Dsurefire.skip=true

**C103** - Two facts of the same night recorded at the same instant score the one with the higher id (HAB-01, AC 15)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SleepRecordIT#twoFactsOfTheSameNightAtTheSameInstantFallToTheHigherId' -Dsurefire.skip=true

**C104** - Início, Ficha, Semana, Treino and the export answer 401 without a token or with a token for another audience, 403 without `daruma.read`, and 200 with it (HAB-10, AC 6)
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#withoutATokenTheAnswerIsAnUnauthenticatedDarumaProblem' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#aTokenForAnotherAudienceIsUnauthenticated' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#readingNeedsTheReadScope' -Dsurefire.skip=true
Proof: cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ReadRoutesAuthIT#aReadScopeTokenReadsEveryRoute' -Dsurefire.skip=true

---

## Handoff

The feature's live state, written as it happens - a compaction gives no warning.

**Settled mid-build** (taken on the user's behalf):
- B1/T1: the v1 VO2max table column for the measurement origin is `source_kind` (lab|watch|cooper), because `source` is the common mcp|pwa column of every fact table. `DarumaMigrationsIT` timestamptz list and `DarumaIsolationIT` history list ("1","2","3") updated for V3.
- B1/T6: strength standards kept as in design (the spec's supino example binds: 0.75 Novato, 1.25 Intermediario); the Strength Level page could not be read reliably, so no correction. Cooper bands 40-79 copied from the Garmin page; 20-39 matched. Força tiers have six names ("Sem nível" below the first standard) so the position scale is 0 to 5.
- B1/T6: Força e1RM window is 60 days of sessions, else the last session day's best; decay counts whole weeks (floor) beyond the grace.
- B1/T7: "second consecutive week without a workout" is applied to every week without a raw session whose previous judged week also had none; Treino folga does not count as a workout for that Saúde rule; a folga counts only on a day that does not already count and only while the balance funds it.
- B1/T8: personal-record achievements (companion pride) cover best e1RM and most pages in a day; the longest good-night run is shown on Ficha but is not an achievement (it would grow nightly). Achievement window = today and yesterday. Mood and suggestions use full weekday names ("quinta-feira").
- B1: the engine "last night known" for today is yesterday's night, or today's when a night dated today exists; for other days it is the day before.
- B2/T9: the companion enum is `profile.model.Animal` (cat|dog; `character.model.Companion` already exists). Every write tool answers `McpNarratedResponse(result, narracao)`; every fact row is stamped by `night.model.FactStamp`; writes lock through `PlayerService.lockForWrite` (creates the player, adopts the request's zone). Day facts (check-in, workout, reading, weight, VO2max) default to the game day and refuse a later one with `future-day` ("Esse dia ainda não chegou.").
- B2/T9-T14 read side for B3 (all effective-only, honouring `record_removals` by kind `night|checkin|workout|reading|weight|vo2max`): `SleepService.nightsOf`, `CheckinService.checkinsOf/answersOf`, `WorkoutService.sessionsOf` (returns `StoredWorkout(WorkoutInput, routineCode)`), `ReadingService.booksOf/readingsOf`, `MeasurementService.weightsOf/vo2maxOf`, `ProfileService.settingsOf`. `ProfileRepository.profile` exists but has no service method yet: T15 adds `ProfileService.profileOf`. Gyms, routines and `day_plans` have write methods only (`TrainingConfigRepository`): T15/T18 add the reads.
- B2/T10: `SleepRecordedResponse` has no `home` yet (T15 adds it once `HomeResponse` exists). The v0 write path is gone; kept for T15 because the v0 score still reads them: `NightClock` window functions, `PlayerService.raiseMaxLevel`, `NightFactRepository.facts/all`. `DarumaMcpToolsIT` was deleted whole (its six cases were v0 night rules); T19/T20 recreate it for C84, C85, C87, C88, C102. `CharacterIT#scoreResponsesCarryRulesVersion` lost its POST to the retired route. The seven v0 night slugs left `DarumaProblemType`; the PWA's `recordError.test.ts` still names them (T23).
- B2/T11: a "still?" answer is accepted only for Dor muscular and needs its muscle group (U13); any other condition is a 422 on `answers`.
- B2/T12: `planejar_semana` does not check that a routine code exists (the spec is silent; the screen shows the code as given).
- B2/T14: a reading's `chave` is its entry key and the reading carries no idempotency key: sending the same `chave` again corrects that reading (newest wins), and a retry with the same pages leaves the same effective reading.
- B3/T15: `GET /api/daruma/home` answers `HomeResponse`; `CharacterService.view(ref, zoneHeader)` returns a `CharacterView(input, state, animal, zone)` that T16-T18 map. `SleepRecordedResponse` gets no `home` (T15's Done-when does not ask for it; the PWA navigates to Início, which refetches). Enums travel by name (`condition` DOR_MUSCULAR, `muscleGroup` PEITO, `kind` BUFF), mood, band and habit as lowercase codes (`cansado`, `sem_dados`, `sleep|training|reading`). `ver_personagem` replies `McpNarratedResponse(home, narracao)`. v0 `NightFactRepository` is now `LegacyNightRepository` (read-only); folgas enter `CharacterInput` in T19 (empty until then). `raiseMaxLevel` removed; `NightClock` stays for the write paths. `AbstractDarumaIT.gameToday()` added for ITs under the real clock.
- B3/T16: `GET /api/daruma/sheet` answers `SheetResponse` (`vigor`, `forca{overall, lifts[]}`, `resistencia`, `sabedoria{byArea: areas with pages only}`, `records[{kind, label, value, unit, date}]`, `series{months[12], vigor[12], forca[12], resistencia[12]}`, each attribute with `tier`, `nextTier`, `progressPercent`, `change30d`, null where it has no value); `ver_ficha` added to `DarumaCharacterTools`.
- B3/T17: `GET /api/daruma/week?start=<any day>` answers `WeekResponse(rulesVersion, start (the Monday), isSunday, sundayNote?, days[7]{date, plannedRoutine?, wakeTarget? "HH:mm" (target of that weekday), night?{points, good, wakeDriftMinutes?} (the night starting that date), legacy?{result}, checkin, workouts, pages, folgas[habit codes]}, habits[], suggestions[], summary?)`. The summary is the week ending while the game day is a Sunday (`closed` false, `saudeChange` null) else the last closed week (`closed` true, `saudeChange` = what Saúde moved, 0 when clamped at 100); it is null when the player has no record up to that week. `isSunday` and `sundayNote` ("Segunda começa uma semana nova.") follow today's game day, not `start`. `WeekEngine.saudeChange(monday)` added. `ver_semana` takes `semana?` (any day).
- B3/T18: `GET /api/daruma/training` answers `TrainingResponse(rulesVersion, gyms[{name, equipment[{exercise, baseKg}]}], routines[{code, name, items[{exercise, targetSets, targetReps}]}], sessions[{sessionKey, day, gym, routine?, minutes, effort, load, rendimentoPercent, sets[{exercise, baseKg, addedKg, totalKg, sets, reps}]}] (last 20, newest first), progression[{exercise, name, gym? (null for ruler lifts), points[{day, e1rm}]}])`. `ver_treino` and `ver_catalogo` (`CatalogResponse(exercises[{code, name, muscleGroup, muscleGroupLabel, equipment, equipmentLabel, rulerLift}], rulerLifts[], areas[{code, name}]`) are in `DarumaCharacterTools`. `DarumaMcpToolsIT` recreated (C88 here; T19 adds C84, C85, C87, C102); `DarumaMcpServerIT.DARUMA_TOOLS` lists the 17 tools now live.
- B3/T19: `usar_folga` (`habito` sono|treino|leitura, `dia`) and `remover_registro` (`tipo` noite|checkin|treino|leitura|peso|vo2max, `chave`; night, check-in, weight and VO2max keys are the date) live in `RecordAdjustmentTools`; both are MCP-only (no REST route). The folga refusals keep the engine's slugs `no-folga-available`, `folga-outside-window`, `day-already-counts` (422); an unknown removal key is `not-found` (404, "Registro não encontrado."). Folgas enter `CharacterInput` through `FolgaUseRepository`. `DarumaMcpToolsIT` now holds C84, C85, C87, C88, C102.
- B3/T20: `GET /api/daruma/export` answers `ExportResponse(facts[] (v0 nights, unchanged), records{<table>: [row as stored, snake_case columns]})` for the 18 v1 tables (fact rows carry `rules_version` and `time_zone`; `condition_answers` and `record_removals` carry `time_zone` only, they have no rules version column). Delete needed no code: the cascade covers every table, asserted by `DarumaAccountIT#deleteErasesV1RowsOnly`. `WeekEngine` now counts per week from precomputed maps (it was O(weeks x days) and cost ~70 ms at ten years); `CharacterPerformanceIT` runs `ANALYZE` after seeding. On the dev host (swap-thrashing) p95 spiked above 300 ms in three runs and passed when memory was free: steady state is ~80-100 ms per call.
- B3: the Proof names of ~45 B1 unit checks (`AttributeEngineTest`, `CharacterEngineTest`, `ConditionEngineTest`, `NightScoringTest`, `SleepRegularityTest`, `StatusEngineTest`, `WeekEngineTest`) do not match the method names B1 wrote; they need aligning before `check_proofs.py`.
- B4 deviations (reported by the worker, written by the orchestrator): the six new sprites come from `generate.py` into the assets folder and `daruma-web/public/sprites`; Ficha shows the companion in `normal` (the sheet response carries no mood); `recordError` and the date helpers moved to `src/lib`; "Como acordou" is required in the night form; the night confirmation reaches Início through router state; `ExportResponse.records` is optional in the DTO type; quick gates ran touched test files directly because `vitest related` crashes with EISDIR on the eslint tooling project; the PWA manifest theme colour and icon still use the old `#1b1412`.

**Dispatched:** B1–B4 (T1–T28) done 2026-12-08; Verifier (Opus) dispatched 2026-12-08 at c2156ecd
**Walked:** B4 walked C82 and C83 on 2026-12-08 in headless Chromium at 390x844 against `vite preview` of the built PWA (port 4180) with the API answered by Playwright route fixtures (no Docker or Postgres on the build host, so not against the real backend). Início (cansado cat, Energia baixa, Fadiga, notice, Privado de sono, today, habits, achievement), Ficha (four attributes, charts, records) and Semana (Sunday with the ending-week summary first) rendered; computed fonts: headings, numbers and tab labels Pixelify Sans, body Nunito Variable; the companion sits on a plain parchment panel with no scenery. C83: every number, label and list in `daruma-web/src/features/**` is a response field; the browser only formats (dd/mm, pt-BR numbers, plural words, week arrows step the start by 7 days). States: sign-in is skipped by `localStorage daruma-has-session=1` plus a `POST /api/account/session/daruma/refresh` answer; the forms open at `/noite` and `/checkin`. Not walked: a real-backend pass and a phone, left to the Verifier/screens agent and M3.

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5

Phase 1:  T1 → T2
Phase 2:  T3 → T4 → T5 → T6 → T7 → T8
Phase 3:  T9 → T10 → T11 → T12 → T13 → T14
Phase 4:  T15 → T16 → T17 → T18 → T19 → T20
Phase 5:  T21 → T22 → T23 → T24 → T25 → T26 → T27 → T28
```

Execution is strictly sequential. Batches: B1 = T1-T8; B2 = T9-T14; B3 = T15-T20; B4 = T21-T28.
