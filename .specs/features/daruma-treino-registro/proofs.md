# daruma-treino-registro proofs

**HEAD**: 1d0da6d2
**Tree**: clean
**Shell**: /bin/sh
**Result**: 71 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseCatalogTest#holdsTheEightNe` | pass (report) |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ExerciseCatalogTest#onlyTheFourFree` | pass (report) |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verCatalogoLi` | pass (report) |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#gymHoldsSeveralNamed` | pass (report) |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingMachinesMigrationIT#bu` | pass (report) |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingMachinesMigrationIT#co` | pass (report) |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#setGoesToTheOn` | pass (report) |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#claudeWithoutM` | pass (report) |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#firstSetOfAnEx` | pass |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#progressionIsPe` | pass (report) |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#renameKeepsSetsHisto` | pass (report) |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='MachineIT#repeatedNameIgnoring` | pass (report) |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingConfigIT#cadastrarAcad` | pass (report) |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#unilateralSetI` | pass (report) |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#unilateralSetsM` | pass (report) |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#unilateralSetsA` | pass (report) |
| C17 | `run daruma / ✓ TrainingPage > writes por lado after a unilateral load` | pass |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='DarumaNarrationTest#setsSayPorLadoW` | pass (report) |
| C19 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#schemaVersionO` | pass (report) |
| C20 | `run daruma / ✓ RegisterWorkoutPage > labels a dumbbell load per dumbbell and a machine load as added to its ba` | pass |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTrei` | pass (report) |
| C22 | `run daruma / ✓ RegisterWorkoutPage > opens from Treino with today and the gym of the last workout` | pass |
| C23 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#choosesTheG` | pass (report) |
| C24 | `run daruma / ✓ HomePage > offers Registrar treino on the planned routine with its routine and day` | pass |
| C25 | `run daruma / ✓ RegisterWorkoutPage > opens with the routine and day of the link` | pass |
| C26 | `run daruma / ✓ RegisterWorkoutPage > lists the routine exercises in order with their sets` | pass |
| C27 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#ownMachinePrefil` | pass (report) |
| C28 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#defaultMachineIs` | pass (report) |
| C29 | `run daruma / ✓ workoutForm > sends only the checked sets merging equal neighbours` | pass |
| C30 | `run daruma / ✓ RegisterWorkoutPage > swaps an exercise for this workout only with its own prefill` | pass |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#chainConvertsAnd` | pass (report) |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#dumbbellCarriesT` | pass (report) |
| C33 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='PrefillPlannerTest#noChainLeavesLoa` | pass (report) |
| C34 | `run daruma / ✓ workoutForm > leaves a never recorded exercise empty with the target as placeholder` | pass |
| C35 | `run daruma / ✓ RegisterWorkoutPage > switching machine prefills again from the one chosen` | pass |
| C36 | `run daruma / ✓ RegisterWorkoutPage > Outra máquina creates the machine and uses it` | pass |
| C37 | `run daruma / ✓ RegisterWorkoutPage > Adicionar exercício appends any catalog exercise` | pass |
| C38 | `run daruma / ✓ RegisterWorkoutPage > removing an exercise and a set leaves them out of the request` | pass |
| C39 | `run daruma / ✓ RegisterWorkoutPage > saves the workout and shows Treino with it on top` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#appRecordStoresDa` | pass (report) |
| C41 | `run daruma / ✓ RegisterWorkoutPage > marks each out-of-bounds field and sends nothing` | pass |
| C42 | `run daruma / ✓ RegisterWorkoutPage > keeps everything typed and offers Tentar de novo when saving fails` | pass |
| C43 | `run daruma / ✓ RegisterWorkoutPage > a second save sends the same key` | pass |
| C44 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutAppIT#sameKeyRecordsOne` | pass (report) |
| C45 | `run daruma / ✓ RegisterWorkoutPage > restores the draft until saved or discarded` | pass |
| C46 | `run daruma / ✓ RegisterWorkoutPage > Nova academia creates the gym and chooses it` | pass |
| C47 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#proposesWorking` | pass (report) |
| C48 | `run daruma / ✓ TrainingPage > shows each proposal with both working loads` | pass |
| C49 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ProposalPlannerTest#noProposalForDu` | pass (report) |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#savesBothLoadsAn` | pass (report) |
| C51 | `run daruma / ✓ TrainingPage > saves the edited numbers of a proposal` | pass |
| C52 | `run daruma / ✓ TrainingPage > Agora não stores nothing and drops the proposal` | pass |
| C53 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#convertsThroug` | pass (report) |
| C54 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#mostRecentSour` | pass (report) |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#savingAPairAgain` | pass (report) |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='EquivalenceIT#zeroLoadIsRefuse` | pass (report) |
| C57 | `run daruma / ✓ TrainingPage > refuses a proposal with a load of 0` | pass |
| C58 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTrei` | pass (report) |
| C59 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#unknownMachin` | pass (report) |
| C60 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarTrei` | pass (report) |
| C61 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verTreinoList` | pass (report) |
| C62 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='EquivalenceGraphTest#ignoresPathsTh` | pass (report) |
| C63 | `run daruma / ✓ workoutForm > lists an exercise the routine repeats twice with the same prefill` | pass |
| C64 | `run daruma / ✓ RegisterWorkoutPage > an empty routine shows Adicionar exercício` | pass |
| C65 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='TrainingRegisterIT#prefillRead` | pass (report) |
| C66 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#recordsArePerMa` | pass (report) |
| C67 | `run daruma / ✓ RegisterWorkoutPage > Editar máquina renames the machine and sets its base` | pass |
| C68 | `run daruma / ✓ TrainingPage > edits a machine name and base weight from Treino` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component whose only JSX is a fragment, at 61 lines 5ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a JSX variable at 61 lines 10ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning a render call at 61 lines 3ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component at 61 lines 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an early return counts as logic 5ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component inside memo, named by its variable 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > an arrow assigned to a PascalCase name 3ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a component returning JSX conditionally, counted to its last top-level return 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > without a final return, counting runs to the end of the body 4ms
 ✓ |tooling| eslint/rules/componentLogicCap.test.ts > local/component-logic-cap (STD-12 AC 3, 5) > invalid > a multi-line statement counts each of its lines 10ms

 Test Files  66 passed (66)
      Tests  278 passed (278)
   Start at  01:49:55
   Duration  13.73s (transform 947ms, setup 7.37s, collect 6.43s, tests 15.27s, environment 27.42s, prepare 3.12s)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='WorkoutRecordIT#firstSetOfAnEx` - exit 0

