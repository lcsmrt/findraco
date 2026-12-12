# daruma-treino-cargas proofs

**HEAD**: 187d1f4c
**Tree**: clean
**Shell**: /bin/sh
**Result**: 16 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aSetTotalIs` | pass (report) |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChange` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChange` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aBaseChange` | pass (report) |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#aNewSetTota` | pass (report) |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseTest#exactlyTheDumbbellE` | pass (report) |
| C7 | `run daruma / ✓ workoutForm > a new row starts with the exercise's per-side default` | pass |
| C8 | `run daruma / ✓ ExerciseCard > the per-side toggle sends the player's choice` | pass |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aSetWithou` | pass (report) |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aSentSideO` | pass (report) |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#theCatalog` | pass (report) |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMigrationsIT#aDumbbel` | pass (report) |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMigrationsIT#aMachine` | pass (report) |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMigrationsIT#elevacao` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/dates.test.ts > dates, steps > steps a day by a week across a month and a year end 0ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > picks the sprite of the animal and mood 2ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 0ms
 ✓ |unit| src/appIcon.test.ts > app icon > is 32 by 32 rects on the background colour and the theme colour matches 2ms
 ✓ |unit| src/components/designSystem.test.ts > design system files > every component under src/components has a sibling story 2ms
 ✓ |unit| src/components/designSystem.test.ts > design system files > the README names every token group, type role and component 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > writes decimals with a comma and at most one place 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > signs a change 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > reads a number typed with a comma or a dot and refuses what is not one 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms

 Test Files  102 passed (102)
      Tests  413 passed (413)
   Start at  16:27:18
   Duration  18.48s (transform 2.84s, setup 16.74s, collect 13.54s, tests 37.30s, environment 32.54s, prepare 212.08s)
```
