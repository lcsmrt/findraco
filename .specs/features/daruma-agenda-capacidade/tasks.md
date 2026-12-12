# Daruma Agenda Capacity Tasks

**Approved**: 2026-12-12 - user: "Tá, pode seguir então, depois a gente faz a parte 2. Manda bala, pai."

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-lcs-sdd` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Spec**: `.specs/features/daruma-agenda-capacidade/spec.md` (approved 2026-12-12)
**Design**: `.specs/features/daruma-agenda-capacidade/design.md`
**Status**: Ready
**Build**: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true; cd daruma/web && pnpm lint && pnpm build
**Run daruma**: cd daruma/web && pnpm exec vitest run --project=unit --project=storybook --reporter=verbose

**Proofs:** backend proofs select one test method (`-Dtest='Class#method'` / `-Dit.test='Class#method'`); daruma-web
proofs read the `Run daruma` output `✓ <describe> > <it>`. A worker that renames a test updates its check in the same commit.

**Constraints:**

- 7.5 GB RAM: never two test runners at once. Docker: `DOCKER_CONTEXT=desktop-linux`.
- Never push, never touch `main`. Branch `feat/daruma-agenda-capacidade`.
- Never stage `.specs/features/movement-review/`, `.specs/features/neutral-categories/`, `.specs/LESSONS.md`, `.specs/lessons.json`.
- Lean tests: only the tests the Checks name, plus existing tests the change breaks.
- No `@SuppressWarnings`, `eslint-disable`, `@ts-ignore`.
- `CharacterPerformanceIT` stays green.

---

## Test Coverage Matrix

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| `character.model` engine | unit (`*Test`) | The criteria the Checks assign | `daruma/api/src/test/java/**/*Test.java` | `./mvnw -B -q test -Dtest='<Class>#<method>'` |
| Agenda services, tools, history, responses | integration (`*IT`) | One IT per rule the Checks assign | `daruma/api/src/test/java/**/*IT.java` | `./mvnw -B -q verify -Dit.test='<Class>#<method>' -Dsurefire.skip=true` |
| Migration | integration (existing migration ITs) | V11 applies; existing rows seeded | `DarumaMigrationsIT` | Build |
| daruma-web utils | unit | The Checks | `daruma/web/src/**/*.test.ts` | Run daruma |
| Release (e2e copy, package version) | none | Build and the existing e2e | - | Build |
| daruma-web presentational | story per state | One story per state; play asserts the Checks | `daruma/web/src/**/*.stories.tsx` | Run daruma |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | A task that is not the last of its phase | Backend: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dtest='<touched>*Test' -Dit.test='<touched>*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false`; web: `cd daruma/web && pnpm exec vitest related --run <changed files> && pnpm lint` |
| Build | Last task of each phase | Phases 1-2: `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B verify`; phase 3: `cd daruma/web && pnpm lint && pnpm build && pnpm test` |

---

## Execution Plan

| Batch | Phases | Tasks | Model | Why |
| ----- | ------ | ----- | ----- | --- |
| B1 | 1-2 | T1-T6 | Sonnet | Engine, tools and history; rules fixed in design |
| B2 | 3 | T7-T10 | Sonnet | daruma-web follows the contract |
| Verifier | - | after T10 | Opus | Author ≠ verifier |

### Phase 1: Engine

**Tier**: core

```
T1 → T2 → T3
```

### Phase 2: Tools, history and contract

**Tier**: core

```
T3 → T4 → T5 → T6
```

### Phase 3: daruma-web

**Tier**: mechanical

```
T6 → T7 → T8 → T9 → T10
```

---

## Task Breakdown

### T1: Sleep kind, history table and V11

**What**: V11: kind `sono` in both kind checks, `agenda_changes` (design AD-3) with the seed of existing rows; `AgendaKind.SONO` (habit sleep, title "Sono"); `DarumaMigrationsIT` and `DarumaIsolationIT` expect V11.
**Where**: `daruma/api/src/main/resources/db/daruma/V11__agenda_capacity.sql`, `agenda` and `character.model`
**Depends on**: None
**Reuses**: Existing migration ITs
**Requirement**: Infrastructure for SLEEP-01, HIST-01

**Done when**:

- [x] Existing tests green

**Tests**: migration
**Gate**: quick

---

### T2: Sleep blocks in the engine

**What**: Derived sleep per night and the precedence single > series > derived (AD-1); sleep never movable. C1.
**Where**: `daruma/api/src/main/java/com/lcs/daruma/character/model/AgendaEngine.java`
**Depends on**: T1
**Reuses**: `AgendaEngineTest`
**Requirement**: SLEEP-01

