# daruma-v0 proofs

**HEAD**: 737fcd89
**Tree**: clean
**Shell**: /bin/sh
**Result**: 67 pass, 0 fail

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
| C41 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#plannedPauseMarksNight` | pass |
| C42 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#pauseStartingTodayIsRe` | pass |
| C43 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedNightNeitherC` | pass |
| C44 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedWeekScalesGoa` | pass |
| C45 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#cancelRemovesFutureAnd` | pass |
| C46 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsF` | pass |
| C47 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDa` | pass |
| C48 | `run daruma / ✓ AccountPage > deletes only after typing APAGAR` | pass |
| C49 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#semRegistroCostsNot` | pass |
| C50 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#nightIsJudgedInT` | pass |
| C51 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKey` | pass |
| C52 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevel` | pass |
| C53 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordOnPausedNi` | pass |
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
 ✓ |unit| src/features/account/AccountPage.test.tsx > AccountPage > deletes only after typing APAGAR 319ms
 ✓ |unit| src/features/account/AccountPage.test.tsx > AccountPage > downloads the export as a JSON file 30ms
 ✓ |unit| src/features/account/AccountPage.test.tsx > AccountPage > shows the failure and stays signed in when the deletion does not reach the API 93ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > records the default night and confirms it 62ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > records the night the server picks at tap time, not the one loaded earlier 54ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > signs in through the Daruma session and opens the character 386ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > shows the wrong-password copy and stays on the sign-in 138ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > offers to change a night already registered 39ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > keeps the buttons enabled when the API is unreachable 47ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > shows the nights without a record and the deadline 15ms

 Test Files  14 passed (14)
      Tests  77 passed (77)
   Start at  23:14:25
   Duration  12.20s (transform 3.20s, setup 44.38s, collect 19.02s, tests 4.79s, environment 81.40s, prepare 2.39s)
```

`Run unit` - exit 0

```
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the wrong-credentials message for a bare ?error 10ms
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the rate-limit message for ?error=rate-limited 7ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > posts the decision to the authorization server 183ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > lists what a findraco grant allows 17ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > lists what a Daruma grant allows 23ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > posts each Daruma scope as its own field 27ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > asks which host the pending request redirects to 18ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > offers no decision when the app is unknown 17ms

 Test Files  4 passed (4)
      Tests  15 passed (15)
   Start at  23:14:40
   Duration  1.67s (transform 342ms, setup 641ms, collect 894ms, tests 525ms, environment 2.36s, prepare 264ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnIm` - exit 0

```
2026-12-04T23:15:09.506-03:00  INFO 952123 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:15:09.509-03:00  INFO 952123 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:15:09.510-03:00  INFO 952123 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:15:09.512-03:00  INFO 952123 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:15:09.575-03:00  INFO 952123 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:15:09.576-03:00  INFO 952123 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:15:09.578-03:00  INFO 952123 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:15:09.617-03:00  INFO 952123 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 14.808 seconds (process running for 16.201)
2026-12-04T23:15:10.451-03:00  INFO 952123 --- [           main] [037bfe0c-a3c7-498c-a07c-6f5ef0c14128] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 211ms userId=player-record planId=-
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
2026-12-04T23:15:46.559-03:00  INFO 953065 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:15:46.561-03:00  INFO 953065 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:15:46.563-03:00  INFO 953065 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:15:46.565-03:00  INFO 953065 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:15:46.617-03:00  INFO 953065 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:15:46.618-03:00  INFO 953065 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:15:46.620-03:00  INFO 953065 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:15:46.662-03:00  INFO 953065 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.727 seconds (process running for 13.121)
2026-12-04T23:15:47.260-03:00  INFO 953065 --- [           main] [9b171a96-ae3e-41a2-9810-8756fa6a452e] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 422 182ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupers` - exit 0

```
2026-12-04T23:16:20.166-03:00  INFO 953525 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:16:20.166-03:00  INFO 953525 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:16:20.177-03:00  INFO 953525 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:16:20.178-03:00  INFO 953525 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:16:20.180-03:00  INFO 953525 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:16:20.251-03:00  INFO 953525 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:16:20.251-03:00  INFO 953525 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:16:20.252-03:00  INFO 953525 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:16:20.293-03:00  INFO 953525 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 12.877 seconds (process running for 14.109)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadli` - exit 0

```
2026-12-04T23:16:52.348-03:00  INFO 954015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:16:52.349-03:00  INFO 954015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:16:52.351-03:00  INFO 954015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:16:52.352-03:00  INFO 954015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:16:52.354-03:00  INFO 954015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:16:52.405-03:00  INFO 954015 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:16:52.405-03:00  INFO 954015 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:16:52.407-03:00  INFO 954015 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:16:52.446-03:00  INFO 954015 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.912 seconds (process running for 13.317)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIs` - exit 0

