# daruma-agenda proofs

**HEAD**: 6004efa7
**Tree**: clean
**Shell**: /bin/sh
**Result**: 48 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#aWeekRunsFromSund` | pass (report) |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='WeekEngineTest#pastRecordsRegrou` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdayShowsTheWeek` | pass (report) |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarStores` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarOnADat` | pass (report) |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#editingOneOcc` | pass (report) |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingASeri` | pass (report) |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#refusesOutOfB` | pass (report) |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#acceptsOnlyTh` | pass (report) |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#verSemanaList` | pass (report) |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#habitBlocksTake` | pass (report) |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#changingAHabi` | pass (report) |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#workoutDuration` | pass (report) |
| C15 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingTakesThi` | pass (report) |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#readingShowsOnl` | pass (report) |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aDurationSetByT` | pass (report) |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#planejarSeman` | pass (report) |
| C19 | `run daruma / ✓ WeekPage > shows the seven days Sunday first with today marked` | pass |
| C20 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheWi` | pass (report) |
| C21 | `run daruma / ✓ WeekPage > shows the free time per day` | pass |
| C22 | `run daruma / ✓ WeekPage > shows Não cabe when the plan exceeds the day` | pass |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#plannedBlock` | pass (report) |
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
| C35 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movesAnOccurre` | pass (report) |
| C36 | `run daruma / ✓ WeekPage > shows the Daruma reply after a move` | pass |
| C37 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#movingOntoADay` | pass (report) |
| C38 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#refusesPastOrD` | pass (report) |
| C39 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aMoveKeepsGoal` | pass (report) |
| C40 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#moverHabitoAp` | pass (report) |
| C41 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#concurrentMove` | pass (report) |
| C42 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aSeriesShowsFro` | pass (report) |
| C43 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#agendarHabito` | pass (report) |
| C44 | `run daruma / ✓ agendaLayout > stretches the timeline to show blocks before and after the awake window` | pass |
| C45 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRetriedCallW` | pass (report) |
| C46 | `run daruma / ✓ WeekPage > refreshes the week after a refused move` | pass |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/dates.test.ts > dates, steps > steps a day by a week across a month and a year end 1ms
 ✓ |unit| src/appIcon.test.ts > app icon > is 32 by 32 rects on the background colour and the theme colour matches 2ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > fewer than three months read as text 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > the same division in every month reads stable 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > each column keeps its month's slot and its position as height 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/lib/duration.test.ts > formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h 1ms
 ✓ |unit| src/lib/duration.test.ts > withUnit > joins number and unit with a no-break space 0ms
 ✓ |unit| src/lib/duration.test.ts > nightDuration > counts a night across midnight and one inside the same day 0ms

 Test Files  66 passed (66)
      Tests  284 passed (284)
   Start at  00:53:44
   Duration  14.27s (transform 1.11s, setup 7.64s, collect 6.09s, tests 15.83s, environment 29.26s, prepare 3.20s)
```
