# daruma-niveis proofs

**HEAD**: 752c6e39
**Tree**: clean
**Shell**: /bin/sh
**Result**: 39 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#theLadderHasEightTier` | pass |
| C2 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='LadderTest#positionMapsToTierByS` | pass |
| C3 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEa` | pass |
| C4 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aboveEliteTh` | pass |
| C5 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#resistenciaR` | pass |
| C6 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#vigorIsItsOw` | pass |
| C7 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#aLevelFallsW` | pass |
| C8 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='CharacterEngineGoldenTest#golden` | pass |
| C9 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#sheetCarriesEachAtt` | pass |
| C10 | `run daruma / ✓ SheetPage > shows one line per attribute with its tier, division and next step` | pass |
| C11 | `run daruma / ✓ SheetPage > says topo da escada at Lenda I` | pass |
| C12 | `run daruma / ✓ SheetPage > shows one line per attribute with its tier, division and next step` | pass |
| C13 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#verFichaNa` | pass |
| C14 | `run daruma / ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked` | pass |
| C15 | `run daruma / ✓ SheetPage > each detail says what the position means for that attribute` | pass |
| C16 | `run daruma / ✓ SheetPage > opening a line lists the eight tiers with the player's tier and division marked` | pass |
| C17 | `run daruma / ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next divisio` | pass |
| C18 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextLoadIsTh` | pass |
| C19 | `run daruma / ✓ SheetPage > lists each lift with its level, ratio, source set and the load for its next divisio` | pass |
| C20 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#nextVo2maxVi` | pass |
| C21 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C22 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C23 | `run daruma / ✓ SheetPage > each detail shows its measure and the measure that reaches the next division` | pass |
| C24 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C25 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C26 | `run daruma / ✓ SheetPage > with a profile it asks for a ruler set and a VO2max` | pass |
| C27 | `run daruma / ✓ SheetPage > with a profile it asks for a ruler set and a VO2max` | pass |
| C28 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C29 | `run daruma / ✓ SheetPage > a new player's Ficha says what earns each first level` | pass |
| C30 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#missingReasonsFollo` | pass |
| C31 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='AttributeEngineTest#forcaRanksEa` | pass |
| C32 | `run daruma / ✓ SheetPage > draws each month's position on a fixed 0-100 scale with the tier starts` | pass |
| C33 | `run daruma / ✓ seriesView > fewer than three months read as text` | pass |
| C34 | `run daruma / ✓ seriesView > the same division in every month reads stable` | pass |
| C35 | `run daruma / ✓ seriesView > each column keeps its month's slot and its position as height` | pass |
| C36 | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SheetIT#resistenciaKeepsIts` | pass (report) |
| Build | `cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows the detail of a Daruma clash, such as a taken machine name (TRR-02 AC 8) 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > keeps the generic line for a 409 without a Daruma detail 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > falls back to a generic line for any other answer 0ms
 ✓ |unit| src/lib/recordError.test.ts > recordErrorMessage > shows nothing when the session expired, because the sign-in screen took over 0ms
 ✓ |unit| src/copy/pt-BR.test.ts > copy > writes 1 página and 1.234 páginas 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > fewer than three months read as text 1ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > the same division in every month reads stable 0ms
 ✓ |unit| src/features/sheet/utils/seriesView.test.ts > seriesView > each column keeps its month's slot and its position as height 0ms
 ✓ |unit| src/lib/nights.test.ts > nightPoints > writes 2/3 · boa and 1/3 · abaixo da meta 1ms
 ✓ |unit| src/components/navigation/activeTab.test.ts > activeTab > maps child routes to their parent tab 1ms

 Test Files  64 passed (64)
      Tests  262 passed (262)
   Start at  23:54:05
   Duration  14.18s (transform 996ms, setup 7.86s, collect 5.95s, tests 15.65s, environment 29.61s, prepare 3.25s)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test '-Dtest=LadderTest#positionMapsToTierByS` - exit 0

```
(no output)
```

`cd daruma/api && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify '-Dit.test=SheetIT#missingReasonsFollo` - exit 0

```
2026-12-09T23:54:41.126-03:00  INFO 1983735 --- [           main] [89428c49-e520-4b86-9269-5312752057e6] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 1ms userId=player-tools planId=-
2026-12-09T23:54:41.127-03:00  INFO 1983735 --- [           main] [94dddf4b-a53b-4d31-a38b-caf220707e5d] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 202 1ms userId=player-tools planId=-
2026-12-09T23:54:41.133-03:00  INFO 1983735 --- [           main] [95c61bc7-07be-471c-ac26-29e7d06a8803] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_peso player=player-tools outcome=ok durationMs=3
2026-12-09T23:54:41.133-03:00  INFO 1983735 --- [           main] [95c61bc7-07be-471c-ac26-29e7d06a8803] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 5ms userId=player-tools planId=-
2026-12-09T23:54:41.138-03:00  INFO 1983735 --- [           main] [d6c338b9-98a6-42eb-ae63-effc20643a86] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-09T23:54:41.139-03:00  INFO 1983735 --- [           main] [d6c338b9-98a6-42eb-ae63-effc20643a86] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 2ms userId=player-tools planId=-
2026-12-09T23:54:41.141-03:00  INFO 1983735 --- [           main] [7680b86a-1a01-4254-b0a8-a1fe138cdf39] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 202 1ms userId=player-tools planId=-
2026-12-09T23:54:41.165-03:00  INFO 1983735 --- [           main] [fb6ef2a7-8579-4672-b92b-1bcc2f2b6992] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=ver_ficha player=player-tools outcome=ok durationMs=21
2026-12-09T23:54:41.166-03:00  INFO 1983735 --- [           main] [fb6ef2a7-8579-4672-b92b-1bcc2f2b6992] c.l.daruma.shared.web.RequestLogFilter   : POST /daruma/mcp 200 24ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```
