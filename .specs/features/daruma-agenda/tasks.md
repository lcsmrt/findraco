# Daruma Agenda Tasks

**Approved**: 2026-12-11 - user: "Aprovo, lets go" (to my question "Aprova as tarefas? E sigo até o final, com merge e deploy, como na última?")

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-agenda/spec.md` (approved 2026-12-11)
**Design**: `.specs/features/daruma-agenda/design.md`
**Status**: Approved
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd daruma/web && pnpm lint && pnpm build
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --reporter=verbose

**Proofs:**

- Backend proofs are lone Maven commands that each select one test method, in the exact
  `-Dtest='Class#method'` / `-Dit.test='Class#method'` form, so `check_proofs.py` reuses fresh reports and batches
  them. Surefire and failsafe fail when the filter selects nothing.
- daruma-web proofs read the `Run daruma` output: `✓ <describe> > <it>`.
- The class and method names, and the `describe`/`it` texts, are the ones the Checks name. A worker that renames
  one, or finds the reporter prints another shape, updates its check in the same commit.

**Constraints:**

- Machine limits: 7.5 GB RAM. Never run two test runners at once.
- Never push. Never touch `main`. Branch `feat/daruma-agenda`.
- Never stage `.specs/features/movement-review/`, `.specs/features/neutral-categories/`, `.specs/LESSONS.md`,
  `.specs/lessons.json`.
- Lean tests (user): only the tests the Checks name, plus existing tests the change breaks, which are updated.
- No `@SuppressWarnings`, `eslint-disable`, `@ts-ignore`.
- `CharacterPerformanceIT` (home p95 < 300 ms over ten years) stays green: the agenda expands only the requested week
  and the home day; sessions are indexed by routine once.
- The visual stays on the current design system; the pixel restyle (A2) is its own feature.

**Resolved in design (no product question left):** the data model, untimed habit blocks ("Sem horário" strip,
counted in planned time), routes, slugs, copy.

---

## Test Coverage Matrix

> Guidelines found: `CLAUDE.md`, `.specs/codebase/TESTING.md`, the `backend-testing` and `frontend-testing` skills, `daruma-perguntas-diarias/tasks.md` (Daruma's matrix). Lean testing (user preference).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Daruma pure logic (`character.model`) | unit (`*Test`, no Spring) | 1:1 to the criteria the Checks assign; a golden entry per rules version | `daruma/api/src/test/java/com/lcs/daruma/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Daruma repositories, endpoints, MCP tools, responses | integration (`*IT`, `AbstractDarumaIT`) | One IT per rule the Checks assign: status, problem `type`, body fields, narration | `daruma/api/src/test/java/com/lcs/daruma/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migration | integration (existing `DarumaMigrationsIT`) | Applies on a clean database; a planned day survives | `DarumaMigrationsIT` | Build |
| Contract snapshot | integration (existing) | Regenerated in the task that changes the contract | `DarumaOpenApiSnapshotIT` | `-Dit.test=DarumaOpenApiSnapshotIT -Dopenapi.update=true` |
| daruma-web containers (pages) | flow (`renderWithProviders`, MSW only) | The page decisions the Checks assign | `daruma/web/src/**/*Page.test.tsx` | Run daruma |
| daruma-web presentational components | story per state (existing pattern) | One story per state the component handles | `daruma/web/src/**/*.stories.tsx` | `pnpm test` (storybook project) |
| daruma-web service hooks, DTO types, copy, package version | none | build gate (the hook is exercised by the page flow tests) | - | Build |

## Gate Check Commands

> Gate policy (user): per task, only the tests of the files it touched (quick). The whole suite once at the end of each phase (build). One runner at a time.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Every task that is not the last of its phase | Backend: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; daruma-web: `cd daruma/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Full | n/a - folded into Build | - |
| Build | Last task of each phase | Phases 1-2: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 3: `cd daruma/web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

**Batches** (one worker per batch, whole phases, in sequence):

| Batch | Phases | Tasks | Model | Why |
| ----- | ------ | ----- | ----- | --- |
| B1 | 1 | T1-T3 | Sonnet | Engine: week start, agenda input, layout; rules fixed in design |
| B2 | 2 | T4-T7 | Sonnet | API and MCP over the engine |
| B3 | 3 | T8-T13 | Sonnet | daruma-web follows the contract, plus the release |
| Verifier | - | after T13 | Opus | Author ≠ verifier |

### Phase 1: The week and the agenda in the engine

**Tier**: core

```
T1 → T2 → T3
```

### Phase 2: Agenda API and Claude tools

**Tier**: core

```
T4 → T5 → T6 → T7
```

### Phase 3: The agenda tab in daruma-web

**Tier**: mechanical

```
T8 → T9 → T10 → T11 → T12 → T13
```

---

## Task Breakdown

### T1: The game week starts on Sunday (rules v9)

**What**: `Rules.Week(start SUNDAY)` in rules v9 with its golden entry; `WeekEngine.weekStartOf(day, rules)` replaces
`mondayOf` in every caller (`CharacterEngine`, `MaturityEngine`, `HomeResponse`, `WeekResponse`, `SleepFeedbackService`,
`NightClock` closing at 23:59 of the day after the week's Saturday, narration day order from "dom"); the summary and
the note "Domingo começa uma semana nova." on Saturday. C1-C4.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/WeekEngine.java` (and `Rules`, its callers, `WeekResponse`)
**Depends on**: None
**Reuses**: `CharacterEngineGoldenTest`, `WeekIT`
**Requirement**: WK-01, WK-02, WK-03, WK-04