**Done when**:

- [x] C1 green

**Tests**: unit
**Gate**: quick

---

### T3: The 24-hour day, midnight split and clash

**What**: Pieces of D and of D-1 past midnight, free/over/today-from-now/past null, clash (AD-2); `AgendaDayFacts.now`; the week loads the day before its Sunday. C8-C11, C15, C16, C26-C28.
**Where**: `AgendaEngine`, `AgendaDayFacts`, `DayAgenda`
**Depends on**: T2
**Reuses**: `AgendaEngineTest`
**Requirement**: DAY-01, DAY-02, DAY-03, DAY-04, CLASH-02, CLASH-03

**Done when**:

- [x] C8, C9, C10, C11, C15, C16, C26, C27, C28 green

**Tests**: unit
**Gate**: build

---

### T4: Sleep tools

**What**: `horario_sono`, `remover_sono`, 422 `sleep-series-required` on `remover_evento` of a sono series, sleep refused by the move service; problem copy. C2-C7.
**Where**: `agenda/service/AgendaService.java`, `AgendaMoveService`, `mcp/tool/AgendaTools.java`, `AgendaExceptions`
**Depends on**: T3
**Reuses**: `AgendaToolsIT`, `AgendaMoveIT`
**Requirement**: SLEEP-02, SLEEP-03, SLEEP-04, SLEEP-05, SLEEP-06, SLEEP-07

**Done when**:

- [x] C2, C3, C4, C5, C6, C7 green

**Tests**: integration
**Gate**: quick

---

### T5: Change history

**What**: `AgendaRepository` writes a change on every mutation; `AgendaHistory.planAt`; account export includes the history. C22-C25.
**Where**: `agenda/repository/AgendaRepository.java`, `agenda/model/AgendaHistory.java`
**Depends on**: T4
**Reuses**: `AgendaHistoryIT` (new)
**Requirement**: HIST-01, HIST-02, HIST-03, HIST-04

**Done when**:

- [x] C22, C23, C24, C25 green

**Tests**: integration
**Gate**: quick

---

### T6: Week contract and narration

**What**: `DayAgendaResponse`/`AgendaBlockResponse` per design Contract; `ver_semana` narration reads livre, Não cabe and choque; OpenAPI snapshot. C21.
**Where**: `character/response/WeekResponse.java`, `agenda/response`, `mcp/tool/DarumaNarration.java`
**Depends on**: T5
**Reuses**: `WeekIT`, `DarumaOpenApiSnapshotIT`
**Requirement**: MID-05

**Done when**:

- [x] C21 green

**Tests**: integration
**Gate**: build

---

### T7: 24-hour layout

**What**: `agendaLayout.ts`: the 24-hour bar and timeline positions, the midnight labels; types from the new contract; MSW handlers and story data. C13.
**Where**: `daruma/web/src/features/week/utils/agendaLayout.ts`, `daruma/web/src/api/services`
**Depends on**: T6
**Reuses**: `agendaLayout.test.ts`
**Requirement**: DAY-06

**Done when**:

- [x] C13 green

**Tests**: unit
**Gate**: quick

---

### T8: Week rows

**What**: `AgendaWeek`: 24-hour bar, livre / Não cabe / choque, nothing on a past day; stories per state. C12, C14.
**Where**: `daruma/web/src/features/week/components/AgendaWeek.tsx`
**Depends on**: T7
**Reuses**: `AgendaWeek` stories
**Requirement**: DAY-05, CLASH-01

**Done when**:

- [x] C12, C14 green

**Tests**: story
**Gate**: quick

---

### T9: Day full screen

**What**: `DayView`: timeline 00:00-24:00, clash outline, "continua amanhã" / "vem de ontem", tap shows the whole block. C17-C20.
**Where**: `daruma/web/src/features/week/components/DayView.tsx`
**Depends on**: T8
**Reuses**: `DayView` stories
**Requirement**: MID-01, MID-02, MID-03, MID-04

**Done when**:

- [x] C17, C18, C19, C20 green

**Tests**: story
**Gate**: quick

---

### T10: Release

**What**: e2e agenda test updated to the 24-hour copy; `daruma/web/package.json` prerelease bump in its own `chore(release)` commit.
**Where**: `e2e/tests`, `daruma/web/package.json`
**Depends on**: T9
**Reuses**: Existing e2e
**Requirement**: Release

**Done when**:

- [x] Existing tests green

**Tests**: none
**Gate**: build

---

## Checks