```
2026-12-04T23:17:23.480-03:00  INFO 954553 --- [           main] [bc5e7cee-24ea-4b0d-9dc2-9d750798de74] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 99ms userId=player-tools planId=-
2026-12-04T23:17:23.545-03:00  INFO 954553 --- [           main] [64aa3801-6c49-4cac-9095-51260fb5bbe6] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=ok durationMs=11
2026-12-04T23:17:23.546-03:00  INFO 954553 --- [           main] [64aa3801-6c49-4cac-9095-51260fb5bbe6] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 16ms userId=player-tools planId=-
2026-12-04T23:17:23.569-03:00  INFO 954553 --- [           main] [a252409c-1df0-44b3-9aa6-b9c295272195] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=6
2026-12-04T23:17:23.570-03:00  INFO 954553 --- [           main] [a252409c-1df0-44b3-9aa6-b9c295272195] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 10ms userId=player-tools planId=-
2026-12-04T23:17:23.585-03:00  INFO 954553 --- [           main] [a4102323-40b9-4512-bb34-cfc067d02aa4] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=9
2026-12-04T23:17:23.586-03:00  INFO 954553 --- [           main] [a4102323-40b9-4512-bb34-cfc067d02aa4] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 14ms userId=player-tools planId=-
2026-12-04T23:17:23.599-03:00  INFO 954553 --- [           main] [8ffba0c3-6c6a-4c4c-956e-fa235ceb0158] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=3
2026-12-04T23:17:23.600-03:00  INFO 954553 --- [           main] [8ffba0c3-6c6a-4c4c-956e-fa235ceb0158] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 8ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#aFolgaCanBeRe` - exit 0

```
2026-12-04T23:17:52.949-03:00  INFO 955092 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:17:52.950-03:00  INFO 955092 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:17:52.952-03:00  INFO 955092 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:17:52.953-03:00  INFO 955092 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:17:52.954-03:00  INFO 955092 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:17:53.007-03:00  INFO 955092 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:17:53.007-03:00  INFO 955092 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:17:53.009-03:00  INFO 955092 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:17:53.049-03:00  INFO 955092 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 10.511 seconds (process running for 11.714)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#secondFolgaInAWe` - exit 0

```
2026-12-04T23:18:22.548-03:00  INFO 955564 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:18:22.549-03:00  INFO 955564 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:18:22.551-03:00  INFO 955564 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:18:22.552-03:00  INFO 955564 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:18:22.554-03:00  INFO 955564 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:18:22.616-03:00  INFO 955564 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:18:22.617-03:00  INFO 955564 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:18:22.618-03:00  INFO 955564 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:18:22.657-03:00  INFO 955564 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.558 seconds (process running for 11.794)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#nightWithoutFactIs` - exit 0

```
2026-12-04T23:18:53.599-03:00  INFO 956166 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:18:53.601-03:00  INFO 956166 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:18:53.604-03:00  INFO 956166 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:18:53.675-03:00  INFO 956166 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:18:53.676-03:00  INFO 956166 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:18:53.678-03:00  INFO 956166 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:18:53.716-03:00  INFO 956166 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 11.058 seconds (process running for 12.397)
2026-12-04T23:18:54.284-03:00  INFO 956166 --- [           main] [4b41350f-f18e-470e-a900-b66b6a5d6c72] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 170ms userId=player-character planId=-
2026-12-04T23:18:54.357-03:00  INFO 956166 --- [           main] [fdbd0e55-459b-4b3f-aea5-34964f70a34f] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 9ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#lateRecordScores` - exit 0

```
2026-12-04T23:19:24.869-03:00  INFO 956657 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:19:24.869-03:00  INFO 956657 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:19:24.872-03:00  INFO 956657 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:19:24.873-03:00  INFO 956657 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:19:24.874-03:00  INFO 956657 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:19:24.930-03:00  INFO 956657 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:19:24.930-03:00  INFO 956657 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:19:24.932-03:00  INFO 956657 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:19:24.976-03:00  INFO 956657 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.777 seconds (process running for 12.057)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordAfterWindo` - exit 0

```
2026-12-04T23:19:54.735-03:00  INFO 957132 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:19:54.736-03:00  INFO 957132 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:19:54.738-03:00  INFO 957132 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:19:54.739-03:00  INFO 957132 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:19:54.741-03:00  INFO 957132 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:19:54.797-03:00  INFO 957132 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:19:54.797-03:00  INFO 957132 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:19:54.798-03:00  INFO 957132 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:19:54.838-03:00  INFO 957132 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.526 seconds (process running for 11.738)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoit` - exit 0

