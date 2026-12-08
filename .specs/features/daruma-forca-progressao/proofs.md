# daruma-forca-progressao proofs

**HEAD**: 175d4339
**Tree**: clean
**Shell**: /bin/sh
**Result**: 32 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaReadsOnlyS` | pass (report) |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#ratioIsTheSetEs` | pass (report) |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#rowAndPullUpRan` | pass (report) |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#liftShowsRatioTierAndT` | pass (report) |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aBetterRulerSet` | pass (report) |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#liftWithOnlySet` | pass (report) |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#goldenVal` | pass (report) |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordIsTheHeav` | pass (report) |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#recordsAreTheHeaviestS` | pass (report) |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsTh` | pass (report) |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#noResponseCarriesAnEst` | pass (report) |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verFichaNarra` | pass (report) |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineTest#recordAchieveme` | pass (report) |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#allSetsAtTheTopLoadRea` | pass (report) |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#aShortSetAtTheTopLoadK` | pass (report) |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#lowEnergiaHighFadigaOr` | pass (report) |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#lowEnergiaF` | pass (report) |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#onlyTheSetsAtTheHeavie` | pass (report) |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#unilateralRepsAreJudge` | pass (report) |
| C19 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#suggestionsOnlyF` | pass (report) |
| C20 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#chainHintAndNone` | pass (report) |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#ownPrefillC` | pass (report) |
| C22 | `run daruma / ✓ SheetPage > shows each lift's ratio and the set it was estimated from` | pass |
| C23 | `run daruma / ✓ SheetPage > asks for a set of up to 10 reps when a lift has none` | pass |
| C24 | `run daruma / ✓ SheetPage > writes each record as load × reps` | pass |
| C25 | `run daruma / ✓ TrainingPage > draws each progression with its first and last heaviest load in kg` | pass |
| C26 | `run daruma / ✓ workoutForm > a routine entry takes its routine's suggestion and an added one does not` | pass |
| C27 | `run daruma / ✓ RegisterWorkoutPage > prefills the suggested load with its reason line` | pass |
| C28 | `run daruma / ✓ RegisterWorkoutPage > a suggested load is only a prefill until the sets are confirmed` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a render call at 61 lines 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component at 61 lines 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an early return counts as logic 6ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component inside memo, named by its variable 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an arrow assigned to a PascalCase name 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning JSX conditionally, counted to its last top-level return 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > without a final return, counting runs to the end of the body 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a multi-line statement counts each of its lines 12ms
 ✓ |tooling| eslint/eslintConfig.test.ts > spacing scale > refuses steps outside 0, 1, 2, 3, 4 and 6 53ms
 ✓ |tooling| eslint/eslintConfig.test.ts > spacing scale > accepts the steps of the scale and arbitrary safe-area math 30ms

 Test Files  66 passed (66)
      Tests  285 passed (285)
   Start at  13:37:52
   Duration  13.88s (transform 951ms, setup 7.37s, collect 6.39s, tests 15.89s, environment 27.47s, prepare 3.20s)
```
