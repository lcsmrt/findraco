# daruma-forca-progressao proofs

**HEAD**: 2c456ab5
**Tree**: clean
**Shell**: /bin/sh
**Result**: 32 pass, 1 fail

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
| Run daruma | `cd daruma-web && pnpm exec vitest run --project=unit --project=tooling --reporter=verbose` | **fail** - exit 1 |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 1

```
⎯⎯⎯⎯⎯⎯⎯ Failed Tests 1 ⎯⎯⎯⎯⎯⎯⎯

 FAIL  |unit| src/features/training/RegisterWorkoutPage.test.tsx > RegisterWorkoutPage > saves the workout and shows Treino with it on top
Error: Requests without an MSW handler (add one with server.use):
GET http://localhost:3000/api/daruma/training
 ❯ Object.assertNone src/test/unhandledRequests.ts:20:13
     18|     assertNone() {
     19|       if (requests.length === 0) return;
     20|       throw new Error(
       |             ^
     21|         `Requests without an MSW handler (add one with server.use):\n$…
     22|       );
 ❯ src/test/setupUnit.ts:23:23

⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯⎯[1/1]⎯
```