**Done when**:

- [x] C1-C4 green; existing tests that assumed Monday updated

**Tests**: unit
**Gate**: quick

---

### T2: Agenda tables and the agenda input

**What**: `V9__agenda.sql` per design (`agenda_series`, `agenda_events`, `agenda_habit_times`; `day_plans` rows copied
into single `treino` events, then dropped); `AgendaRepository`; `CharacterInput` gains `AgendaInput`; `plans` becomes
`Map<LocalDate, List<String>>` derived from the training occurrences, and its readers (`DailyQuestions`, `Suggestions`,
`HomeResponse`, `WeekResponse`, `CharacterEngine`, `TrainingConfigService.planWeek` writing events) follow; account
export and delete include the tables.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/agenda/repository/AgendaRepository.java` (and the migration, `CharacterInput`, `CharacterService`, the plan readers)
**Depends on**: T1
**Reuses**: `V7__habit_focus.sql`, `TrainingConfigRepository`, `AccountExportRepository`
**Requirement**: HAB-07

**Done when**:

- [x] `DarumaMigrationsIT` green with a planned day surviving the migration; existing plan tests updated

**Tests**: integration
**Gate**: quick

---

### T3: AgendaEngine

**What**: Pure `AgendaEngine` per design: occurrences (series, overrides, singles, habit times, untimed), durations
(history mean of the last 5, defaults, explicit wins), awake window (wake target to next wake minus 420, default
07:00), planned/free/over with overlap counted once and clipping, done marks, movable range, lanes. C12, C14-C17,
C20, C23, C30, C32, C34, C42.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/AgendaEngine.java` (and `Rules.Agenda`, its records)
**Depends on**: T2
**Reuses**: `SettingsHistory` wake targets, `WorkoutInput`, `ReadingInput`
**Requirement**: HAB-01, HAB-03, HAB-04, HAB-05, HAB-06, WEEK-02, WEEK-04, DAY-03, DAY-05, MOVE-01

**Done when**:

- [x] Checks listed green; phase build green

**Tests**: unit
**Gate**: build

---

### T4: The week payload carries the agenda

