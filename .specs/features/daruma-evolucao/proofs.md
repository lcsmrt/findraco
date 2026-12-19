# daruma-evolucao proofs

**HEAD**: e0195543
**Tree**: clean
**Shell**: /bin/sh
**Result**: 61 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run daruma / ✓ TrainingPage > Evolução opens the Evolução page on the Força tab` | pass |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#linesKeepThe` | pass (report) |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#pointIsTheDa` | pass (report) |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bandFollowsT` | pass (report) |
| C5 | `run daruma / ✓ chartGeometry > places each band from its low to its high` | pass |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#lineIsTheBes` | pass (report) |
| C7 | `run daruma / ✓ chartGeometry > draws the line as steps between sessions` | pass |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#headlineIsTh` | pass (report) |
| C9 | `run daruma / ✓ EvolutionPage > shows each line with its headline, source set, change and margin` | pass |
| C10 | `run daruma / ✓ EvolutionPage > shows the last estimate with its date when no session in 60 days` | pass |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#evolutionMar` | pass (report) |
| C12 | `run daruma / ✓ EvolutionPage > marks ruler lifts with Força` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#warmUpsNever` | pass (report) |
| C14 | `run daruma / ✓ EvolutionPage > starts on Até 10 reps` | pass |
| C15 | `run daruma / ✓ EvolutionPage > Todas shows the warning and the sets above 10 reps` | pass |
| C16 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#allViewInclu` | pass (report) |
| C17 | `run daruma / ✓ EvolutionPage > Até 10 reps again hides the warning` | pass |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#upToTenLeave` | pass (report) |
| C19 | `run daruma / ✓ EvolutionPage > counts the sets the filter left out` | pass |
| C20 | `run daruma / ✓ EvolutionPage > a line with sets only above 10 reps shows the note and no chart` | pass |
| C21 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightSe` | pass (report) |
| C22 | `run daruma / ✓ EvolutionPage > a bodyweight card shows corpo plus the added load` | pass |
| C23 | `run daruma / ✓ EvolutionPage > Como foi estimado names the bodyweight and its day` | pass |
| C24 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightLi` | pass (report) |
| C25 | `run daruma / ✓ EvolutionPage > a bodyweight card without weight asks to register it` | pass |
| C26 | `run daruma / ✓ RegisterWorkoutPage > offers Aquecimento on each set, off by default` | pass |
| C27 | `run daruma / ✓ RegisterWorkoutPage > sends a set marked Aquecimento as a warm-up` | pass |
| C28 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#warmUpSetIsSto` | pass (report) |
| C29 | `run daruma / ✓ TrainingPage > marks warm-up sets in the session list` | pass |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#registrarTr` | pass (report) |
| C31 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#setWithoutWarm` | pass (report) |
| C32 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaAndHeav` | pass (report) |
| C33 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NextLoadTest#warmUpsAreLeftOutOf` | pass (report) |
| C34 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#prefillLeaves` | pass (report) |
| C35 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#recentRecord` | pass (report) |
| C36 | `run daruma / ✓ EvolutionPage > Recordes shows the five newest records` | pass |
| C37 | `run daruma / ✓ EvolutionPage > Recordes lists each line with its count and last day` | pass |
| C38 | `run daruma / ✓ EvolutionPage > a line row opens its record table` | pass |
| C39 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#recordTableK` | pass (report) |
| C40 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightRe` | pass (report) |
| C41 | `run daruma / ✓ EvolutionPage > bodyweight records show the added load` | pass |
| C42 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#sheetRecordsLeaveTr` | pass (report) |
| C43 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#forcaListsUnmeasure` | pass (report) |
| C44 | `run daruma / ✓ SheetPage > Força lists unmeasured lifts as Ainda não medido` | pass |
| C45 | `run daruma / ✓ SheetPage > Força says how many of the six lifts make the mean` | pass |
| C46 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#trainingNarr` | pass (report) |
| C47 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#trainingNarr` | pass (report) |
| C48 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#trainingCarr` | pass (report) |
| C49 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#singlePointH` | pass (report) |
| C50 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#onlyWarmUpSe` | pass (report) |
| C51 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bandAbove30R` | pass (report) |
| C52 | `run daruma / ✓ EvolutionPage > no sessions shows the empty message on both tabs` | pass |
| C53 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EvolutionEngineTest#bodyweightBe` | pass (report) |
| C54 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingReadIT#evolutionMar` | pass (report) |
| C55 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#warmUpsAreLe` | pass (report) |
| C56 | `run daruma / ✓ workoutForm > keeps a warm-up apart from an equal working set` | pass |
| C57 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#setsMarkWarm` | pass (report) |
| C58 | `run daruma / ✓ TrainingPage > Evolução is offered with no sessions and opens on the empty message` | pass |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm exec tsc -b` | pass |
| Build | `cd daruma/web && pnpm run lint` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/features/week/utils/agendaLayout.test.ts > agendaLayout > reads the whole block of a part that crosses midnight 0ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > auth paths bypass the service worker 1ms
 ✓ |unit| src/pwaConfig.test.ts > pwaConfig > the app's own screens still open from the shell 0ms
 ✓ |unit| src/lib/load.test.ts > formatLoad > writes a plain load in kg 3ms
 ✓ |unit| src/lib/load.test.ts > formatLoad > writes a bodyweight load as what was added to the body 1ms
 ✓ |unit| src/lib/duration.test.ts > formatDuration > writes 45 min, 1 h 35, 2 h 24 and 3 h 1ms
 ✓ |unit| src/lib/duration.test.ts > withUnit > joins number and unit with a no-break space 0ms
 ✓ |unit| src/lib/duration.test.ts > nightDuration > counts a night across midnight and one inside the same day 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms

 Test Files  70 passed (70)
      Tests  320 passed (320)
   Start at  22:46:36
   Duration  16.55s (transform 1.41s, setup 8.88s, collect 7.44s, tests 18.71s, environment 33.53s, prepare 3.72s)
```
