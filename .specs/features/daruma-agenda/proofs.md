# daruma-agenda proofs

**HEAD**: f6873811
**Tree**: clean
**Shell**: /bin/sh
**Result**: 45 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekRunsFromSund` | pass |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#pastRecordsRegrou` | pass |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdayShowsTheWeek` | pass |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarStores` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarOnADat` | pass (report) |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#editingOneOcc` | pass (report) |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingASeri` | pass (report) |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#refusesOutOfB` | pass (report) |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#acceptsOnlyTh` | pass (report) |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#verSemanaList` | pass (report) |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#habitBlocksTake` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingAHabi` | pass (report) |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#workoutDuration` | pass |
| C15 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingTakesThi` | pass |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingShowsOnl` | pass |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aDurationSetByT` | pass |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#planejarSeman` | pass (report) |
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
| C40 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#moverHabitoAp` | pass (report) |
| C41 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#concurrentMove` | pass |
| C42 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aSeriesShowsFro` | pass |
| C43 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarHabito` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/components/designSystem.test.ts > design system files > the README names every token group, type role and component 1ms
 ✓ |unit| src/appIcon.test.ts > app icon > is 32 by 32 rects on the background colour and the theme colour matches 2ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > picks the sprite of the animal and mood 1ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/lib/duration.test.ts > formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h 1ms
 ✓ |unit| src/lib/duration.test.ts > withUnit > joins number and unit with a no-break space 0ms
 ✓ |unit| src/lib/duration.test.ts > nightDuration > counts a night across midnight and one inside the same day 0ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms

 Test Files  65 passed (65)
      Tests  281 passed (281)
   Start at  00:38:56
   Duration  14.20s (transform 1.01s, setup 7.61s, collect 6.03s, tests 15.92s, environment 28.78s, prepare 3.12s)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test '-Dtest=WeekEngineTest#aWeekRunsFromSund` - exit 0

```
(no output)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=WeekIT#saturdayShowsTheWeek` - exit 0

```
2026-12-12T00:39:35.959-03:00  INFO 2263713 --- [           main] [fcbeda63-bfca-447a-8c19-c2a208b02046] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 20ms userId=player-move-refused planId=-
2026-12-12T00:39:36.019-03:00  INFO 2263713 --- [           main] [1ac729b2-6177-42ad-85fb-17539bcbfe5a] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 21ms userId=player-move-stale planId=-
2026-12-12T00:39:36.045-03:00  INFO 2263713 --- [           main] [921b5d77-9a1f-450e-bc00-50cb30410839] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 23ms userId=player-move-stale planId=-
2026-12-12T00:39:36.067-03:00  INFO 2263713 --- [           main] [e031a3cb-9108-4bdf-82c0-f2725968b7c9] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 409 18ms userId=player-move-stale planId=-
2026-12-12T00:39:36.083-03:00  INFO 2263713 --- [           main] [fda0e6f7-e5b6-4a3e-a965-35bf88fb1d31] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 13ms userId=player-move-stale planId=-
2026-12-12T00:39:36.099-03:00  INFO 2263713 --- [           main] [5debdded-0da8-4689-b2a8-9fdd66307c5d] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 13ms userId=player-move-stale planId=-
2026-12-12T00:39:36.160-03:00  INFO 2263713 --- [           main] [0a43fa92-0a13-4cee-8603-ec758935be63] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 21ms userId=player-move-both planId=-
2026-12-12T00:39:36.205-03:00  INFO 2263713 --- [           main] [af21e859-680a-4e8b-bc4b-eae4367eaa2e] c.l.daruma.shared.web.RequestLogFilter   : POST /api/daruma/agenda/moves 200 41ms userId=player-move-both planId=-
2026-12-12T00:39:36.237-03:00  INFO 2263713 --- [           main] [1f04dcba-ad76-45d3-9212-99ddba288c25] c.l.daruma.shared.web.RequestLogFilter   : GET /api/daruma/week 200 26ms userId=player-move-both planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