**What**: `WeekResponse` days gain `agenda` (window, planned/free/over minutes, blocks with ref, title, kind, habit,
routine, start, end, duration, series, untimed, done, movable, movable days, lane, lanes); OpenAPI snapshot
regenerated.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/response/WeekResponse.java` (and its block records)
**Depends on**: None (phase 1)
**Reuses**: `WeekDayResponse`
**Requirement**: WEEK-02, DAY-02

**Done when**:

- [x] `DarumaOpenApiSnapshotIT` green; `WeekIT` green

**Tests**: integration
**Gate**: quick

---

### T5: Move a planned habit

**What**: `AgendaService.move` and `POST /api/daruma/agenda/moves` per design (override for a series occurrence,
`day` update for a single, optimistic version), `AgendaExceptions` (`move-not-allowed` 409, `event-not-found` 404)
with web `problems` copy. C35, C37-C39, C41.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/agenda/service/AgendaService.java` (and controller, routes, request, exceptions)
**Depends on**: T4
**Reuses**: `FocusService` lock-and-view pattern, `DarumaProblemType`
**Requirement**: MOVE-02, MOVE-04, MOVE-05, MOVE-06

**Done when**:

- [x] Checks listed green; role/auth tests cover the new route

**Tests**: integration
**Gate**: quick

---

### T6: Scheduling through Claude

**What**: `AgendaService` schedule/editOccurrence/editSeriesFrom/remove/setHabitTime with bounds; `AgendaTools`
`agendar`, `editar_evento`, `remover_evento`, `horario_habito` with narration. C5-C10, C13.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/AgendaTools.java` (and `AgendaService`, `DarumaToolSet`, `DarumaNarration`)
**Depends on**: T5
**Reuses**: `TrainingTools`, `DarumaToolArguments`
**Requirement**: SER-01, SER-02, SER-03, SER-04, SER-05, SER-06, HAB-02

**Done when**:

- [x] Checks listed green

**Tests**: integration
**Gate**: quick

---

### T7: Moving, planning and reading the agenda through Claude

**What**: `mover_habito`; `planejar_semana` with repeatable days (several routines a day, null clears the day's
training); `ver_semana` returns and narrates each day's blocks and free time. C11, C18, C40.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/mcp/tool/TrainingTools.java` (and `AgendaTools`, `DarumaNarration`)
**Depends on**: T6
**Reuses**: `AgendaService.move`
**Requirement**: SER-07, HAB-07, MOVE-07

**Done when**:

- [x] Checks listed green; phase build green

**Tests**: integration
**Gate**: build

---

### T8: Web types and the move service

**What**: `dtos.ts` agenda types on the week days; `useMoveEvent` (POST, invalidates the week and home) with its MSW
handler; `problems` copy for the new slugs.
**Where**: `daruma/web/src/api/services/useAgendaService.ts` (and `dtos.ts`, `agenda.handlers.ts`)
**Depends on**: None (phase 2)
**Reuses**: `useWeekService`, `buildMutationOptions`
**Requirement**: MOVE-02

**Done when**:

- [x] Lint and build green

**Tests**: none
**Gate**: quick

---

### T9: AgendaWeek rows

**What**: `AgendaWeek` (seven rows Sunday first, today marked, window bar with block segments, "livre <h>h<mm>" or
"Não cabe: passa <h>h<mm>") with stories (normal, overloaded, empty week).
**Where**: `daruma/web/src/features/week/components/AgendaWeek.tsx` (and its story)
**Depends on**: T8
**Reuses**: `Panel`, `Text`, `Icon`
**Requirement**: WEEK-01, WEEK-02, WEEK-03

**Done when**:

- [x] Stories render; lint green

**Tests**: unit
**Gate**: quick

---

### T10: DayView

**What**: `DayView` full screen: back control, planned/free, "Sem horário" strip, timeline of the window with blocks
by lanes (name, start, end, colour by type or habit), done marks, the day's records, "Mover" on movable blocks; stories
(normal, overlap, untimed, past day).
**Where**: `daruma/web/src/features/week/components/DayView.tsx` (and its story)
**Depends on**: T9
**Reuses**: `Panel`, `Text`, `Icon`
**Requirement**: DAY-01, DAY-02, DAY-03, DAY-04, DAY-05