```
2026-12-08T01:50:32.220-03:00  INFO 1524175 --- [           main] [40dd83ee-5183-49c0-9f07-7916fb38054f] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 154ms userId=player-workout planId=-
2026-12-08T01:50:32.231-03:00  INFO 1524175 --- [           main] [2fd25cd6-15e7-4ab5-a7fb-a14f03510671] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=player-workout planId=-
2026-12-08T01:50:32.305-03:00  INFO 1524175 --- [           main] [642e9ef3-2f71-4e88-8964-3b8e0cee5386] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=cadastrar_academia player=player-workout outcome=ok durationMs=52
2026-12-08T01:50:32.318-03:00  INFO 1524175 --- [           main] [642e9ef3-2f71-4e88-8964-3b8e0cee5386] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 84ms userId=player-workout planId=-
2026-12-08T01:50:32.330-03:00  INFO 1524175 --- [           main] [ee9fd542-4c9e-4c72-ac49-5e5dff72cb09] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-08T01:50:32.331-03:00  INFO 1524175 --- [           main] [ee9fd542-4c9e-4c72-ac49-5e5dff72cb09] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 3ms userId=player-workout planId=-
2026-12-08T01:50:32.333-03:00  INFO 1524175 --- [           main] [cd84007c-b5ae-491e-89b9-063525ab2a53] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 1ms userId=player-workout planId=-
2026-12-08T01:50:32.364-03:00  INFO 1524175 --- [           main] [2ec2633f-8274-4390-b646-ec96894bca91] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_treino player=player-workout outcome=ok durationMs=27
2026-12-08T01:50:32.365-03:00  INFO 1524175 --- [           main] [2ec2633f-8274-4390-b646-ec96894bca91] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 30ms userId=player-workout planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```
