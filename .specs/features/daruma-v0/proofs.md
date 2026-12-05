# daruma-v0 proofs

**HEAD**: a5eebcbf
**Tree**: clean
**Shell**: /bin/sh
**Result**: 61 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnIm` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightClockTest#nightWithoutDateIsTh` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#notStartedNightI` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupers` | pass |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadli` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIs` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aFolgaCanBeRe` | pass |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#secondFolgaInAWe` | pass |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#nightWithoutFactIs` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#lateRecordScores` | pass |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordAfterWindo` | pass |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoit` | pass |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWit` | pass |
| C13 | `run daruma / ✓ CharacterPage > shows the character and the seven nights of the week` | pass |
| C14 | `run daruma / ✓ CharacterPage > shows week progress over 5` | pass |
| C15 | `run daruma / ✓ CharacterPage > shows Finanças as em breve without a score` | pass |
| C16 | `run daruma / ✓ CharacterPage > records the default night and confirms it` | pass |
| C17 | `run daruma / ✓ CharacterPage > offers to change a night already registered` | pass |
| C18 | `run daruma / ✓ CharacterPage > keeps the buttons enabled when the API is unreachable` | pass |
| C19 | `run daruma / ✓ RequireSession > sends an anonymous visitor to sign-in without requesting data` | pass |
| C20 | `walk - the PWA at daruma.lcsmrt.com (or the local preview) shows the Daruma name, icon and palette on /entrar ` | pass (Walked) |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#scoreIsDerivedFromF` | pass |
| C22 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineGoldenTest#newRulesVersi` | pass |
| C23 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionThatLo` | pass |
| C24 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#returnBonusOncePerW` | pass |
| C25 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#weeklyBonusThirtyOn` | pass |
| C26 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#closedSemRegistroNi` | pass |
| C27 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#correctionBelowGoal` | pass |
| C28 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#scoreResponsesCarr` | pass |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ScorePerformanceIT#tenYearsOfF` | pass |
| C30 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#tokenAudien` | pass |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#darumaToken` | pass |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#findracoTok` | pass |
| C33 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaProtectedResourceMetadat` | pass |
| C34 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#sessionsDoNotC` | pass |
| C34 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#cookieIsHostOn` | pass |
| C35 | `run daruma / ✓ LoginPage > signs in through the Daruma session and opens the character` | pass |
| C36 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#playerIsIssu` | pass |
| C37 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#darumaRoleCa` | pass |
| C38 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDepen` | pass |
| C39 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsN` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AuthenticationIT,SessionIT,Aut` | pass |
| C46 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsF` | pass |
| C47 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDa` | pass |
| C48 | `run daruma / ✓ AccountPage > deletes only after typing APAGAR` | pass |
| C49 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#semRegistroCostsNot` | pass |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#nightIsJudgedInT` | pass |
| C51 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKey` | pass |
| C52 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevel` | pass |
| C54 | `run unit / ✓ OAuthConsentPage > lists what a findraco grant allows` | pass |
| C54 | `run unit / ✓ OAuthConsentPage > lists what a Daruma grant allows` | pass |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#openWeekListsUnreco` | pass |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#replyListsOpe` | pass |
| C57 | `run daruma / ✓ CharacterPage > shows the nights without a record and the deadline` | pass |
| C58 | `run unit / ✓ OAuthConsentPage > posts each Daruma scope as its own field` | pass |
| C58 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaConsentPostIT' -Dsurefir` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/features/account/AccountPage.test.tsx > AccountPage > downloads the export as a JSON file 22ms
 ✓ |unit| src/features/account/AccountPage.test.tsx > AccountPage > shows the failure and stays signed in when the deletion does not reach the API 48ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > records the night the server picks at tap time, not the one loaded earlier 29ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > offers to change a night already registered 28ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > keeps the buttons enabled when the API is unreachable 36ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > shows the nights without a record and the deadline 14ms
 ✓ |unit| src/api/services/useCharacterService.test.ts > useCharacterService > reuses the idempotency key while the same record has not succeeded, then issues a new one (DARUMA edge: idempotency) 211ms
 ✓ |unit| src/api/services/useCharacterService.test.ts > useCharacterService > issues another key for another result on the same night 106ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > signs in through the Daruma session and opens the character 280ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > shows the wrong-password copy and stays on the sign-in 93ms

 Test Files  14 passed (14)
      Tests  77 passed (77)
   Start at  00:30:09
   Duration  5.45s (transform 1.33s, setup 27.70s, collect 5.31s, tests 4.10s, environment 23.04s, prepare 1.88s)