**Done when**:

- [x] Stories render; lint green

**Tests**: unit
**Gate**: quick

---

### T11: MoveSheet and the Daruma's reply

**What**: `MoveSheet` (the movable days as buttons, Cancelar) and `DialogBox` ("<Hábito> <dia>, então. Combinado.")
with stories.
**Where**: `daruma/web/src/features/week/components/MoveSheet.tsx` (and `DialogBox.tsx`, stories)
**Depends on**: T10
**Reuses**: existing sheet/dialog primitives
**Requirement**: MOVE-01, MOVE-03

**Done when**:

- [x] Stories render; lint green

**Tests**: unit
**Gate**: quick

---

### T12: The agenda tab

**What**: `WeekPage`/`WeekView` wiring: tab label "Agenda"; rows → day full screen → back to the same week; Mover →
sheet → `useMoveEvent` → reply and the week; empty and load-error states; goals and summary kept; `AgendaPanel` and
`weekGrid` removed. C19, C21, C22, C24-C29, C31, C33, C36.
**Where**: `daruma/web/src/features/week/WeekPage.tsx` (and `WeekView.tsx`, `WeekPage.test.tsx`, copy)
**Depends on**: T11
**Reuses**: `WeekNav`, `SummaryPanel`, `weekFixture`
**Requirement**: WEEK-01, WEEK-02, WEEK-03, WEEK-05, WEEK-06, WEEK-07, WEEK-08, DAY-01, DAY-02, DAY-04, DAY-06, MOVE-03

**Done when**:

- [x] Checks listed green

**Tests**: integration
**Gate**: quick

---

### T13: Release

**What**: `daruma/web/package.json` prerelease bump in its own `chore(release)` commit.
**Where**: `daruma/web/package.json`
**Depends on**: T12
**Reuses**: -
**Requirement**: -

**Done when**:

- [x] Phase build green

**Tests**: none
**Gate**: build

---

## Checks

