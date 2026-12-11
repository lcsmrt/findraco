# daruma-maturidade-habitos proofs

**HEAD**: acfe0a99
**Tree**: clean
**Shell**: /bin/sh
**Result**: 27 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aHabitWithout` | pass (report) |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#anOnTimeRepet` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aRepetitionRe` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aClosedWeekSu` | pass (report) |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#theScoreNever` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#stagesFollowT` | pass (report) |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MaturityIT#aCorrectionKeeps` | pass (report) |
| C8 | `run daruma / ✓ HomePage > shows each habit's maturity stage and points to the next stage` | pass |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verPersona` | pass (report) |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusAddsI` | pass (report) |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusWhile` | pass (report) |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingACurrentFoc` | pass (report) |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#removingAFocusDrops` | pass (report) |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='FocusEngineTest#aFocusThatReache` | pass (report) |
| C15 | `run daruma / ✓ HomePage > shows the focus habit first with its stage` | pass |
| C16 | `run daruma / ✓ HomePage > invites to choose a focus when there is none` | pass |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#habitsOutside` | pass (report) |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#focarHabit` | pass (report) |
| C19 | `run daruma / ✓ HomePage > shows no Saúde meter` | pass |
| C20 | `run daruma / ✓ WeekPage > shows no Saúde change in the summary` | pass |
| C21 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#narrationN` | pass (report) |
| C22 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#anOpenWeekCou` | pass (report) |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aHabitWithout` | pass (report) |
| C24 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#scoresFollowT` | pass (report) |
| C25 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/dates.test.ts > dates, long forms > writes a day with its year 0ms
 ✓ |unit| src/lib/dates.test.ts > dates, long forms > names a month from its year-month text 0ms
 ✓ |unit| src/lib/dates.test.ts > dates, steps > steps a day by a week across a month and a year end 0ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > auth paths bypass the service worker 2ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > the app's own screens still open from the shell 0ms
 ✓ |unit| src/lib/duration.test.ts > formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h 1ms
 ✓ |unit| src/lib/duration.test.ts > withUnit > joins number and unit with a no-break space 0ms
 ✓ |unit| src/lib/duration.test.ts > nightDuration > counts a night across midnight and one inside the same day 0ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 2ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms

 Test Files  64 passed (64)
      Tests  268 passed (268)
   Start at  01:18:26
   Duration  13.88s (transform 1.01s, setup 7.58s, collect 5.87s, tests 15.34s, environment 28.81s, prepare 3.06s)
```