```
2026-12-04T23:20:25.944-03:00  INFO 957617 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:20:25.944-03:00  INFO 957617 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:20:25.946-03:00  INFO 957617 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:20:25.985-03:00  INFO 957617 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 11.151 seconds (process running for 12.493)
2026-12-04T23:20:26.550-03:00  INFO 957617 --- [           main] [b659758e-d9dc-4a6c-8b29-ae9c19229c1d] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T23:20:26.573-03:00  INFO 957617 --- [           main] [b659758e-d9dc-4a6c-8b29-ae9c19229c1d] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 179ms userId=player-tools planId=-
2026-12-04T23:20:26.588-03:00  INFO 957617 --- [           main] [cbbb7f9b-b1a7-4a38-b23b-1a78dc1c5e65] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 9ms userId=player-tools planId=-
2026-12-04T23:20:26.676-03:00  INFO 957617 --- [           main] [e1882624-f79f-4811-a085-98182496a565] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=66
2026-12-04T23:20:26.692-03:00  INFO 957617 --- [           main] [e1882624-f79f-4811-a085-98182496a565] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 101ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWit` - exit 0

```
2026-12-04T23:20:57.100-03:00  INFO 958153 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:20:57.101-03:00  INFO 958153 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:20:57.102-03:00  INFO 958153 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:20:57.163-03:00  INFO 958153 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:20:57.163-03:00  INFO 958153 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:20:57.165-03:00  INFO 958153 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:20:57.206-03:00  INFO 958153 --- [           main] [] com.lcs.daruma.mcp.DarumaToolScopeIT     : Started DarumaToolScopeIT in 10.828 seconds (process running for 12.179)
2026-12-04T23:20:57.639-03:00  INFO 958153 --- [           main] [f3caf1e8-9a54-4df8-a1cf-e4cbc9347e24] c.l.f.shared.web.RequestLogFilter        : POST - 403 18ms userId=player-scope planId=-
2026-12-04T23:20:57.645-03:00  INFO 958153 --- [           main] [ef926154-b7e0-40ee-ad40-f6a9b6150e76] c.l.f.shared.web.RequestLogFilter        : POST - 403 1ms userId=player-scope planId=-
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
2026-12-04T23:21:36.010-03:00  INFO 959212 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:21:36.011-03:00  INFO 959212 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:21:36.013-03:00  INFO 959212 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:21:36.013-03:00  INFO 959212 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:21:36.015-03:00  INFO 959212 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:21:36.060-03:00  INFO 959212 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:21:36.061-03:00  INFO 959212 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:21:36.062-03:00  INFO 959212 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:21:36.095-03:00  INFO 959212 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.202 seconds (process running for 12.591)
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
2026-12-04T23:22:17.841-03:00  INFO 960997 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:22:17.842-03:00  INFO 960997 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:22:17.843-03:00  INFO 960997 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:22:17.888-03:00  INFO 960997 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:22:17.888-03:00  INFO 960997 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:22:17.889-03:00  INFO 960997 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:22:17.922-03:00  INFO 960997 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.577 seconds (process running for 10.723)
2026-12-04T23:22:18.439-03:00  INFO 960997 --- [           main] [81b9d2d1-ef5d-4e24-84bf-bd3bac59f67f] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 145ms userId=player-character planId=-
2026-12-04T23:22:18.523-03:00  INFO 960997 --- [           main] [b47b64d6-0538-4be8-b06d-1fb544f9b04b] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 39ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ScorePerformanceIT#tenYearsOfF` - exit 0

```
2026-12-04T23:22:47.044-03:00  INFO 961526 --- [           main] [546e3e00-d18c-48b3-933c-467225151369] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-04T23:22:47.057-03:00  INFO 961526 --- [           main] [e4767e6e-8763-4c0f-8e4e-394f16a0b61b] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 10ms userId=player-ten-years planId=-
2026-12-04T23:22:47.072-03:00  INFO 961526 --- [           main] [31ff0b04-9379-4e20-be38-3fa34dd0ab9e] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-04T23:22:47.089-03:00  INFO 961526 --- [           main] [79776f90-18f3-4909-825b-7b90564a03d1] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-04T23:22:47.104-03:00  INFO 961526 --- [           main] [6c297795-18ae-4daa-9720-2df258673183] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-04T23:22:47.117-03:00  INFO 961526 --- [           main] [f5486fdc-f9a9-4652-8e09-5b8588a71b6d] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 10ms userId=player-ten-years planId=-
2026-12-04T23:22:47.132-03:00  INFO 961526 --- [           main] [b1dcdac2-8145-424b-907a-8a9df30265b7] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-04T23:22:47.146-03:00  INFO 961526 --- [           main] [4a6fddf8-f13e-4769-9a15-e50523665cfc] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 11ms userId=player-ten-years planId=-
2026-12-04T23:22:47.159-03:00  INFO 961526 --- [           main] [eee3ec7b-fbd9-4199-8a91-c1af5e5b58ec] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 10ms userId=player-ten-years planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#tokenAudien` - exit 0

