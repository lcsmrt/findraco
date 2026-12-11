# daruma-maturidade-habitos proofs

**HEAD**: f9fbc761
**Tree**: dirty - e2e/tests/walk-maturidade.spec.ts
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
 ✓ |unit| src/features/training/utils/proposalsState.test.ts > proposalsOf > reads nothing from a screen opened any other way 1ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the record did not fail 2ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > says nothing was recorded when the API was not reached (DARUMA-02 AC 6) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the rule's own text from a Daruma refusal (DARUMA-01 AC 3) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the detail of a Daruma clash, such as a taken machine name (TRR-02 AC 8) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > keeps the generic line for a 409 without a Daruma detail 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > falls back to a generic line for any other answer 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the session expired, because the sign-in screen took over 0ms
 ✓ |unit| src/components/chart/trimSeries.test.ts > trimSeries > drops the periods without a value 1ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms

 Test Files  64 passed (64)
      Tests  268 passed (268)
   Start at  01:13:23
   Duration  14.37s (transform 1.07s, setup 8.14s, collect 5.97s, tests 15.82s, environment 29.65s, prepare 3.22s)
```