**C1** - A game day's week runs from the Sunday on or before it to the Saturday after it (Friday 11/12 is in 06/12-12/12) (WK-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekRunsFromSundayToSaturday' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - Training goal, folgas earned and used and good-week streaks count over Sunday-to-Saturday weeks; the golden v9 entry passes (WK-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenValuesUnderRulesV9' -Dsurefire.failIfNoSpecifiedTests=true

**C3** - Workouts on a Sunday and the next Saturday count 2/2 for one week; a Monday-start split would have read 1 and 1 (WK-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#pastRecordsRegroupIntoSundayWeeks' -Dsurefire.failIfNoSpecifiedTests=true

**C4** - On a Saturday the week payload carries the summary of the week ending that day and the note "Domingo começa uma semana nova." (WK-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdayShowsTheWeekSummaryAndTheSundayNote' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C5** - agendar with weekdays seg-sex stores a series that shows on those weekdays from its start date, not before (SER-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarStoresAWeeklySeries' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C6** - agendar with a date stores a single activity on that date only (SER-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarOnADateStoresASingleActivity' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C7** - Editing or cancelling one occurrence changes only that date; the next week's occurrence is unchanged (SER-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#editingOneOccurrenceKeepsTheSeries' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C8** - Changing a series from a date keeps the earlier occurrences with the old time; ending it removes later ones only (SER-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingASeriesFromADateKeepsEarlierOccurrences' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C9** - Duration 4 or 961, start 09:10, an empty or 61-character name are refused with 422 naming the field (SER-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#refusesOutOfBoundsActivities' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C10** - A type other than Trabalho, Compromisso, Estudo, Lazer is refused (SER-06, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#acceptsOnlyTheFourTypes' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C11** - ver_semana returns each block with name, type, start, end and whether it is a series (SER-07, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#verSemanaListsEachBlock' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C12** - A planned workout or scheduled reading without its own time takes the habit time; without any time it is untimed (HAB-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#habitBlocksTakeTheHabitTime' -Dsurefire.failIfNoSpecifiedTests=true

**C13** - Changing a habit block's time or duration for one date through Claude changes only that date (HAB-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingAHabitBlockForOneDate' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C14** - Sessions of 60, 70, 70, 80, 70 min give a 70-min block; no session gives 60; only the routine's last 5 count (HAB-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#workoutDurationIsTheMeanOfTheLastFiveSessions' -Dsurefire.failIfNoSpecifiedTests=true

**C15** - A reading block takes 30 min unless a duration was set (HAB-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingTakesThirtyMinutesUnlessSet' -Dsurefire.failIfNoSpecifiedTests=true

**C16** - Reading shows only on days it is scheduled, as a series or a single (HAB-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingShowsOnlyWhenScheduled' -Dsurefire.failIfNoSpecifiedTests=true

**C17** - A duration set by the player wins over the history (HAB-06, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aDurationSetByThePlayerWins' -Dsurefire.failIfNoSpecifiedTests=true

**C18** - planejar_semana with two routines on one day keeps both, each its own block (HAB-07, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#planejarSemanaKeepsTwoWorkoutsOnADay' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C19** - The agenda tab shows seven rows Sunday first with today marked (WEEK-01, AC 1)
Proof: run daruma | ✓ WeekPage > shows the seven days Sunday first with today marked

**C20** - Window 07:00-00:00 with 9 h work, 70 min workout and 30 min reading gives 380 free minutes; overlaps count once; a block past the window counts only inside it (WEEK-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheWindowMinusPlannedBlocks' -Dsurefire.failIfNoSpecifiedTests=true

**C21** - A row shows "livre 6h20" for 380 free minutes (WEEK-02, AC 2)
Proof: run daruma | ✓ WeekPage > shows the free time per day

**C22** - A day planned 60 min over its window reports 60 over and the row shows "Não cabe: passa 1h00" (WEEK-03, AC 3)
Proof: run daruma | ✓ WeekPage > shows Não cabe when the plan exceeds the day

**C23** - The character state is identical with and without planned blocks that were not done (WEEK-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#plannedBlocksNotDoneChangeNothing' -Dsurefire.failIfNoSpecifiedTests=true

**C24** - The next and previous week controls show that week's rows (WEEK-05, AC 5)
Proof: run daruma | ✓ WeekPage > moves to the next week

**C25** - A week with no activity and no habit shows the empty message (WEEK-06, AC 6)
Proof: run daruma | ✓ WeekPage > shows the empty message

**C26** - A load failure shows "Não deu para carregar a agenda." and "Tentar de novo" refetches (WEEK-07, AC 7)
Proof: run daruma | ✓ WeekPage > shows the load error with retry

**C27** - The week's goals stay on the agenda tab (WEEK-08, AC 8)
Proof: run daruma | ✓ WeekPage > keeps the week goals

**C28** - Tapping a row opens the day full screen with back, planned and free time and the timeline (DAY-01, AC 1)
Proof: run daruma | ✓ WeekPage > opens a day full screen

**C29** - Each block shows its name, start and end on the day (DAY-02, AC 2)
Proof: run daruma | ✓ WeekPage > shows each block with its name and times

**C30** - The n-th workout block is done with n sessions that day; reading is done with a reading that day (DAY-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aHabitBlockIsDoneWhenRecorded' -Dsurefire.failIfNoSpecifiedTests=true

**C31** - The day shows its night, check-in, workouts and pages (DAY-04, AC 4)
Proof: run daruma | ✓ WeekPage > shows the records of the day

**C32** - Overlapping blocks get lanes 0 and 1 of 2; a block after them gets one lane (DAY-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#overlappingBlocksShareLanes' -Dsurefire.failIfNoSpecifiedTests=true

**C33** - Back returns to the week that was shown (DAY-06, AC 6)
Proof: run daruma | ✓ WeekPage > returns to the same week

**C34** - A movable block offers today to Saturday except its own day; a past or done block is not movable (MOVE-01, AC 1; MOVE-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#movableDaysRunFromTodayToSaturday' -Dsurefire.failIfNoSpecifiedTests=true

**C35** - POST moves a series occurrence and a single to the picked day at the same time (MOVE-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movesAnOccurrenceToTheDayAtTheSameTime' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C36** - After a move the page shows "Treino sáb, então. Combinado." and the week (MOVE-03, AC 3)
Proof: run daruma | ✓ WeekPage > shows the Daruma reply after a move

**C37** - Moving onto a day with a planned workout keeps both (MOVE-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movingOntoADayWithAWorkoutKeepsBoth' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C38** - Moving a past or done block, or to a day outside today..Saturday, answers 409 move-not-allowed (MOVE-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#refusesPastOrDoneBlocks' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C39** - The week's goal and folgas are unchanged after a move (MOVE-06, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aMoveKeepsGoalsAndFolgas' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C40** - mover_habito applies the same refusals (MOVE-07, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#moverHabitoAppliesTheSameRefusals' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C41** - Two moves of the same block with the same version: one applies, the other answers 409 (Edge case: concurrent moves)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#concurrentMoveIsRefused' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C42** - A series starting on a Wednesday shows from Wednesday only (Edge case: mid-week series)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aSeriesShowsFromItsStartDate' -Dsurefire.failIfNoSpecifiedTests=true

**C43** - agendar_habito schedules reading as a weekly series or on one date, at the habit time (HAB-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarHabitoSchedulesReading' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C44** - The day timeline stretches to show a block before or after the awake window (DAY-02, verification finding 2)
Proof: run daruma | ✓ agendaLayout > stretches the timeline to show blocks before and after the awake window

**C45** - A retried agendar or agendar_habito with the same key stores nothing more and answers the stored result (Implicit: idempotency)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRetriedCallWithTheSameKeyStoresNothingMore' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C46** - A refused move (409 or 404) refreshes the week on screen (design Error Handling)
Proof: run daruma | ✓ WeekPage > refreshes the week after a refused move

**C47** - A later week's block offers every day of its own week, Sunday to Saturday, except its own (MOVE-08, AC 8)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#movableDaysRunFromTodayToSaturday' -Dsurefire.failIfNoSpecifiedTests=true

---

## Handoff

**Settled mid-build:** none
**Dispatched:** B1 (T1-T3, Sonnet) at ea93099d, returned; B2 (T4-T7, Sonnet) at a78f017f, returned (+ ed12728e reading gap, C43); B3 (T8-T13, Sonnet) at ed12728e, returned; Verifier (Opus) at the proofs commit after f6873811
**Walked:** 2026-12-12 on the e2e stack (`e2e/stack/compose.yml`, `DOCKER_CONTEXT=desktop-linux`, chromium 390x844, new account via sign-up, agenda seeded by SQL: Trabalho seg-sex 09:00-18:00 series, Treino B next Tuesday 18:30 70 min, reading series seg/qua/sex at the 22:00 habit time, a Viagem single next Wednesday 07:00-17:00). Agenda tab: seven rows Sunday first, today marked, weekdays "livre 8h00", weekend "livre 17h00". Next week: Tue "livre 6h50", Wed "livre 5h30" (the Viagem overlaps work and counts once). Tapping "ter 15" opens the day full screen: Trabalho 09:00-18:00, Treino B 18:30-19:40, "planejado 10h10 livre 6h50", "nada registrado". "Mover" opened the sheet; picking qui showed "Treino qui, então. Combinado." and the week with the block on Thursday. Found and fixed while walking: a later week's block offered no "Mover" (ae3c0f1a); the Saturday note showed on next week too (7a351c73). Not walked: "Não cabe" (fires only with untimed blocks under the approved overlap/clipping rule - raised with Lucas), scheduling through Claude (covered by AgendaToolsIT). Screenshots: `e2e/test-results/walk-agenda-*.png` (not committed).