```
2026-12-04T23:23:14.555-03:00  INFO 962002 --- [           main] [0aecf8f9-717f-4055-9311-7d00c81a8062] c.l.f.shared.web.RequestLogFilter        : POST - 200 52ms userId=- planId=-
2026-12-04T23:23:14.557-03:00  INFO 962002 --- [           main] [b1ef457f-5356-45c1-882f-79d223102f81] c.l.f.shared.web.RequestLogFilter        : GET - 302 0ms userId=- planId=-
2026-12-04T23:23:14.621-03:00  INFO 962002 --- [           main] [c5acce74-7ec0-4f93-9f80-b202994adc9c] c.l.f.shared.web.RequestLogFilter        : POST - 302 63ms userId=- planId=-
2026-12-04T23:23:14.627-03:00  INFO 962002 --- [           main] [c539aba6-5717-4398-b6c8-612b69f3f01b] c.l.f.shared.web.RequestLogFilter        : GET - 302 4ms userId=- planId=-
2026-12-04T23:23:14.641-03:00  INFO 962002 --- [           main] [e7b2b8ef-9dc0-4d8c-acae-b694d1185b16] c.l.f.shared.web.RequestLogFilter        : POST - 302 12ms userId=- planId=-
2026-12-04T23:23:14.663-03:00  INFO 962002 --- [           main] [bdbb7a15-b04a-4f08-9756-5719dc4a5dbd] c.l.f.shared.web.RequestLogFilter        : POST - 200 20ms userId=- planId=-
2026-12-04T23:23:14.749-03:00  INFO 962002 --- [           main] [c03701a9-5be9-45a1-ae5a-a6a71a184bc9] c.l.f.shared.web.RequestLogFilter        : POST - 200 27ms userId=- planId=-
2026-12-04T23:23:14.766-03:00  INFO 962002 --- [           main] [9a96cd16-a933-41dc-814d-dadf04696fde] c.l.f.shared.web.RequestLogFilter        : POST - 200 16ms userId=- planId=-
2026-12-04T23:23:14.783-03:00  INFO 962002 --- [           main] [f0958104-5807-495c-ae2c-800a5a343a26] c.l.f.shared.web.RequestLogFilter        : POST - 200 15ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#darumaToken` - exit 0

```
2026-12-04T23:23:41.599-03:00  INFO 962500 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 9.499 seconds (process running for 10.577)
2026-12-04T23:23:42.062-03:00  WARN 962500 --- [           main] [2e5325e9-b886-45ce-b8cd-b39440195f8a] c.l.f.a.s.CimdRegisteredClientRepository : Client metadata document http://127.0.0.1:1/oauth/test-client could not be fetched: ResourceAccessException
2026-12-04T23:23:42.070-03:00  INFO 962500 --- [           main] [2e5325e9-b886-45ce-b8cd-b39440195f8a] c.l.f.shared.web.RequestLogFilter        : GET - 302 52ms userId=- planId=-
2026-12-04T23:23:42.444-03:00  INFO 962500 --- [           main] [55620f31-f0f2-4959-af93-9069904787ec] c.l.f.shared.web.RequestLogFilter        : POST - 302 369ms userId=- planId=-
2026-12-04T23:23:42.539-03:00  INFO 962500 --- [           main] [13d375e5-c849-4002-a27a-67fb07f05cf4] c.l.f.shared.web.RequestLogFilter        : GET - 302 90ms userId=- planId=-
2026-12-04T23:23:42.621-03:00  INFO 962500 --- [           main] [62dc5512-178a-4795-83e3-d1ef9f3d5f9f] c.l.f.shared.web.RequestLogFilter        : POST - 302 79ms userId=- planId=-
2026-12-04T23:23:42.677-03:00  INFO 962500 --- [           main] [02213a4d-85b0-4f30-9040-63e21c2de477] c.l.f.shared.web.RequestLogFilter        : POST - 200 54ms userId=- planId=-
2026-12-04T23:23:42.686-03:00  INFO 962500 --- [           main] [7232afff-4b9d-472d-9026-74c06643472f] c.l.f.shared.web.RequestLogFilter        : POST - 401 8ms userId=- planId=-
2026-12-04T23:23:42.790-03:00  INFO 962500 --- [           main] [62a75c13-136f-49a2-9fd7-015368032f71] c.l.f.shared.web.RequestLogFilter        : GET - 401 100ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#findracoTok` - exit 0

```
2026-12-04T23:24:09.979-03:00  INFO 963002 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:24:10.026-03:00  INFO 963002 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:24:10.026-03:00  INFO 963002 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:24:10.028-03:00  INFO 963002 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:24:10.064-03:00  INFO 963002 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 9.837 seconds (process running for 10.915)
2026-12-04T23:24:10.722-03:00  INFO 963002 --- [           main] [d94cbd9b-447f-41c1-9732-60d3c7ea624a] c.l.f.shared.web.RequestLogFilter        : GET - 401 24ms userId=- planId=-
2026-12-04T23:24:10.729-03:00  INFO 963002 --- [           main] [00496da3-444f-4d14-b920-acaec7bef358] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T23:24:10.733-03:00  INFO 963002 --- [           main] [a92c6880-1dea-4d74-b0a1-013ace893fd3] c.l.f.shared.web.RequestLogFilter        : GET - 401 3ms userId=- planId=-
2026-12-04T23:24:10.736-03:00  INFO 963002 --- [           main] [01f3015e-7974-4888-9957-940f6c19fef5] c.l.f.shared.web.RequestLogFilter        : POST - 401 1ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaProtectedResourceMetadat` - exit 0

