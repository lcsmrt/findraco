# daruma-agenda proofs

**HEAD**: 7a351c73
**Tree**: dirty - e2e/tests/walk-agenda.spec.ts
**Shell**: /bin/sh
**Result**: 48 pass, 0 fail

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
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#habitBlocksTake` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingAHabi` | pass |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#workoutDuration` | pass |
| C15 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingTakesThi` | pass |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingShowsOnl` | pass |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aDurationSetByT` | pass |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#planejarSeman` | pass |
| C19 | `run daruma / ✓ WeekPage > shows the seven days Sunday first with today marked` | pass |
| C20 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheWi` | pass |
| C21 | `run daruma / ✓ WeekPage > shows the free time per day` | pass |
| C22 | `run daruma / ✓ WeekPage > shows Não cabe when the plan exceeds the day` | pass |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#plannedBlock` | pass |
| C24 | `run daruma / ✓ WeekPage > moves to the next week` | pass |
| C25 | `run daruma / ✓ WeekPage > shows the empty message` | pass |
| C26 | `run daruma / ✓ WeekPage > shows the load error with retry` | pass |
| C27 | `run daruma / ✓ WeekPage > keeps the week goals` | pass |
| C28 | `run daruma / ✓ WeekPage > opens a day full screen` | pass |
| C29 | `run daruma / ✓ WeekPage > shows each block with its name and times` | pass |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aHabitBlockIsDo` | pass |
| C31 | `run daruma / ✓ WeekPage > shows the records of the day` | pass |
| C32 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#overlappingBloc` | pass |
| C33 | `run daruma / ✓ WeekPage > returns to the same week` | pass |
| C34 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#movableDaysRunF` | pass |
| C35 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movesAnOccurre` | pass |
| C36 | `run daruma / ✓ WeekPage > shows the Daruma reply after a move` | pass |
| C37 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movingOntoADay` | pass |
| C38 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#refusesPastOrD` | pass |
| C39 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aMoveKeepsGoal` | pass |
| C40 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#moverHabitoAp` | pass |
| C41 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#concurrentMove` | pass |
| C42 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aSeriesShowsFro` | pass |
| C43 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarHabito` | pass |
| C44 | `run daruma / ✓ agendaLayout > stretches the timeline to show blocks before and after the awake window` | pass |
| C45 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRetriedCallW` | pass |
| C46 | `run daruma / ✓ WeekPage > refreshes the week after a refused move` | pass |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 0ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > fewer than three months read as text 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > the same division in every month reads stable 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > each column keeps its month's slot and its position as height 0ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 1ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms
 ✓ |unit| src/lib/duration.test.ts > formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h 2ms
 ✓ |unit| src/lib/duration.test.ts > withUnit > joins number and unit with a no-break space 0ms
 ✓ |unit| src/lib/duration.test.ts > nightDuration > counts a night across midnight and one inside the same day 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms

 Test Files  66 passed (66)
      Tests  284 passed (284)
   Start at  01:06:00
   Duration  14.96s (transform 1.16s, setup 8.33s, collect 6.35s, tests 16.81s, environment 30.51s, prepare 3.24s)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test '-Dtest=WeekEngineTest#aWeekRunsFromSund` - exit 0

```
(no output)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=WeekIT#saturdayShowsTheWeek` - exit 0

```
2026-12-12T01:06:41.956-03:00  INFO 2284511 --- [           main] [2e749b12-4504-4659-9418-e0662f10f15c] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 18ms userId=player-move-stale planId=-
2026-12-12T01:06:41.972-03:00  INFO 2284511 --- [           main] [d73ad163-7efd-461f-8722-93af14f49363] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 13ms userId=player-move-stale planId=-
2026-12-12T01:06:42.000-03:00  INFO 2284511 --- [           main] [bb0ec934-accc-4a21-affe-59d82de719d9] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 22ms userId=player-move-stale planId=-
2026-12-12T01:06:42.021-03:00  INFO 2284511 --- [           main] [11c7485c-0712-426d-9fc6-89b83cb2c1c3] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 409 17ms userId=player-move-stale planId=-
2026-12-12T01:06:42.056-03:00  INFO 2284511 --- [           main] [b691c3cd-4ebc-41c7-9395-ff18af0535f0] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 30ms userId=player-move-stale planId=-
2026-12-12T01:06:42.102-03:00  INFO 2284511 --- [           main] [9f109430-5053-44fb-9b8a-a8055c3ca826] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 40ms userId=player-move-stale planId=-
2026-12-12T01:06:42.167-03:00  INFO 2284511 --- [           main] [c5c180b9-4ace-4a2d-9757-351ad6ee8e3d] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 23ms userId=player-move-both planId=-
2026-12-12T01:06:42.199-03:00  INFO 2284511 --- [           main] [d25bd8ef-a50a-4ca4-ab7c-bb5eca1c2777] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 28ms userId=player-move-both planId=-
2026-12-12T01:06:42.225-03:00  INFO 2284511 --- [           main] [521ffa64-1ab6-467e-9237-873e8f8b930e] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 22ms userId=player-move-both planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
