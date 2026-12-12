# daruma-agenda proofs

**HEAD**: 903ac124
**Tree**: clean
**Shell**: /bin/sh
**Result**: 49 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekRunsFromSund` | pass |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#pastRecordsRegrou` | pass |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdayShowsTheWeek` | pass |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarStores` | pass |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarOnADat` | pass |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#editingOneOcc` | pass |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingASeri` | pass |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#refusesOutOfB` | pass |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#acceptsOnlyTh` | pass |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#verSemanaList` | pass |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#habitBlocksTake` | pass (report) |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingAHabi` | pass |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#workoutDuration` | pass (report) |
| C15 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingTakesThi` | pass (report) |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingShowsOnl` | pass (report) |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aDurationSetByT` | pass (report) |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#planejarSeman` | pass |
| C19 | `run daruma / ✓ WeekPage > shows the seven days Sunday first with today marked` | pass |
| C20 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheWi` | pass (report) |
| C21 | `run daruma / ✓ WeekPage > shows the free time per day` | pass |
| C22 | `run daruma / ✓ WeekPage > shows Não cabe when the plan exceeds the day` | pass |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#plannedBlock` | pass |
| C24 | `run daruma / ✓ WeekPage > moves to the next week` | pass |
| C25 | `run daruma / ✓ WeekPage > shows the empty message` | pass |
| C26 | `run daruma / ✓ WeekPage > shows the load error with retry` | pass |
| C27 | `run daruma / ✓ WeekPage > keeps the week goals` | pass |
| C28 | `run daruma / ✓ WeekPage > opens a day full screen` | pass |
| C29 | `run daruma / ✓ WeekPage > shows each block with its name and times` | pass |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aHabitBlockIsDo` | pass (report) |
| C31 | `run daruma / ✓ WeekPage > shows the records of the day` | pass |
| C32 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#overlappingBloc` | pass (report) |
| C33 | `run daruma / ✓ WeekPage > returns to the same week` | pass |
| C34 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#movableDaysRunF` | pass (report) |
| C35 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movesAnOccurre` | pass |
| C36 | `run daruma / ✓ WeekPage > shows the Daruma reply after a move` | pass |
| C37 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movingOntoADay` | pass |
| C38 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#refusesPastOrD` | pass |
| C39 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aMoveKeepsGoal` | pass |
| C40 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#moverHabitoAp` | pass |
| C41 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#concurrentMove` | pass |
| C42 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aSeriesShowsFro` | pass (report) |
| C43 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarHabito` | pass |
| C44 | `run daruma / ✓ agendaLayout > stretches the timeline to show blocks before and after the awake window` | pass |
| C45 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRetriedCallW` | pass |
| C46 | `run daruma / ✓ WeekPage > refreshes the week after a refused move` | pass |
| C47 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#movableDaysRunF` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/recordedNotice.test.ts > nightNotice > has no second line while Energia is sem dados 0ms
 ✓ |unit| src/lib/recordedNotice.test.ts > checkinNotice > writes Fadiga and Estresse 0ms
 ✓ |unit| src/lib/recordedNotice.test.ts > checkinNotice > writes what is known when one of them is missing 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > writes decimals with a comma and at most one place 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > signs a change 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > reads a number typed with a comma or a dot and refuses what is not one 0ms
 ✓ |unit| src/appIcon.test.ts > app icon > is 32 by 32 rects on the background colour and the theme colour matches 3ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 2ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms

 Test Files  66 passed (66)
      Tests  284 passed (284)
   Start at  01:09:34
   Duration  14.64s (transform 1.20s, setup 7.87s, collect 6.29s, tests 16.73s, environment 30.16s, prepare 3.23s)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test '-Dtest=WeekEngineTest#aWeekRunsFromSund` - exit 0

```
(no output)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=WeekIT#saturdayShowsTheWeek` - exit 0

```
2026-12-12T01:10:15.457-03:00  INFO 2289324 --- [           main] [91ca3edb-7cdc-4c39-8b4b-ee32a3b68847] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 11ms userId=player-move-stale planId=-
2026-12-12T01:10:15.474-03:00  INFO 2289324 --- [           main] [7831de2e-065e-48dc-8f5f-c91113414483] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 14ms userId=player-move-stale planId=-
2026-12-12T01:10:15.504-03:00  INFO 2289324 --- [           main] [c46a113a-71b7-4d00-922b-8e137b3178bb] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 25ms userId=player-move-stale planId=-
2026-12-12T01:10:15.520-03:00  INFO 2289324 --- [           main] [8e366399-3f44-4640-993c-2e00b29d8191] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 409 13ms userId=player-move-stale planId=-
2026-12-12T01:10:15.534-03:00  INFO 2289324 --- [           main] [921bb9c8-80be-4b3a-bc7c-6f7d5795d337] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 11ms userId=player-move-stale planId=-
2026-12-12T01:10:15.551-03:00  INFO 2289324 --- [           main] [fb856026-4d4e-42e4-b232-2b049fcfcd1d] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 13ms userId=player-move-stale planId=-
2026-12-12T01:10:15.621-03:00  INFO 2289324 --- [           main] [2f27acda-d5c3-4321-977f-d4970cd7eca2] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 25ms userId=player-move-both planId=-
2026-12-12T01:10:15.652-03:00  INFO 2289324 --- [           main] [60c1df48-02fe-4c8a-b90d-0370e70165ae] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 28ms userId=player-move-both planId=-
2026-12-12T01:10:15.671-03:00  INFO 2289324 --- [           main] [17d3b445-52cc-4acd-ae9d-3788dbe80697] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 15ms userId=player-move-both planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