```
2026-12-04T23:24:42.678-03:00  INFO 963822 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:24:42.681-03:00  INFO 963822 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:24:42.683-03:00  INFO 963822 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:24:42.685-03:00  INFO 963822 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:24:42.744-03:00  INFO 963822 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:24:42.745-03:00  INFO 963822 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:24:42.746-03:00  INFO 963822 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:24:42.786-03:00  INFO 963822 --- [           main] [] .l.d.m.DarumaProtectedResourceMetadataIT : Started DarumaProtectedResourceMetadataIT in 10.987 seconds (process running for 12.245)
2026-12-04T23:24:43.205-03:00  INFO 963822 --- [           main] [f99ac8b0-d368-4deb-a8b5-6140101d7e96] c.l.f.shared.web.RequestLogFilter        : GET /daruma/.well-known/oauth-protected-resource 200 40ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#sessionsDoNotC` - exit 0

```
2026-12-04T23:25:14.884-03:00  INFO 964533 --- [           main] [c15f5cb7-cfe9-446b-a30a-3f4184c6b685] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/login 200 84ms userId=- planId=-
2026-12-04T23:25:14.922-03:00  INFO 964533 --- [           main] [aedf1056-51c0-4dcb-889a-0dcb1c97f407] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 401 36ms userId=- planId=-
2026-12-04T23:25:14.973-03:00  INFO 964533 --- [           main] [399077e5-3a6f-4c22-89e5-9d6c7e6f97bc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 401 9ms userId=- planId=-
2026-12-04T23:25:14.987-03:00  INFO 964533 --- [           main] [3a7b8847-7ee6-4462-8ed2-038a3c509322] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 13ms userId=- planId=-
2026-12-04T23:25:15.011-03:00  INFO 964533 --- [           main] [069f7468-c62f-4c1c-9cb9-82975b62a0ec] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 22ms userId=- planId=-
2026-12-04T23:25:15.021-03:00  INFO 964533 --- [           main] [45726666-8cc5-466b-a2ce-814ee8f4a6b7] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/logout 204 7ms userId=- planId=-
2026-12-04T23:25:15.029-03:00  INFO 964533 --- [           main] [fa419cb8-4db3-408c-8142-4f12ebd778df] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/logout 204 6ms userId=- planId=-
2026-12-04T23:25:15.039-03:00  INFO 964533 --- [           main] [704626a4-188e-4f1b-80d4-ad5c423233d4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 8ms userId=- planId=-
2026-12-04T23:25:15.057-03:00  INFO 964533 --- [           main] [c5ec4984-96c2-40bf-80c7-919a24559236] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 16ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#cookieIsHostOn` - exit 0

```
2026-12-04T23:25:46.832-03:00  INFO 965041 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:25:46.834-03:00  INFO 965041 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:25:46.835-03:00  INFO 965041 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:25:46.837-03:00  INFO 965041 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:25:46.891-03:00  INFO 965041 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:25:46.891-03:00  INFO 965041 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:25:46.893-03:00  INFO 965041 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:25:46.937-03:00  INFO 965041 --- [           main] [] com.lcs.findraco.auth.DarumaSessionIT    : Started DarumaSessionIT in 11.443 seconds (process running for 12.952)
2026-12-04T23:25:47.813-03:00  INFO 965041 --- [           main] [75076205-7e8d-4c6f-84dd-287d6d945fc7] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/login 200 424ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#playerIsIssu` - exit 0

```
2026-12-04T23:26:18.475-03:00  INFO 965618 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:26:18.476-03:00  INFO 965618 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:26:18.479-03:00  INFO 965618 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:26:18.481-03:00  INFO 965618 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:26:18.483-03:00  INFO 965618 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:26:18.558-03:00  INFO 965618 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:26:18.558-03:00  INFO 965618 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:26:18.560-03:00  INFO 965618 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:26:18.599-03:00  INFO 965618 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 10.574 seconds (process running for 11.755)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#darumaRoleCa` - exit 0

```
2026-12-04T23:26:50.659-03:00  INFO 966210 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:26:50.659-03:00  INFO 966210 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:26:50.661-03:00  INFO 966210 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:26:50.662-03:00  INFO 966210 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:26:50.664-03:00  INFO 966210 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:26:50.714-03:00  INFO 966210 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:26:50.714-03:00  INFO 966210 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:26:50.715-03:00  INFO 966210 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:26:50.761-03:00  INFO 966210 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 11.632 seconds (process running for 13.037)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDepen` - exit 0

