# Daruma: agenda verification

**Verdict**: PASS
**Proofs**: `proofs.md` at c4ed64a5
**Verifier**: independent sub-agent (author != verifier)

Diff read: `git diff ea93099d..c4ed64a5 -- daruma/`; round 2 read the fix commits c77aaddb..7a351c73 (HEAD dc841abd); round 3 read 65e4ade7 and d61be853 (HEAD cb83cfc2). Own examples run at HEAD as throwaway tests (removed afterwards):
`AgendaEngine.day` with a 73-min and a 72-min history (75 and 70: rounding right), a block today on Saturday
(movable with no days), a 05:30 workout and a 23:15 reading against a 07:00-23:00 window (planned 0, both
outside), five blocks in a lane chain (lanes right), an empty day woken 10:00 with next wake 04:00 (window
600-1260); `placeBlock` on the 05:30 block (height 0).

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `WeekEngineTest#aWeekRunsFromSundayToSaturday` | yes - Fri 11/12, Sun 06/12, Sat 12/12 and Sun 13/12 pinned |
| C2 | `CharacterEngineGoldenTest#goldenValuesUnderRulesV9` | yes - snapshot changes with a Monday cut (e.g. "dias livres qui, sex, sáb"); the rebased `WeekEngineTest` folga/streak tests on Sunday weeks back it |
| C3 | `WeekEngineTest#pastRecordsRegroupIntoSundayWeeks` | yes - Sunday + Saturday sessions count 2 in one week, 0 in the next |
| C4 | `WeekIT#saturdayShowsTheWeekSummaryAndTheSundayNote` | yes - Saturday has the note and the summary of its own week; Sunday does not |
| C5 | `AgendaToolsIT#agendarStoresAWeeklySeries` | yes - Mon/Tue before the start date empty, Wed-Fri and the next week shown |
| C6 | `AgendaToolsIT#agendarOnADateStoresASingleActivity` | yes |
| C7 | `AgendaToolsIT#editingOneOccurrenceKeepsTheSeries` | yes |
| C8 | `AgendaToolsIT#changingASeriesFromADateKeepsEarlierOccurrences` | yes |
| C9 | `AgendaToolsIT#refusesOutOfBoundsActivities` | partly - refuses 4, 961, 09:10, blank and 61 chars, but never shows 5, 960 or a 60-char name accepted, so a bound shifted inward passes (finding 8) |
| C10 | `AgendaToolsIT#acceptsOnlyTheFourTypes` | yes |
| C11 | `AgendaToolsIT#verSemanaListsEachBlock` | yes |
| C12 | `AgendaEngineTest#habitBlocksTakeTheHabitTime` | yes |
| C13 | `AgendaToolsIT#changingAHabitBlockForOneDate` | yes |
| C14 | `AgendaEngineTest#workoutDurationIsTheMeanOfTheLastFiveSessions` | partly - holds "last 5" (the 100 outside the window would give 75) and the 60 default, but every mean is a multiple of 5, so dropping the rounding passes (finding 8) |
| C15 | `AgendaEngineTest#readingTakesThirtyMinutesUnlessSet` | yes |
| C16 | `AgendaEngineTest#readingShowsOnlyWhenScheduled` | yes |
| C17 | `AgendaEngineTest#aDurationSetByThePlayerWins` | yes - own duration over history and habit duration over history |
| C18 | `AgendaToolsIT#planejarSemanaKeepsTwoWorkoutsOnADay` | yes |
| C19 | `WeekPage.test.tsx` `shows the seven days Sunday first with today marked` | yes |
| C20 | `AgendaEngineTest#freeTimeIsTheWindowMinusPlannedBlocks` | yes - 380, overlap once, 23:30-00:30 counts 30 |
| C21 | `WeekPage.test.tsx` `shows the free time per day` | yes |
| C22 | `WeekPage.test.tsx` `shows Não cabe when the plan exceeds the day` | yes (engine side in `anOverloadedDayReportsHowMuchPassesTheWindow`, outside the checks) |
| C23 | `CharacterEngineTest#plannedBlocksNotDoneChangeNothing` | yes - the undone blocks are today's only, but the engine reads the agenda only through `plans` (suggestions), so a past undone block cannot reach a value either |
| C24 | `WeekPage.test.tsx` `moves to the next week` | yes |
| C25 | `WeekPage.test.tsx` `shows the empty message` | yes (no assertion that the message is absent on a planned week) |
| C26 | `WeekPage.test.tsx` `shows the load error with retry` | yes |
| C27 | `WeekPage.test.tsx` `keeps the week goals` | yes |
| C28 | `WeekPage.test.tsx` `opens a day full screen` | yes |
| C29 | `WeekPage.test.tsx` `shows each block with its name and times` | yes - only for blocks inside the window (finding 2) |
| C30 | `AgendaEngineTest#aHabitBlockIsDoneWhenRecorded` | yes - holds the count rule it names (finding 6 on what the rule does) |
| C31 | `WeekPage.test.tsx` `shows the records of the day` | yes |
| C32 | `AgendaEngineTest#overlappingBlocksShareLanes` | yes |
| C33 | `WeekPage.test.tsx` `returns to the same week` | yes |
| C34 | `AgendaEngineTest#movableDaysRunFromTodayToSaturday` | yes - round 2 (ae3c0f1a): a later week's block offers its own week (13/12 to 19/12 but its day), a Saturday block on Saturday has no day and is not movable; the criterion text still says "today to Saturday" (finding 10) |
| C35 | `AgendaMoveIT#movesAnOccurrenceToTheDayAtTheSameTime` | yes - series occurrence (own 19:30) and single (habit 18:00) |
| C36 | `WeekPage.test.tsx` `shows the Daruma reply after a move` | yes |
| C37 | `AgendaMoveIT#movingOntoADayWithAWorkoutKeepsBoth` | yes |
| C38 | `AgendaMoveIT#refusesPastOrDoneBlocks` | yes |
| C39 | `AgendaMoveIT#aMoveKeepsGoalsAndFolgas` | yes |
| C40 | `AgendaToolsIT#moverHabitoAppliesTheSameRefusals` | yes |
| C41 | `AgendaMoveIT#concurrentMoveIsRefused` | partly - holds for a single event only; the same race on a series occurrence answers 404 (finding 1) |
| C42 | `AgendaEngineTest#aSeriesShowsFromItsStartDate` | yes |
| C43 | `AgendaToolsIT#agendarHabitoSchedulesReading` | yes |
| C44 | `agendaLayout.test.ts` `stretches the timeline to show blocks before and after the awake window` | yes - a 05:30-06:30 and a 00:15-00:45 block get their real top and height, the range and hour marks stretch |
| C45 | `AgendaToolsIT#aRetriedCallWithTheSameKeyStoresNothingMore` | yes - same key twice on series, single, reading series and reading date: identical reply, 2 + 2 rows; a new key stores a third |
| C46 | `WeekPage.test.tsx` `refreshes the week after a refused move` | yes - a 409 shows its detail and the week is read again (404 takes the same `isStaleMove` path, not exercised) |
| C47 | `AgendaEngineTest#movableDaysRunFromTodayToSaturday` | yes - a block on Mon 14/12 seen on Wed 09/12 offers exactly 13/12 and 15/12-19/12; a same-week block still starts at today |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1. Medium - a second (stale or concurrent) move of a series occurrence answers 404 `event-not-found`, not 409; the web shows the generic error | `AgendaMoveService.java:100-111`: the series path ignores `version` and looks for an un-overridden occurrence on `day`; after the first move inserts the override the lookup is empty and throws `EventNotFoundException`. Scenario: Treino B (Friday series) open on two tabs, moved to Saturday on one, then on the other: 404 and "erro desconhecido" instead of the edge case's 409. C41 exercises a single only | when the occurrence on `day` is already overridden (or the series version differs), refuse with `MoveNotAllowedException`; add the series case to C41 | c77aaddb - `AgendaMoveIT#concurrentMoveIsRefused` now moves a series occurrence twice and the second answers 409 (C41) |
| 2. Medium - the day timeline hides blocks outside the awake window | `agendaLayout.ts:55-66` `placeBlock` clips to the window and gives height 0 (probe: 05:30-06:30 with window from 07:00 gives `{top:0,height:0}`); a movable one gets 48 px pinned at the edge. Scenario: wake target 07:00 and a 05:30 workout, or next wake 06:00 (bedtime 23:00) and reading at 23:15: once done or past, the block is not drawn, against DAY-02 "place each block on the timeline at its start time" | draw blocks outside the window (extend the timeline or list them beside it) instead of a 0-height item; a test with a block before wake | c1b92449 - C44 `agendaLayout > stretches the timeline to show blocks before and after the awake window` |
| 3. Medium - `agendar` and `agendar_habito` take no idempotency key, so a retried call duplicates the series or the activity | spec Implicit dimensions: "Scheduling through Claude takes the idempotency key the other records use"; `AgendaTools.java:53` `SCHEDULE_SCHEMA` and `:85` `READING_SCHEMA` have no `chave`, `AgendaService.schedule` inserts unconditionally. Scenario: Claude retries "Trabalho seg-sex" after a timeout: two series, every weekday 9 h counted once (overlap) but listed twice and both must be ended | take `chave` like `registrar_treino` and answer the stored row on a repeat; an IT that sends the same key twice | 04f61d14 - C45 `AgendaToolsIT#aRetriedCallWithTheSameKeyStoresNothingMore` |
| 4. Low - the targets screen still says the goals start on Monday | `daruma/web/src/copy/pt-BR.ts:417` `Metas salvas. Valem a partir de segunda, ${monday}.` while `ProfileService.setTargets` now defaults `effectiveFrom` to the Sunday (`NightClock.weekOf`); also the `dtos.ts:636` comment. Scenario: saving targets on Wed 09/12 reads "a partir de segunda, 06/12" (06/12 is a Sunday) | "Valem a partir de domingo, …" (or "do início da semana") | 1a532cde - `ProfilePage` test pins "Valem a partir de domingo, 06/12." |
| 5. Low - on the week's last day a block of today is "movable" with nowhere to go | `AgendaEngine.java:117-120` sets `movable` from the range only; on Saturday `movableDays` is empty (probe: `movable=true days=[]`), so `DayView` shows "Mover" and `MoveSheet` opens with no day | require a non-empty `movableDays` for `movable` | 9db00af5 - C34 `movableDaysRunFromTodayToSaturday` asserts a Saturday block has no days and is not movable |
| 6. Low - with two workouts on a day, the done mark ignores which routine was done | `AgendaEngine.java:114-116` marks the n-th block by session count; sessions carry `routineCode`. Scenario: Friday Treino A 08:00 and Treino B 18:00, only B recorded: A shows done and B shows "Mover" though it was done; `HomeResponse` and `DailyQuestions` also read only `routines.get(0)` | match sessions to blocks by routine first, then by order for sessions without one | 9db00af5 - C30 `aHabitBlockIsDoneWhenRecorded` asserts only B recorded marks B, and a session without routine falls back to order |
| 7. Low - a refused move does not refresh the agenda, and a 404 shows the generic error | design Error Handling: "Toast; the week refreshes"; `useRecordMutation` invalidates only on success and `recordErrorMessage` maps only 409/422 to the problem copy. `agendaHandlers.moveRefused` is used by no test. Scenario: a block moved by Claude meanwhile: the sheet shows the error, Cancel returns to the stale day with the same block still offering "Mover" | invalidate the week on a 409/404 from the move and test the refusal path | fc48ae50 - C46 `WeekPage > refreshes the week after a refused move` |
| 8. Low - two checks prove their rule on the easy side only | C14: means of exactly 70 never exercise "rounded to 5"; C9: only out-of-range values, no accepted 5, 960, 60-char name or 09:15 start (the code is right today: probes gave 73 to 75, 72 to 70) | add a non-multiple mean to C14 and the accepted edges to C9 | 04f61d14 - C14 `workoutDurationIsTheMeanOfTheLastFiveSessions` (67 to 65, 68 to 70); C9 `refusesOutOfBoundsActivities` accepts 5, 960, a 60-char name and 09:15 |
| 9. Low - since 9db00af5 a session of an unplanned routine finishes no block | `AgendaEngine.java` `trainingDone`: a session with a routine only matches a block of that routine, and a session with a routine never falls back to order. Scenario: Treino A planned on Friday, the player records routine C that day: the week goal counts it but the block stays not done and offers "Mover", so A can be planned again for Saturday. Before the fix the count marked it done; DAY-03 says a block is done "when that habit was recorded on that day" | after matching by routine, let leftover sessions (any routine) finish the remaining open workout blocks in order; a test with an unplanned routine | 65e4ade7 - C30 |
| 10. Low - ae3c0f1a widens "Mover" beyond the approved criterion without amending the spec | MOVE-01 and C34 still read "the days from today to Saturday"; a block of a later week now moves within its own week (`AgendaEngine.movableDays`). The behaviour came from the walk and is reasonable, but no criterion or check text names it | append a criterion (new ID) for moving a later week's block within its week, or record the departure with the user's confirmation, and update C34's text | ae3c0f1a, d61be853 - C47 (MOVE-08) |