```

`Run unit` - exit 0

```
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the wrong-credentials message for a bare ?error 9ms
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the rate-limit message for ?error=rate-limited 7ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > posts the decision to the authorization server 183ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > lists what a findraco grant allows 17ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > lists what a Daruma grant allows 19ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > posts each Daruma scope as its own field 27ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > asks which host the pending request redirects to 28ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > offers no decision when the app is unknown 21ms

 Test Files  4 passed (4)
      Tests  15 passed (15)
   Start at  00:30:17
   Duration  1.45s (transform 293ms, setup 520ms, collect 742ms, tests 560ms, environment 2.09s, prepare 174ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnIm` - exit 0

```
2026-12-05T00:30:42.440-03:00  INFO 1048067 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:30:42.442-03:00  INFO 1048067 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:30:42.443-03:00  INFO 1048067 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:30:42.445-03:00  INFO 1048067 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:30:42.500-03:00  INFO 1048067 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:30:42.501-03:00  INFO 1048067 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:30:42.504-03:00  INFO 1048067 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-05T00:30:42.549-03:00  INFO 1048067 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 12.113 seconds (process running for 13.32)
2026-12-05T00:30:43.102-03:00  INFO 1048067 --- [           main] [5a922ca4-e144-431e-be86-72bfa315acac] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 181ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightClockTest#nightWithoutDateIsTh` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#notStartedNightI` - exit 0

```
2026-12-05T00:31:16.283-03:00  INFO 1048846 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:31:16.284-03:00  INFO 1048846 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:31:16.285-03:00  INFO 1048846 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:31:16.287-03:00  INFO 1048846 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:31:16.330-03:00  INFO 1048846 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:31:16.330-03:00  INFO 1048846 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:31:16.331-03:00  INFO 1048846 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:31:16.364-03:00  INFO 1048846 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.271 seconds (process running for 11.425)
2026-12-05T00:31:16.927-03:00  INFO 1048846 --- [           main] [539176e0-1ca1-4c99-8642-64dc268cf358] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 422 148ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupers` - exit 0

```
2026-12-05T00:31:45.241-03:00  INFO 1049323 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:31:45.242-03:00  INFO 1049323 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:31:45.244-03:00  INFO 1049323 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:31:45.245-03:00  INFO 1049323 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:31:45.246-03:00  INFO 1049323 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:31:45.293-03:00  INFO 1049323 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:31:45.293-03:00  INFO 1049323 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:31:45.294-03:00  INFO 1049323 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:31:45.328-03:00  INFO 1049323 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.674 seconds (process running for 10.864)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadli` - exit 0

```
2026-12-05T00:32:13.826-03:00  INFO 1049787 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:32:13.826-03:00  INFO 1049787 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:32:13.828-03:00  INFO 1049787 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:32:13.829-03:00  INFO 1049787 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:32:13.830-03:00  INFO 1049787 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:32:13.874-03:00  INFO 1049787 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:32:13.875-03:00  INFO 1049787 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:32:13.876-03:00  INFO 1049787 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:32:13.908-03:00  INFO 1049787 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.622 seconds (process running for 10.757)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIs` - exit 0

```
2026-12-05T00:32:42.594-03:00  INFO 1050283 --- [           main] [775e4082-a4f4-4e31-9bb0-576569c97986] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 101ms userId=player-tools planId=-
2026-12-05T00:32:42.661-03:00  INFO 1050283 --- [           main] [a6b9db03-a9f0-457f-9174-ff84cdbe6569] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=ok durationMs=9
2026-12-05T00:32:42.662-03:00  INFO 1050283 --- [           main] [a6b9db03-a9f0-457f-9174-ff84cdbe6569] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 13ms userId=player-tools planId=-
2026-12-05T00:32:42.680-03:00  INFO 1050283 --- [           main] [b1c157f3-0528-4a77-8bc1-3f37f7327f37] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=4
2026-12-05T00:32:42.680-03:00  INFO 1050283 --- [           main] [b1c157f3-0528-4a77-8bc1-3f37f7327f37] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 7ms userId=player-tools planId=-
2026-12-05T00:32:42.690-03:00  INFO 1050283 --- [           main] [6c87f6cd-b769-4774-bc0d-738e020f074b] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=6
2026-12-05T00:32:42.691-03:00  INFO 1050283 --- [           main] [6c87f6cd-b769-4774-bc0d-738e020f074b] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 9ms userId=player-tools planId=-
2026-12-05T00:32:42.698-03:00  INFO 1050283 --- [           main] [5a803d14-3d89-47ba-9d31-5e0fc57420d6] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=2
2026-12-05T00:32:42.699-03:00  INFO 1050283 --- [           main] [5a803d14-3d89-47ba-9d31-5e0fc57420d6] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 5ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aFolgaCanBeRe` - exit 0

```
2026-12-05T00:33:09.906-03:00  INFO 1050744 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:33:09.907-03:00  INFO 1050744 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:33:09.909-03:00  INFO 1050744 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:33:09.909-03:00  INFO 1050744 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:33:09.911-03:00  INFO 1050744 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:33:09.957-03:00  INFO 1050744 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:33:09.957-03:00  INFO 1050744 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:33:09.958-03:00  INFO 1050744 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:33:09.991-03:00  INFO 1050744 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 9.521 seconds (process running for 10.619)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#secondFolgaInAWe` - exit 0

```
2026-12-05T00:33:38.366-03:00  INFO 1051238 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:33:38.367-03:00  INFO 1051238 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:33:38.377-03:00  INFO 1051238 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:33:38.379-03:00  INFO 1051238 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:33:38.381-03:00  INFO 1051238 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:33:38.430-03:00  INFO 1051238 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:33:38.430-03:00  INFO 1051238 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:33:38.431-03:00  INFO 1051238 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:33:38.465-03:00  INFO 1051238 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.363 seconds (process running for 10.424)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#nightWithoutFactIs` - exit 0

```
2026-12-05T00:34:06.737-03:00  INFO 1051705 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:34:06.738-03:00  INFO 1051705 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:34:06.739-03:00  INFO 1051705 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:34:06.787-03:00  INFO 1051705 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:34:06.787-03:00  INFO 1051705 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:34:06.788-03:00  INFO 1051705 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:34:06.822-03:00  INFO 1051705 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.556 seconds (process running for 10.611)
2026-12-05T00:34:07.367-03:00  INFO 1051705 --- [           main] [8ffb7626-765c-49e1-925a-53e3e70f32f8] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 142ms userId=player-character planId=-
2026-12-05T00:34:07.440-03:00  INFO 1051705 --- [           main] [7b4b116d-7b32-484c-b6ac-ce259dea66cb] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 7ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#lateRecordScores` - exit 0

```
2026-12-05T00:34:34.764-03:00  INFO 1052156 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:34:34.764-03:00  INFO 1052156 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:34:34.766-03:00  INFO 1052156 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:34:34.767-03:00  INFO 1052156 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:34:34.768-03:00  INFO 1052156 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:34:34.814-03:00  INFO 1052156 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:34:34.815-03:00  INFO 1052156 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:34:34.816-03:00  INFO 1052156 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:34:34.849-03:00  INFO 1052156 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.584 seconds (process running for 10.822)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordAfterWindo` - exit 0

```
2026-12-05T00:35:03.319-03:00  INFO 1052640 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:35:03.320-03:00  INFO 1052640 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:35:03.323-03:00  INFO 1052640 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:35:03.324-03:00  INFO 1052640 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:35:03.326-03:00  INFO 1052640 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:35:03.381-03:00  INFO 1052640 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:35:03.381-03:00  INFO 1052640 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:35:03.383-03:00  INFO 1052640 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:35:03.416-03:00  INFO 1052640 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.461 seconds (process running for 10.555)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoit` - exit 0

```
2026-12-05T00:35:31.797-03:00  INFO 1053113 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:35:31.798-03:00  INFO 1053113 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:35:31.799-03:00  INFO 1053113 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:35:31.831-03:00  INFO 1053113 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 9.511 seconds (process running for 10.559)
2026-12-05T00:35:32.324-03:00  INFO 1053113 --- [           main] [08cf623f-b9d4-4f2d-9b40-6aa58f9c1c45] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-05T00:35:32.349-03:00  INFO 1053113 --- [           main] [08cf623f-b9d4-4f2d-9b40-6aa58f9c1c45] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 157ms userId=player-tools planId=-
2026-12-05T00:35:32.365-03:00  INFO 1053113 --- [           main] [b3148872-d98b-4cee-a861-609c1d7336ae] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 10ms userId=player-tools planId=-
2026-12-05T00:35:32.448-03:00  INFO 1053113 --- [           main] [a8142026-6ed6-4792-952b-d8e81abcfe68] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=63
2026-12-05T00:35:32.462-03:00  INFO 1053113 --- [           main] [a8142026-6ed6-4792-952b-d8e81abcfe68] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 95ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWit` - exit 0

```
2026-12-05T00:36:00.208-03:00  INFO 1053577 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:36:00.209-03:00  INFO 1053577 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:36:00.210-03:00  INFO 1053577 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:36:00.253-03:00  INFO 1053577 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:36:00.254-03:00  INFO 1053577 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:36:00.255-03:00  INFO 1053577 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:36:00.288-03:00  INFO 1053577 --- [           main] [] com.lcs.daruma.mcp.DarumaToolScopeIT     : Started DarumaToolScopeIT in 9.308 seconds (process running for 10.425)
2026-12-05T00:36:00.663-03:00  INFO 1053577 --- [           main] [3d2ad39d-f9f6-4704-bd78-3dddc603484b] c.l.f.shared.web.RequestLogFilter        : POST - 403 14ms userId=player-scope planId=-
2026-12-05T00:36:00.668-03:00  INFO 1053577 --- [           main] [3f2a15c2-cae9-4467-83d4-132de5faf823] c.l.f.shared.web.RequestLogFilter        : POST - 403 1ms userId=player-scope planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#scoreIsDerivedFromF` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineGoldenTest#newRulesVersi` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionThatLo` - exit 0

```
2026-12-05T00:36:35.139-03:00  INFO 1054500 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:36:35.139-03:00  INFO 1054500 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:36:35.141-03:00  INFO 1054500 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:36:35.142-03:00  INFO 1054500 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:36:35.144-03:00  INFO 1054500 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:36:35.191-03:00  INFO 1054500 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:36:35.192-03:00  INFO 1054500 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:36:35.193-03:00  INFO 1054500 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:36:35.229-03:00  INFO 1054500 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.268 seconds (process running for 10.433)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#returnBonusOncePerW` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#weeklyBonusThirtyOn` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#closedSemRegistroNi` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#correctionBelowGoal` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#scoreResponsesCarr` - exit 0

```
2026-12-05T00:37:17.598-03:00  INFO 1055911 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:37:17.599-03:00  INFO 1055911 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:37:17.601-03:00  INFO 1055911 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:37:17.647-03:00  INFO 1055911 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:37:17.647-03:00  INFO 1055911 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:37:17.648-03:00  INFO 1055911 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:37:17.684-03:00  INFO 1055911 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.492 seconds (process running for 10.542)
2026-12-05T00:37:18.208-03:00  INFO 1055911 --- [           main] [898ad5b7-4240-4e0b-9509-ab54111e6309] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 141ms userId=player-character planId=-
2026-12-05T00:37:18.277-03:00  INFO 1055911 --- [           main] [b9764b73-3bbd-4d69-b23c-244bbf886555] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 33ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ScorePerformanceIT#tenYearsOfF` - exit 0

```
2026-12-05T00:37:48.631-03:00  INFO 1056384 --- [           main] [5375a896-eaf5-46e7-aef2-c9262f5cb7b9] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-05T00:37:48.646-03:00  INFO 1056384 --- [           main] [2b20e3bd-8b28-40ca-8248-cf900e71aae5] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-05T00:37:48.662-03:00  INFO 1056384 --- [           main] [bba6b818-ac93-429d-9b13-d860411afdb5] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-05T00:37:48.674-03:00  INFO 1056384 --- [           main] [5a0635b6-c2b0-4174-8dc6-e92e933c7119] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 9ms userId=player-ten-years planId=-
2026-12-05T00:37:48.688-03:00  INFO 1056384 --- [           main] [682fb4c7-d0d4-40bb-87d5-a05762b5e817] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 11ms userId=player-ten-years planId=-
2026-12-05T00:37:48.703-03:00  INFO 1056384 --- [           main] [8c491a75-6e82-4d2c-b4a4-746c6519b412] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 11ms userId=player-ten-years planId=-
2026-12-05T00:37:48.721-03:00  INFO 1056384 --- [           main] [61633a46-a33d-48ca-916b-e36fe890752e] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 15ms userId=player-ten-years planId=-
2026-12-05T00:37:48.738-03:00  INFO 1056384 --- [           main] [b51d864b-663d-4203-add9-1976885f544e] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 14ms userId=player-ten-years planId=-
2026-12-05T00:37:48.755-03:00  INFO 1056384 --- [           main] [8692a0b8-d45c-47be-8c28-e9b8266ca0c6] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 15ms userId=player-ten-years planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#tokenAudien` - exit 0

```
2026-12-05T00:38:18.659-03:00  INFO 1056850 --- [           main] [92574770-f747-45b7-883b-607530a8d069] c.l.f.shared.web.RequestLogFilter        : POST - 200 60ms userId=- planId=-
2026-12-05T00:38:18.661-03:00  INFO 1056850 --- [           main] [d80b0edb-28fd-4f5c-8124-9f4dbbb84e4f] c.l.f.shared.web.RequestLogFilter        : GET - 302 0ms userId=- planId=-
2026-12-05T00:38:18.698-03:00  INFO 1056850 --- [           main] [06fc4227-5a64-4092-b3b1-e62c2403dead] c.l.f.shared.web.RequestLogFilter        : POST - 302 35ms userId=- planId=-
2026-12-05T00:38:18.706-03:00  INFO 1056850 --- [           main] [bbdccc92-9abb-4081-b133-8f2042e9c844] c.l.f.shared.web.RequestLogFilter        : GET - 302 6ms userId=- planId=-
2026-12-05T00:38:18.727-03:00  INFO 1056850 --- [           main] [204014b3-a8f7-41ff-957e-9416bf643b13] c.l.f.shared.web.RequestLogFilter        : POST - 302 19ms userId=- planId=-
2026-12-05T00:38:18.758-03:00  INFO 1056850 --- [           main] [191fba6a-6eda-4638-8a13-e021789368e7] c.l.f.shared.web.RequestLogFilter        : POST - 200 28ms userId=- planId=-
2026-12-05T00:38:18.926-03:00  INFO 1056850 --- [           main] [ebb568c9-d262-4045-b6c3-706090003074] c.l.f.shared.web.RequestLogFilter        : POST - 200 73ms userId=- planId=-
2026-12-05T00:38:18.943-03:00  INFO 1056850 --- [           main] [ac93ad61-acc6-4370-b7e6-645420235ee0] c.l.f.shared.web.RequestLogFilter        : POST - 200 16ms userId=- planId=-
2026-12-05T00:38:18.960-03:00  INFO 1056850 --- [           main] [419a9c8c-f291-4c1d-81a7-7618521203b3] c.l.f.shared.web.RequestLogFilter        : POST - 200 15ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#darumaToken` - exit 0

```
2026-12-05T00:38:48.154-03:00  INFO 1057323 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 10.086 seconds (process running for 11.151)
2026-12-05T00:38:48.601-03:00  WARN 1057323 --- [           main] [b7fe37a5-5d65-46bb-a7d2-5859e5466a7d] c.l.f.a.s.CimdRegisteredClientRepository : Client metadata document http://127.0.0.1:1/oauth/test-client could not be fetched: ResourceAccessException
2026-12-05T00:38:48.609-03:00  INFO 1057323 --- [           main] [b7fe37a5-5d65-46bb-a7d2-5859e5466a7d] c.l.f.shared.web.RequestLogFilter        : GET - 302 48ms userId=- planId=-
2026-12-05T00:38:48.886-03:00  INFO 1057323 --- [           main] [3ae76fa1-5d1d-4afe-9797-4fa4a1aa4100] c.l.f.shared.web.RequestLogFilter        : POST - 302 273ms userId=- planId=-
2026-12-05T00:38:48.918-03:00  INFO 1057323 --- [           main] [ee17032a-b402-4f71-aa4c-d90cbaeccab8] c.l.f.shared.web.RequestLogFilter        : GET - 302 30ms userId=- planId=-
2026-12-05T00:38:48.968-03:00  INFO 1057323 --- [           main] [38bde4d6-4664-4233-94d7-be68f7b9ba11] c.l.f.shared.web.RequestLogFilter        : POST - 302 49ms userId=- planId=-
2026-12-05T00:38:49.018-03:00  INFO 1057323 --- [           main] [bc5e38dc-4212-44ed-af65-997a4308717c] c.l.f.shared.web.RequestLogFilter        : POST - 200 48ms userId=- planId=-
2026-12-05T00:38:49.029-03:00  INFO 1057323 --- [           main] [258ae9a2-f75d-4826-8a58-574395889abf] c.l.f.shared.web.RequestLogFilter        : POST - 401 8ms userId=- planId=-
2026-12-05T00:38:49.107-03:00  INFO 1057323 --- [           main] [49a26104-8a12-43de-a2f0-aa5a3245594a] c.l.f.shared.web.RequestLogFilter        : GET - 401 75ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#findracoTok` - exit 0

```
2026-12-05T00:39:16.484-03:00  INFO 1057818 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:39:16.531-03:00  INFO 1057818 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:39:16.531-03:00  INFO 1057818 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:39:16.532-03:00  INFO 1057818 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:39:16.590-03:00  INFO 1057818 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 9.495 seconds (process running for 10.61)
2026-12-05T00:39:17.108-03:00  INFO 1057818 --- [           main] [19b4197a-8582-4338-a33e-5ee3084abaa4] c.l.f.shared.web.RequestLogFilter        : GET - 401 17ms userId=- planId=-
2026-12-05T00:39:17.122-03:00  INFO 1057818 --- [           main] [42aaddac-6bd6-4aba-a4c9-d0fdc18a98a2] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-05T00:39:17.127-03:00  INFO 1057818 --- [           main] [2c3c8e61-7e8a-451e-b370-d83e9b620148] c.l.f.shared.web.RequestLogFilter        : GET - 401 3ms userId=- planId=-
2026-12-05T00:39:17.129-03:00  INFO 1057818 --- [           main] [34d3eda0-bcaa-4f1e-b135-a44c5ba45a3d] c.l.f.shared.web.RequestLogFilter        : POST - 401 1ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaProtectedResourceMetadat` - exit 0

```
2026-12-05T00:39:44.588-03:00  INFO 1058281 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:39:44.590-03:00  INFO 1058281 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:39:44.591-03:00  INFO 1058281 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:39:44.592-03:00  INFO 1058281 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:39:44.641-03:00  INFO 1058281 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:39:44.641-03:00  INFO 1058281 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:39:44.642-03:00  INFO 1058281 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:39:44.676-03:00  INFO 1058281 --- [           main] [] .l.d.m.DarumaProtectedResourceMetadataIT : Started DarumaProtectedResourceMetadataIT in 9.307 seconds (process running for 10.366)
2026-12-05T00:39:45.052-03:00  INFO 1058281 --- [           main] [4ddaf97e-cb55-4fae-a760-ea416a98f24a] c.l.f.shared.web.RequestLogFilter        : GET /daruma/.well-known/oauth-protected-resource 200 34ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#sessionsDoNotC` - exit 0

```
2026-12-05T00:40:14.053-03:00  INFO 1058741 --- [           main] [80854bef-f237-4418-b98b-93d0d4f49ff9] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/login 200 55ms userId=- planId=-
2026-12-05T00:40:14.086-03:00  INFO 1058741 --- [           main] [cf49c3fd-07cd-472e-9212-f383aaac828f] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 401 31ms userId=- planId=-
2026-12-05T00:40:14.121-03:00  INFO 1058741 --- [           main] [f915611f-9e4a-4c08-a8ec-0dab85833546] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 401 5ms userId=- planId=-
2026-12-05T00:40:14.137-03:00  INFO 1058741 --- [           main] [25da739c-d4b9-4da1-a266-f5985cd729ff] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 9ms userId=- planId=-
2026-12-05T00:40:14.155-03:00  INFO 1058741 --- [           main] [c97beba0-fa7e-44bc-a37a-4d65f1bd16e2] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 16ms userId=- planId=-
2026-12-05T00:40:14.161-03:00  INFO 1058741 --- [           main] [535fb89e-470b-4dd0-9e39-aed20b28b3ac] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/logout 204 5ms userId=- planId=-
2026-12-05T00:40:14.165-03:00  INFO 1058741 --- [           main] [30b2b722-a5d3-4119-be77-4738966d0620] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/logout 204 3ms userId=- planId=-
2026-12-05T00:40:14.172-03:00  INFO 1058741 --- [           main] [631d7ab0-a08c-4018-811e-2369a3955044] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 5ms userId=- planId=-
2026-12-05T00:40:14.183-03:00  INFO 1058741 --- [           main] [6c0e4ee9-67ef-47f0-afb2-ae96e4447102] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 9ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#cookieIsHostOn` - exit 0

```
2026-12-05T00:40:41.488-03:00  INFO 1059204 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:40:41.490-03:00  INFO 1059204 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:40:41.491-03:00  INFO 1059204 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:40:41.492-03:00  INFO 1059204 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:40:41.537-03:00  INFO 1059204 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:40:41.538-03:00  INFO 1059204 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:40:41.539-03:00  INFO 1059204 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:40:41.572-03:00  INFO 1059204 --- [           main] [] com.lcs.findraco.auth.DarumaSessionIT    : Started DarumaSessionIT in 9.212 seconds (process running for 10.25)
2026-12-05T00:40:42.336-03:00  INFO 1059204 --- [           main] [fbf9817b-60cf-48d5-9061-e525a7701841] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/login 200 357ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#playerIsIssu` - exit 0

```
2026-12-05T00:41:09.762-03:00  INFO 1059655 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:41:09.763-03:00  INFO 1059655 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:41:09.765-03:00  INFO 1059655 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:41:09.765-03:00  INFO 1059655 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:41:09.767-03:00  INFO 1059655 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:41:09.814-03:00  INFO 1059655 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:41:09.814-03:00  INFO 1059655 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:41:09.815-03:00  INFO 1059655 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:41:09.849-03:00  INFO 1059655 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 9.489 seconds (process running for 10.517)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#darumaRoleCa` - exit 0

```
2026-12-05T00:41:39.844-03:00  INFO 1060159 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:41:39.844-03:00  INFO 1060159 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:41:39.846-03:00  INFO 1060159 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:41:39.847-03:00  INFO 1060159 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:41:39.848-03:00  INFO 1060159 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:41:39.902-03:00  INFO 1060159 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:41:39.902-03:00  INFO 1060159 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:41:39.904-03:00  INFO 1060159 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-05T00:41:39.942-03:00  INFO 1060159 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 10.127 seconds (process running for 11.208)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDepen` - exit 0

```
00:41:52.246 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
00:41:54.118 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsN` - exit 0

```
2026-12-05T00:42:13.102-03:00  INFO 1060874 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:42:13.104-03:00  INFO 1060874 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-05T00:42:13.143-03:00  INFO 1060874 --- [           main] [] com.lcs.findraco.shared.LogHygieneIT     : Started LogHygieneIT in 9.323 seconds (process running for 10.383)
2026-12-05T00:42:13.710-03:00  INFO 1060874 --- [           main] [a64770a0-2ca7-4413-8ae7-c9b5186f0307] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 187ms userId=hygiene-player planId=-
2026-12-05T00:42:13.752-03:00  INFO 1060874 --- [           main] [6b0b61e4-857f-420d-98ac-5639b3410946] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-05T00:42:13.780-03:00  INFO 1060874 --- [           main] [6b0b61e4-857f-420d-98ac-5639b3410946] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 53ms userId=hygiene-player planId=-
2026-12-05T00:42:13.789-03:00  INFO 1060874 --- [           main] [a9e59e8e-1948-4aa3-ad83-bc0b89da5120] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=hygiene-player planId=-
2026-12-05T00:42:13.836-03:00  INFO 1060874 --- [           main] [d8ba626f-ff6b-42ad-93eb-38f70e558489] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=hygiene-player outcome=ok durationMs=31
2026-12-05T00:42:13.851-03:00  INFO 1060874 --- [           main] [d8ba626f-ff6b-42ad-93eb-38f70e558489] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 60ms userId=hygiene-player planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AuthenticationIT,SessionIT,Aut` - exit 0

```
2026-12-05T00:42:51.396-03:00  WARN 1061363 --- [           main] [77ed2296-51df-452c-b0b2-21b73c005a3c] c.l.f.shared.ratelimit.RateLimiter       : Rate limit MCP_USER exceeded; retry in 3600s
2026-12-05T00:42:51.397-03:00  INFO 1061363 --- [           main] [77ed2296-51df-452c-b0b2-21b73c005a3c] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_plans user=1 plan=null outcome=rate-limited durationMs=0
2026-12-05T00:42:51.397-03:00  INFO 1061363 --- [           main] [77ed2296-51df-452c-b0b2-21b73c005a3c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 3ms userId=1 planId=-
2026-12-05T00:42:51.453-03:00  INFO 1061363 --- [           main] [61a9773b-f341-4abe-9a42-6afaeb995456] c.l.f.shared.web.RequestLogFilter        : POST - 401 1ms userId=- planId=-
2026-12-05T00:42:51.454-03:00  INFO 1061363 --- [           main] [d223f2ca-d0c6-4571-a6da-1d55dc096b87] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-05T00:42:51.504-03:00  INFO 1061363 --- [           main] [0b419165-3f4c-45d5-b8af-708aa2005636] c.l.f.shared.web.RequestLogFilter        : GET - 200 1ms userId=- planId=-
2026-12-05T00:42:51.505-03:00  INFO 1061363 --- [           main] [ec3a8dc8-25a4-46c1-9da3-c21026a867ac] c.l.f.shared.web.RequestLogFilter        : GET - 200 0ms userId=- planId=-
2026-12-05T00:42:51.551-03:00  INFO 1061363 --- [           main] [5dee2bc9-dadc-49e9-be0a-056ab21de0b2] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-05T00:42:51.553-03:00  INFO 1061363 --- [           main] [803998b8-e15d-4b72-a58f-2f6c4ab4edbf] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsF` - exit 0

```
2026-12-05T00:43:18.926-03:00  INFO 1061905 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:43:18.928-03:00  INFO 1061905 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:43:18.929-03:00  INFO 1061905 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:43:18.930-03:00  INFO 1061905 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:43:18.974-03:00  INFO 1061905 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:43:18.974-03:00  INFO 1061905 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:43:18.975-03:00  INFO 1061905 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:43:19.010-03:00  INFO 1061905 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 9.321 seconds (process running for 10.413)
2026-12-05T00:43:19.521-03:00  INFO 1061905 --- [           main] [50c8ba1b-a806-4b97-a525-f2bbe175cf0a] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/export 200 123ms userId=player-account planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDa` - exit 0

```
2026-12-05T00:43:47.286-03:00  INFO 1062364 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:43:47.289-03:00  INFO 1062364 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:43:47.290-03:00  INFO 1062364 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:43:47.291-03:00  INFO 1062364 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:43:47.336-03:00  INFO 1062364 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:43:47.337-03:00  INFO 1062364 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:43:47.338-03:00  INFO 1062364 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:43:47.371-03:00  INFO 1062364 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 9.602 seconds (process running for 10.678)
2026-12-05T00:43:47.965-03:00  INFO 1062364 --- [           main] [a57682a0-97cb-4af5-a7fa-5e611ba735b8] c.l.f.shared.web.RequestLogFilter        : DELETE /api/daruma/data 204 120ms userId=player-account planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#semRegistroCostsNot` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#nightIsJudgedInT` - exit 0

```
2026-12-05T00:44:18.598-03:00  INFO 1063057 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-05T00:44:18.599-03:00  INFO 1063057 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:44:18.601-03:00  INFO 1063057 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:44:18.602-03:00  INFO 1063057 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:44:18.603-03:00  INFO 1063057 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:44:18.651-03:00  INFO 1063057 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:44:18.651-03:00  INFO 1063057 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:44:18.652-03:00  INFO 1063057 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:44:18.691-03:00  INFO 1063057 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.315 seconds (process running for 10.432)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKey` - exit 0

```
2026-12-05T00:44:46.610-03:00  INFO 1063509 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:44:46.611-03:00  INFO 1063509 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:44:46.612-03:00  INFO 1063509 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:44:46.656-03:00  INFO 1063509 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:44:46.657-03:00  INFO 1063509 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:44:46.658-03:00  INFO 1063509 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:44:46.690-03:00  INFO 1063509 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.357 seconds (process running for 10.406)
2026-12-05T00:44:47.302-03:00  INFO 1063509 --- [           main] [babc5542-ab2f-496b-9e96-06a02bf8ace0] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 149ms userId=player-record planId=-
2026-12-05T00:44:47.324-03:00  INFO 1063509 --- [           main] [57273d89-77b1-4941-bb5a-c38f7b832ba0] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 9ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevel` - exit 0

```
2026-12-05T00:45:14.833-03:00  INFO 1064011 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-05T00:45:14.835-03:00  INFO 1064011 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-05T00:45:14.836-03:00  INFO 1064011 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-05T00:45:14.838-03:00  INFO 1064011 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-05T00:45:14.884-03:00  INFO 1064011 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-05T00:45:14.884-03:00  INFO 1064011 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-05T00:45:14.885-03:00  INFO 1064011 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:45:14.918-03:00  INFO 1064011 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.349 seconds (process running for 10.525)
2026-12-05T00:45:15.446-03:00  INFO 1064011 --- [           main] [20aa8bbb-d901-4a47-898a-7d9c50697fd0] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 159ms userId=player-nobody planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#openWeekListsUnreco` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#replyListsOpe` - exit 0

```
2026-12-05T00:45:47.491-03:00  INFO 1064691 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-05T00:45:47.525-03:00  INFO 1064691 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 9.811 seconds (process running for 10.861)
2026-12-05T00:45:48.010-03:00  INFO 1064691 --- [           main] [16c2442d-90ef-4e1b-bef1-dae1ae5aa104] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-05T00:45:48.032-03:00  INFO 1064691 --- [           main] [16c2442d-90ef-4e1b-bef1-dae1ae5aa104] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 149ms userId=player-tools planId=-
2026-12-05T00:45:48.045-03:00  INFO 1064691 --- [           main] [3f7be525-4be9-43f5-a1c9-5485d9725478] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 8ms userId=player-tools planId=-
2026-12-05T00:45:48.107-03:00  INFO 1064691 --- [           main] [f8af55d6-617b-445c-a311-9c50a3099c8b] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=ver_personagem player=player-tools outcome=ok durationMs=48
2026-12-05T00:45:48.122-03:00  INFO 1064691 --- [           main] [f8af55d6-617b-445c-a311-9c50a3099c8b] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 76ms userId=player-tools planId=-
2026-12-05T00:45:48.149-03:00  INFO 1064691 --- [           main] [bd0f9848-d005-4c0e-ac55-97753a7c4811] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=21
2026-12-05T00:45:48.150-03:00  INFO 1064691 --- [           main] [bd0f9848-d005-4c0e-ac55-97753a7c4811] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 26ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaConsentPostIT' -Dsurefir` - exit 0

```
2026-12-05T00:46:16.157-03:00  INFO 1065149 --- [           main] [28c09d50-68aa-401b-83c6-fa7e0f36ff08] c.l.f.shared.web.RequestLogFilter        : GET - 302 47ms userId=- planId=-
2026-12-05T00:46:16.475-03:00  INFO 1065149 --- [           main] [d6830098-dcbc-4eb0-977e-f65487654301] c.l.f.shared.web.RequestLogFilter        : POST - 302 314ms userId=- planId=-
2026-12-05T00:46:16.506-03:00  INFO 1065149 --- [           main] [904b0d0d-6d61-416c-825a-d94e4a33667f] c.l.f.shared.web.RequestLogFilter        : GET - 302 29ms userId=- planId=-
2026-12-05T00:46:16.558-03:00  INFO 1065149 --- [           main] [df80b69a-26b8-4974-85e6-74c25c14d802] c.l.f.shared.web.RequestLogFilter        : POST - 302 50ms userId=- planId=-
2026-12-05T00:46:16.655-03:00  INFO 1065149 --- [           main] [29c6dbdc-9238-4234-b06b-5393b52ccece] c.l.f.shared.web.RequestLogFilter        : POST - 200 46ms userId=- planId=-
2026-12-05T00:46:16.714-03:00  INFO 1065149 --- [           main] [d70099ab-24f4-4ca2-b042-c56915ae6de1] c.l.f.shared.web.RequestLogFilter        : GET - 302 0ms userId=- planId=-
2026-12-05T00:46:16.782-03:00  INFO 1065149 --- [           main] [57f46e20-8328-425d-9377-a690eb33f4da] c.l.f.shared.web.RequestLogFilter        : POST - 302 67ms userId=- planId=-
2026-12-05T00:46:16.789-03:00  INFO 1065149 --- [           main] [259253a1-ae5d-4d2b-b8ce-bc594ea967f3] c.l.f.shared.web.RequestLogFilter        : GET - 302 5ms userId=- planId=-
2026-12-05T00:46:16.796-03:00  INFO 1065149 --- [           main] [eb971fc9-7287-4553-9b73-53d4023823e4] c.l.f.shared.web.RequestLogFilter        : POST - 302 5ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