```
23:27:02.949 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
23:27:05.187 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsN` - exit 0

```
2026-12-04T23:27:27.192-03:00  INFO 967173 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:27:27.194-03:00  INFO 967173 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:27:27.241-03:00  INFO 967173 --- [           main] [] com.lcs.findraco.shared.LogHygieneIT     : Started LogHygieneIT in 10.84 seconds (process running for 12.048)
2026-12-04T23:27:27.835-03:00  INFO 967173 --- [           main] [90b8fd03-99fd-48df-8dda-54780ad2812d] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 202ms userId=hygiene-player planId=-
2026-12-04T23:27:27.883-03:00  INFO 967173 --- [           main] [5c0a6c4a-5805-4a82-9c45-4b35719274d5] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T23:27:27.903-03:00  INFO 967173 --- [           main] [5c0a6c4a-5805-4a82-9c45-4b35719274d5] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 47ms userId=hygiene-player planId=-
2026-12-04T23:27:27.913-03:00  INFO 967173 --- [           main] [4c65ead3-ea5c-419d-9494-fce77c295645] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 8ms userId=hygiene-player planId=-
2026-12-04T23:27:27.964-03:00  INFO 967173 --- [           main] [65af81b4-164a-4927-ae91-3da1ca3b5ac8] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=hygiene-player outcome=ok durationMs=33
2026-12-04T23:27:27.979-03:00  INFO 967173 --- [           main] [65af81b4-164a-4927-ae91-3da1ca3b5ac8] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 64ms userId=hygiene-player planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AuthenticationIT,SessionIT,Aut` - exit 0

```
2026-12-04T23:28:09.773-03:00  WARN 967727 --- [           main] [f89e01eb-f5c3-4b84-b2a4-3ebd0dcf328a] c.l.f.shared.ratelimit.RateLimiter       : Rate limit MCP_USER exceeded; retry in 3600s
2026-12-04T23:28:09.773-03:00  INFO 967727 --- [           main] [f89e01eb-f5c3-4b84-b2a4-3ebd0dcf328a] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_plans user=1 plan=null outcome=rate-limited durationMs=1
2026-12-04T23:28:09.774-03:00  INFO 967727 --- [           main] [f89e01eb-f5c3-4b84-b2a4-3ebd0dcf328a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 3ms userId=1 planId=-
2026-12-04T23:28:09.835-03:00  INFO 967727 --- [           main] [e019a76a-6366-4c6c-9240-e40ca58819b4] c.l.f.shared.web.RequestLogFilter        : POST - 401 1ms userId=- planId=-
2026-12-04T23:28:09.837-03:00  INFO 967727 --- [           main] [cff6f161-40e1-41bd-b3bb-e5401412a496] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T23:28:09.889-03:00  INFO 967727 --- [           main] [e893054e-9422-42a1-bfb4-3028d4275eb4] c.l.f.shared.web.RequestLogFilter        : GET - 200 2ms userId=- planId=-
2026-12-04T23:28:09.890-03:00  INFO 967727 --- [           main] [88bc7a3e-5711-45b6-92fe-d761609083f1] c.l.f.shared.web.RequestLogFilter        : GET - 200 0ms userId=- planId=-
2026-12-04T23:28:09.946-03:00  INFO 967727 --- [           main] [c1f0d0d9-29ce-4337-a777-6ae3584caa03] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T23:28:09.948-03:00  INFO 967727 --- [           main] [5ac81955-5472-4cce-bb03-3a9018c1bb57] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#plannedPauseMarksNight` - exit 0

```
2026-12-04T23:28:40.047-03:00  INFO 968308 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:28:40.047-03:00  INFO 968308 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:28:40.049-03:00  INFO 968308 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:28:40.094-03:00  INFO 968308 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 10.507 seconds (process running for 11.805)
2026-12-04T23:28:40.634-03:00  INFO 968308 --- [           main] [20f92a12-9196-49db-bcaa-0eca489da689] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T23:28:40.658-03:00  INFO 968308 --- [           main] [20f92a12-9196-49db-bcaa-0eca489da689] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 186ms userId=player-pause planId=-
2026-12-04T23:28:40.673-03:00  INFO 968308 --- [           main] [12729364-972c-4c08-8c71-15d725b3ff87] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 8ms userId=player-pause planId=-
2026-12-04T23:28:40.750-03:00  INFO 968308 --- [           main] [d5d6aa53-f665-4812-98ba-612379c711e4] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=planejar_pausa player=player-pause outcome=ok durationMs=62
2026-12-04T23:28:40.768-03:00  INFO 968308 --- [           main] [d5d6aa53-f665-4812-98ba-612379c711e4] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 94ms userId=player-pause planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#pauseStartingTodayIsRe` - exit 0