**C1** - A day with wake 07:00 next day has Sono 00:00-07:00 of the next day; with wake 06:00, Sono starts 23:00; no wake target uses 07:00 (SLEEP-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#sleepIsDerivedFromTheNextWakeTarget' -Dsurefire.failIfNoSpecifiedTests=true

**C2** - horario_sono as a series changes every night of its weekdays from its start date, not before (SLEEP-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#horarioSonoSeriesChangesEveryNightFromItsStart' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C3** - horario_sono on one day changes only that night (SLEEP-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#horarioSonoOnOneDayChangesOnlyThatNight' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C4** - A sleep block is never movable: movable false, no movable days, the move endpoint answers 409 move-not-allowed (SLEEP-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aSleepBlockIsNeverMovable' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C5** - remover_sono on one day drops that night's sleep and keeps the next night's (SLEEP-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#removerSonoDropsOneNightOnly' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C6** - remover_evento on a sono series answers 422 sleep-series-required and every night keeps its sleep (SLEEP-06, AC 6)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#removingTheSleepSeriesIsRefused' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C7** - Recording a night at another time leaves that day's sleep block as planned (SLEEP-07, AC 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRecordedNightKeepsThePlannedSleep' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C8** - Free time is 1440 minus the union of timed blocks (an overlap once) minus untimed durations: the spec Friday reads free 380 (DAY-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheDayMinusEveryBlock' -Dsurefire.failIfNoSpecifiedTests=true

**C9** - A block Friday 22:00 to Saturday 02:00 counts 120 minutes on each day (DAY-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aBlockAcrossMidnightCountsItsPartOnEachDay' -Dsurefire.failIfNoSpecifiedTests=true

**C10** - Today at 20:00 with sleep from 23:00 and nothing else reads free 180; a block already past does not count (DAY-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayCountsFromNow' -Dsurefire.failIfNoSpecifiedTests=true

**C11** - A past day has no free minutes (null) and no over minutes (DAY-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aPastDayHasNoFreeTime' -Dsurefire.failIfNoSpecifiedTests=true

**C12** - Untimed blocks longer than the time timed blocks leave free give overMinutes and the row reads "Não cabe: passa 1h30" (DAY-05, AC 5)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/AgendaWeek.stories.tsx > Does Not Fit

**C13** - Each row draws the 24-hour bar with a segment per block at its minute share (DAY-06, AC 6)
Proof: run daruma | ✓ agendaLayout > places a block on the 24-hour bar

**C14** - Trabalho 09:00-18:00 and Consulta 17:00-18:30 mark the day clash and the row reads "choque" (CLASH-01, AC 1)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/AgendaWeek.stories.tsx > Clash

**C15** - Both overlapping blocks carry clash; a third block that does not overlap does not (CLASH-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#overlappingBlocksBothClash' -Dsurefire.failIfNoSpecifiedTests=true

**C16** - Blocks touching end to start, sleep included, mark no clash on the day (CLASH-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#touchingBlocksDoNotClash' -Dsurefire.failIfNoSpecifiedTests=true

**C17** - The day full screen timeline shows hour marks from 00:00 to 24:00 (MID-01, AC 1)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/DayView.stories.tsx > Normal

**C18** - The first day's part of a block across midnight reads "continua amanhã" (MID-02, AC 2)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/DayView.stories.tsx > Continues Tomorrow

**C19** - The second day's part reads "vem de ontem" (MID-03, AC 3)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/DayView.stories.tsx > From Yesterday

**C20** - Tapping a part shows the whole block's start and end (sex 22:00 - sáb 02:00) (MID-04, AC 4)
Proof: run daruma | ✓ |storybook (chromium)| src/features/week/components/DayView.stories.tsx > Whole Block

**C21** - Saturday's sleep after midnight shows on the next week's Sunday in the week payload (MID-05, AC 5)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdaySleepShowsOnNextWeeksSunday' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C22** - Creating, editing, moving, cancelling and removing events and series each keep one change with its moment, before and after (HIST-01, AC 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#everyChangeIsKept' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C23** - The plan of a day is rebuilt as it stood at 00:00 of that day in the player's zone (HIST-02, AC 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#aDaysPlanIsAsItStoodAtMidnight' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C24** - Editing a past day applies the edit and that day's plan still reads the original (HIST-03, AC 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#editingAPastDayKeepsItsPlan' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C25** - No route or tool exposes the change history: the OpenAPI snapshot has no history path and the tool list no history tool (HIST-04, AC 4)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#theHistoryHasNoRouteOrTool' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C26** - A block ending exactly at 24:00 shows on its day only (Edge case 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aBlockEndingAtMidnightStaysOnItsDay' -Dsurefire.failIfNoSpecifiedTests=true

**C27** - Two sleep pieces of one day touching end to start mark no clash (Edge case 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#sleepPiecesTouchingDoNotClash' -Dsurefire.failIfNoSpecifiedTests=true

**C28** - Today after every block reads free as the minutes left to midnight (Edge case 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayAfterEveryBlockIsTheRestOfTheDay' -Dsurefire.failIfNoSpecifiedTests=true

**C29** - Today at 23:45 with the 30-minute Leitura done and sleep from 00:00 reads free 15 and no over minutes; the same reading open reads over 15 (DAY-07, added 2026-12-12 from Verifier finding 1)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayLeavesOutADoneUntimedBlock' -Dsurefire.failIfNoSpecifiedTests=true

**C30** - A workout across midnight finished on its first day reads done on both days' parts (MID story: a block across midnight reads as one thing on both days; added 2026-12-12 from Verifier finding 7)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aFinishedBlockAcrossMidnightIsDoneOnBothDays' -Dsurefire.failIfNoSpecifiedTests=true

**C31** - Two sleep series: the one set last wins from its own start even when it starts earlier than the first (SLEEP-02, AC 2; added 2026-12-12 from Verifier finding 2)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aLaterSleepChangeWinsFromItsOwnStartEvenWhenItStartsEarlier' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C32** - A workout planned at the habit time 18:30, the habit time changed to 19:30 after 00:00: the day's plan reads 18:30 while the agenda reads 19:30 (HIST-02, AC 2; added 2026-12-12 from Verifier finding 3)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#aHabitTimedWorkoutKeepsTheHabitTimeItHadWhenTheDayBegan' -Dsurefire.skip=true -Dfailsafe.failIfNoSpecifiedTests=true

**C33** - Untimed blocks longer than the time timed blocks leave free: the engine reports free 0 and over minutes as the excess (1500 of 1440 reads over 60) (DAY-05, AC 5; added 2026-12-12 from Verifier finding 6, the rule half of C12)
Proof: cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#anOverloadedDayReportsHowMuchPassesTheDay' -Dsurefire.failIfNoSpecifiedTests=true

## Handoff

**Settled mid-build:** B2 (no user words): (1) Check lines C12, C14, C17-C20 name the story lines the storybook project prints (`✓ |storybook (chromium)| <file> > <Story Name>`), since it prints no describe/it. (2) New `sleep` colour token (`--pal-dusk`, README row) for Sono blocks. (3) The e2e specs only assert the Agenda heading and carry no window copy, so T10 changed no e2e file; `pnpm typecheck` in e2e passes. (4) The web has no problem-slug copy map (API detail is shown), so `sleep-series-required` needs no web copy. (5) The week's empty note shows when only Sono blocks are planned. (6) Only a part that crosses midnight is tappable to show the whole block. B1 (no user words; closest to spec and design): (1) the contract change (`DayAgendaResponse`, `AgendaBlockResponse`, OpenAPI snapshot, `ver_semana` narration) landed in T3, not T6, because the phase-1 full build needs it to compile and pass; T6 added C21 and the "Não cabe" narration test. (2) A custom night is named by its evening: `dormir` at or after 12:00 starts on the named day, before 12:00 starts after midnight on the next day; the derived night starts at next wake minus 7 h. (3) Among sono series covering a night the series set last (highest id) wins from its own start (was latest `starts_on`; Verifier finding 2) (then the highest id); older series are not edited. (4) Sleep is refused as an event in every form: `remover_evento` and `editar_evento` on a sono series or single answer 422 `sleep-series-required`; overrides of a sono series are ignored by the engine. (5) A part cut at midnight keeps `day` = the occurrence's day (yesterday's for a "vem de ontem" part), `durationMinutes` = the part's minutes (untimed: the whole), `endMinute` up to 1440, and `end` reads "24:00" at the day's end; a part from yesterday is never movable and shows `done` false. (6) Today's free time counts from `AgendaDayFacts.now` (game day: between 00:00 and 04:00 `now` is past midnight of the game day). (7) `agenda_changes` is seeded at migration time (`at = now()`), so a day before the deploy rebuilds an empty plan; the account export carries the table. (8) `AgendaService.planOn(playerId, day, zone)` returns the day's occurrences as the agenda stood at 00:00; habit times are not resolved into them.
**Dispatched:** B1 (T1-T6, Sonnet) at a2229d4c, returned; B2 (T7-T10, Sonnet) at 9de405d5, returned; Verifier (Opus) at 69917d34, returned FAIL (7 findings, 72c23f07); fix pass (Sonnet) at 72c23f07
**Walked:** not yet
