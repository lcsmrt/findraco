# daruma-agenda-capacidade proofs

**HEAD**: 9c839a2b
**Tree**: clean
**Shell**: /bin/sh
**Result**: 35 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#sleepIsDerivedF` | pass (report) |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#horarioSonoSe` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#horarioSonoOn` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaMoveIT#aSleepBlockIsN` | pass (report) |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#removerSonoDr` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#removingTheSl` | pass (report) |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aRecordedNigh` | pass (report) |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#freeTimeIsTheDa` | pass (report) |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aBlockAcrossMid` | pass (report) |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayCountsFrom` | pass (report) |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aPastDayHasNoFr` | pass (report) |
| C12 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/AgendaWeek.stories.tsx > Does Not Fit` | pass |
| C13 | `run daruma / ✓ agendaLayout > places a block on the 24-hour bar` | pass |
| C14 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/AgendaWeek.stories.tsx > Clash` | pass |
| C15 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#overlappingBloc` | pass (report) |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#touchingBlocksD` | pass (report) |
| C17 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/DayView.stories.tsx > Normal` | pass |
| C18 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/DayView.stories.tsx > Continues Tomorrow` | pass |
| C19 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/DayView.stories.tsx > From Yesterday` | pass |
| C20 | `run daruma / ✓ /storybook (chromium)/ src/features/week/components/DayView.stories.tsx > Whole Block` | pass |
| C21 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WeekIT#saturdaySleepShowsOn` | pass (report) |
| C22 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#everyChange` | pass (report) |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#aDaysPlanIs` | pass (report) |
| C24 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#editingAPas` | pass (report) |
| C25 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#theHistoryH` | pass (report) |
| C26 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aBlockEndingAtM` | pass (report) |
| C27 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#sleepPiecesTouc` | pass (report) |
| C28 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayAfterEvery` | pass (report) |
| C29 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#todayLeavesOutA` | pass (report) |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#aFinishedBlockA` | pass (report) |
| C31 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaToolsIT#aLaterSleepCh` | pass (report) |
| C32 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AgendaHistoryIT#aHabitTimed` | pass (report) |
| C33 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AgendaEngineTest#anOverloadedDay` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > says nothing was recorded when the API was not reached (DARUMA-02 AC 6) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the rule's own text from a Daruma refusal (DARUMA-01 AC 3) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the detail of a Daruma clash, such as a taken machine name (TRR-02 AC 8) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > keeps the generic line for a 409 without a Daruma detail 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > falls back to a generic line for any other answer 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the session expired, because the sign-in screen took over 0ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > auth paths bypass the service worker 1ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > the app's own screens still open from the shell 0ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 1ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms

 Test Files  102 passed (102)
      Tests  411 passed (411)
   Start at  10:52:50
   Duration  18.94s (transform 3.32s, setup 16.65s, collect 14.86s, tests 39.80s, environment 32.78s, prepare 210.77s)
```