```
2026-12-04T23:29:10.902-03:00  INFO 968850 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:29:10.902-03:00  INFO 968850 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:29:10.904-03:00  INFO 968850 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:29:10.946-03:00  INFO 968850 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 10.744 seconds (process running for 11.957)
2026-12-04T23:29:11.462-03:00  INFO 968850 --- [           main] [2e372536-21b9-4ab5-a211-d753c90184e7] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T23:29:11.497-03:00  INFO 968850 --- [           main] [2e372536-21b9-4ab5-a211-d753c90184e7] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 160ms userId=player-pause planId=-
2026-12-04T23:29:11.511-03:00  INFO 968850 --- [           main] [33ba333f-d52d-4e52-9ed8-77af448e27c1] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 8ms userId=player-pause planId=-
2026-12-04T23:29:11.563-03:00  INFO 968850 --- [           main] [5a9cc076-5a16-4060-99d7-b2fe60cff6cd] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=planejar_pausa player=player-pause outcome=error durationMs=35
2026-12-04T23:29:11.579-03:00  INFO 968850 --- [           main] [5a9cc076-5a16-4060-99d7-b2fe60cff6cd] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 67ms userId=player-pause planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedNightNeitherC` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#pausedWeekScalesGoa` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#cancelRemovesFutureAnd` - exit 0

```
2026-12-04T23:29:48.760-03:00  INFO 969851 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:29:48.761-03:00  INFO 969851 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:29:48.763-03:00  INFO 969851 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:29:48.765-03:00  INFO 969851 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:29:48.767-03:00  INFO 969851 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:29:48.834-03:00  INFO 969851 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:29:48.835-03:00  INFO 969851 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:29:48.837-03:00  INFO 969851 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:29:48.880-03:00  INFO 969851 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 10.6 seconds (process running for 11.881)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsF` - exit 0

```
2026-12-04T23:30:19.251-03:00  INFO 970405 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:30:19.253-03:00  INFO 970405 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:30:19.254-03:00  INFO 970405 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:30:19.256-03:00  INFO 970405 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:30:19.316-03:00  INFO 970405 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:30:19.316-03:00  INFO 970405 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:30:19.318-03:00  INFO 970405 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:30:19.359-03:00  INFO 970405 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 10.672 seconds (process running for 12.175)
2026-12-04T23:30:19.928-03:00  INFO 970405 --- [           main] [9d22c2a8-e0bb-40d4-97db-6d1e4e41ef69] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/export 200 168ms userId=player-account planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDa` - exit 0

```
2026-12-04T23:30:49.461-03:00  INFO 970942 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:30:49.464-03:00  INFO 970942 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:30:49.465-03:00  INFO 970942 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:30:49.467-03:00  INFO 970942 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:30:49.521-03:00  INFO 970942 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:30:49.522-03:00  INFO 970942 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:30:49.523-03:00  INFO 970942 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:30:49.577-03:00  INFO 970942 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 10.48 seconds (process running for 11.83)
2026-12-04T23:30:50.271-03:00  INFO 970942 --- [           main] [87432b3d-4597-4702-b4ba-33cecb84824f] c.l.f.shared.web.RequestLogFilter        : DELETE /api/daruma/data 204 132ms userId=player-account planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#semRegistroCostsNot` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#nightIsJudgedInT` - exit 0

```
2026-12-04T23:31:24.211-03:00  INFO 971691 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T23:31:24.211-03:00  INFO 971691 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:31:24.214-03:00  INFO 971691 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:31:24.215-03:00  INFO 971691 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:31:24.216-03:00  INFO 971691 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:31:24.270-03:00  INFO 971691 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:31:24.271-03:00  INFO 971691 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:31:24.272-03:00  INFO 971691 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:31:24.312-03:00  INFO 971691 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.719 seconds (process running for 12.047)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKey` - exit 0

```
2026-12-04T23:31:54.504-03:00  INFO 972211 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:31:54.505-03:00  INFO 972211 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:31:54.507-03:00  INFO 972211 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:31:54.557-03:00  INFO 972211 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:31:54.557-03:00  INFO 972211 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:31:54.559-03:00  INFO 972211 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:31:54.607-03:00  INFO 972211 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.451 seconds (process running for 11.737)
2026-12-04T23:31:55.281-03:00  INFO 972211 --- [           main] [314db6b4-ea58-4f12-909c-f537f7334759] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 172ms userId=player-record planId=-
2026-12-04T23:31:55.320-03:00  INFO 972211 --- [           main] [04c1ca9e-e0e0-4daf-bcf9-5a6777f29e09] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 12ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevel` - exit 0

