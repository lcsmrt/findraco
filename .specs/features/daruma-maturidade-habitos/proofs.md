# daruma-maturidade-habitos proofs

**HEAD**: 2c7b7b37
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
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > falls back to a generic line for any other answer 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the session expired, because the sign-in screen took over 0ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > auth paths bypass the service worker 1ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > the app's own screens still open from the shell 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > writes decimals with a comma and at most one place 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > signs a change 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > reads a number typed with a comma or a dot and refuses what is not one 0ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms

 Test Files  64 passed (64)
      Tests  268 passed (268)
   Start at  01:50:03
   Duration  13.74s (transform 1.00s, setup 7.91s, collect 5.87s, tests 15.90s, environment 28.72s, prepare 2.90s)
```
