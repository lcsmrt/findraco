# daruma-maturidade-habitos proofs

**HEAD**: 9d7e8f42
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
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verPersona` | pass |
| C10 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusAddsI` | pass |
| C11 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingAFocusWhile` | pass |
| C12 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#choosingACurrentFoc` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='FocusIT#removingAFocusDrops` | pass |
| C14 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='FocusEngineTest#aFocusThatReache` | pass (report) |
| C15 | `run daruma / ✓ HomePage > shows the focus habit first with its stage` | pass |
| C16 | `run daruma / ✓ HomePage > invites to choose a focus when there is none` | pass |
| C17 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#habitsOutside` | pass (report) |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#focarHabit` | pass |
| C19 | `run daruma / ✓ HomePage > shows no Saúde meter` | pass |
| C20 | `run daruma / ✓ WeekPage > shows no Saúde change in the summary` | pass |
| C21 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#narrationN` | pass |
| C22 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#anOpenWeekCou` | pass (report) |
| C23 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#aHabitWithout` | pass (report) |
| C24 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='MaturityEngineTest#scoresFollowT` | pass (report) |
| C25 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd daruma/web && pnpm lint && pnpm build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > picks the sprite of the animal and mood 2ms
 ✓ |unit| src/components/companion/spritePath.test.ts > spritePath > points at a sprite file that ships with the app 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > writes decimals with a comma and at most one place 1ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > signs a change 0ms
 ✓ |unit| src/lib/numbers.test.ts > numbers > reads a number typed with a comma or a dot and refuses what is not one 0ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > fewer than three months read as text 2ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > the same division in every month reads stable 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > each column keeps its month's slot and its position as height 0ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms

 Test Files  64 passed (64)
      Tests  268 passed (268)
   Start at  01:36:56
   Duration  13.73s (transform 955ms, setup 7.62s, collect 5.75s, tests 15.41s, environment 28.66s, prepare 3.03s)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=DarumaMcpToolsIT#focarHabit` - exit 0

```
2026-12-11T01:37:28.698-03:00  INFO 2109865 --- [           main] [a156aace-aa3b-45aa-8152-32ba301fad9b] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 1ms userId=player-tools planId=-
2026-12-11T01:37:28.700-03:00  INFO 2109865 --- [           main] [dc1dfc35-fefe-4d2a-8a9e-00a96cd1838e] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 202 1ms userId=player-tools planId=-
2026-12-11T01:37:28.711-03:00  INFO 2109865 --- [           main] [56a11f0b-f658-4e8c-bda6-12562ba3883e] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=focar_habito player=player-tools outcome=error durationMs=9
2026-12-11T01:37:28.712-03:00  INFO 2109865 --- [           main] [56a11f0b-f658-4e8c-bda6-12562ba3883e] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 11ms userId=player-tools planId=-
2026-12-11T01:37:28.716-03:00  INFO 2109865 --- [           main] [e4705c9a-9b10-4800-909a-7b568b2c59a4] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-11T01:37:28.716-03:00  INFO 2109865 --- [           main] [e4705c9a-9b10-4800-909a-7b568b2c59a4] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 1ms userId=player-tools planId=-
2026-12-11T01:37:28.718-03:00  INFO 2109865 --- [           main] [bae68cf7-1716-4482-8bee-ec967a37fc1a] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 202 1ms userId=player-tools planId=-
2026-12-11T01:37:28.734-03:00  INFO 2109865 --- [           main] [afc5a9cf-2c09-4083-b45a-3db66240d327] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=focar_habito player=player-tools outcome=ok durationMs=14
2026-12-11T01:37:28.734-03:00  INFO 2109865 --- [           main] [afc5a9cf-2c09-4083-b45a-3db66240d327] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 16ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