```
2026-12-04T23:32:25.584-03:00  INFO 972759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:32:25.587-03:00  INFO 972759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:32:25.588-03:00  INFO 972759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:32:25.590-03:00  INFO 972759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:32:25.643-03:00  INFO 972759 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:32:25.643-03:00  INFO 972759 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:32:25.645-03:00  INFO 972759 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T23:32:25.684-03:00  INFO 972759 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 11.224 seconds (process running for 12.503)
2026-12-04T23:32:26.261-03:00  INFO 972759 --- [           main] [a8bebb16-90ec-4460-a516-b65a2d348987] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 159ms userId=player-nobody planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordOnPausedNi` - exit 0

```
2026-12-04T23:32:56.438-03:00  INFO 973270 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T23:32:56.441-03:00  INFO 973270 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T23:32:56.442-03:00  INFO 973270 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T23:32:56.443-03:00  INFO 973270 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T23:32:56.495-03:00  INFO 973270 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T23:32:56.495-03:00  INFO 973270 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T23:32:56.497-03:00  INFO 973270 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:32:56.535-03:00  INFO 973270 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.281 seconds (process running for 12.496)
2026-12-04T23:32:57.187-03:00  INFO 973270 --- [           main] [a7c98dd1-c99d-4bd5-928d-bb1d5d718854] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 422 159ms userId=player-record planId=-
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
2026-12-04T23:33:31.056-03:00  INFO 974015 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T23:33:31.124-03:00  INFO 974015 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 11.022 seconds (process running for 12.279)
2026-12-04T23:33:31.665-03:00  INFO 974015 --- [           main] [81d07655-ad15-42ec-b530-25e0909ad21b] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T23:33:31.688-03:00  INFO 974015 --- [           main] [81d07655-ad15-42ec-b530-25e0909ad21b] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 173ms userId=player-tools planId=-
2026-12-04T23:33:31.702-03:00  INFO 974015 --- [           main] [be9e685f-3208-4451-8fd2-f5ef36065899] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 9ms userId=player-tools planId=-
2026-12-04T23:33:31.769-03:00  INFO 974015 --- [           main] [60e90869-0a39-49ba-8f51-924f09446ec9] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=ver_personagem player=player-tools outcome=ok durationMs=51
2026-12-04T23:33:31.785-03:00  INFO 974015 --- [           main] [60e90869-0a39-49ba-8f51-924f09446ec9] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 82ms userId=player-tools planId=-
2026-12-04T23:33:31.817-03:00  INFO 974015 --- [           main] [b8a7a666-d5d0-46b7-9c83-5f71ab5d1fc0] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=25
2026-12-04T23:33:31.818-03:00  INFO 974015 --- [           main] [b8a7a666-d5d0-46b7-9c83-5f71ab5d1fc0] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 30ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaConsentPostIT' -Dsurefir` - exit 0

```
2026-12-04T23:34:02.247-03:00  INFO 974531 --- [           main] [c3f54456-9bf7-4a97-bd85-79a391bab8ec] c.l.f.shared.web.RequestLogFilter        : GET - 302 59ms userId=- planId=-
2026-12-04T23:34:02.580-03:00  INFO 974531 --- [           main] [e900d7cc-bc96-4edd-bd4e-ffe73266eefc] c.l.f.shared.web.RequestLogFilter        : POST - 302 327ms userId=- planId=-
2026-12-04T23:34:02.614-03:00  INFO 974531 --- [           main] [2c871297-c10b-4010-8df7-8dc0e37388d1] c.l.f.shared.web.RequestLogFilter        : GET - 302 32ms userId=- planId=-
2026-12-04T23:34:02.677-03:00  INFO 974531 --- [           main] [c016a951-1054-40e5-ac63-da714bb7dff8] c.l.f.shared.web.RequestLogFilter        : POST - 302 61ms userId=- planId=-
2026-12-04T23:34:02.789-03:00  INFO 974531 --- [           main] [19ee423c-5e82-4055-acfd-1b6fe242da17] c.l.f.shared.web.RequestLogFilter        : POST - 200 55ms userId=- planId=-
2026-12-04T23:34:02.855-03:00  INFO 974531 --- [           main] [dfbee9f7-3e51-4962-9a3d-4ee6c212aacc] c.l.f.shared.web.RequestLogFilter        : GET - 302 1ms userId=- planId=-
2026-12-04T23:34:02.889-03:00  INFO 974531 --- [           main] [0c25da2e-9ab3-4b58-8134-90547a04cc31] c.l.f.shared.web.RequestLogFilter        : POST - 302 32ms userId=- planId=-
2026-12-04T23:34:02.896-03:00  INFO 974531 --- [           main] [b750ef85-3658-44e1-8d93-d23bff15272d] c.l.f.shared.web.RequestLogFilter        : GET - 302 5ms userId=- planId=-
2026-12-04T23:34:02.904-03:00  INFO 974531 --- [           main] [5ace1f65-673d-44c8-94bf-44e2cb3d9097] c.l.f.shared.web.RequestLogFilter        : POST - 302 6ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
