# daruma-v0 proofs

**HEAD**: d49c34a8
**Tree**: clean
**Shell**: /bin/sh
**Result**: 62 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnIm` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='NightClockTest#nightWithoutDateIsTh` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#notStartedNightI` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupers` | pass |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadli` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIs` | pass |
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
| C54 | `run unit / ✓ OAuthConsentPage > lists what a Daruma grant allows` | pass |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ScoreEngineTest#openWeekListsUnreco` | pass |
| C56 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#replyListsOpe` | pass |
| C57 | `run daruma / ✓ CharacterPage > shows the nights without a record and the deadline` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |
| Build | `pnpm --filter daruma-web run lint` | pass |
| Build | `pnpm --filter daruma-web run build` | pass |

## Output

`Run daruma` - exit 0

```
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > shows week progress over 5 19ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > shows Finanças as em breve without a score 17ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > records the default night and confirms it 46ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > offers to change a night already registered 32ms
 ✓ |unit| src/api/services/useCharacterService.test.ts > useCharacterService > reuses the idempotency key while the same record has not succeeded, then issues a new one (DARUMA edge: idempotency) 213ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > keeps the buttons enabled when the API is unreachable 40ms
 ✓ |unit| src/features/character/CharacterPage.test.tsx > CharacterPage > shows the nights without a record and the deadline 13ms
 ✓ |unit| src/api/services/useCharacterService.test.ts > useCharacterService > issues another key for another result on the same night 107ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > signs in through the Daruma session and opens the character 267ms
 ✓ |unit| src/features/auth/LoginPage.test.tsx > LoginPage > shows the wrong-password copy and stays on the sign-in 105ms

 Test Files  14 passed (14)
      Tests  76 passed (76)
   Start at  22:36:33
   Duration  6.49s (transform 8.79s, setup 31.55s, collect 16.95s, tests 3.57s, environment 19.68s, prepare 2.58s)
```

`Run unit` - exit 0

```
 ✓ |unit| src/features/oauth/utils/consentGrant.test.ts > consentGrant > keeps findraco's bullets when the request names no known scope (DARUMA-04 AC 9) 0ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > posts the decision to the authorization server 168ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > lists what a Daruma grant allows 18ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > asks which host the pending request redirects to 15ms
 ✓ |unit| src/features/oauth/OAuthConsentPage.test.tsx > OAuthConsentPage > offers no decision when the app is unknown 15ms
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > submits the form to the authorization server 199ms
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the wrong-credentials message for a bare ?error 9ms
 ✓ |unit| src/features/oauth/OAuthLoginPage.test.tsx > OAuthLoginPage > shows the rate-limit message for ?error=rate-limited 6ms

 Test Files  4 passed (4)
      Tests  13 passed (13)
   Start at  22:36:42
   Duration  1.46s (transform 293ms, setup 658ms, collect 721ms, tests 448ms, environment 2.14s, prepare 208ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordStoresAnIm` - exit 0

```
2026-12-04T22:37:22.768-03:00  INFO 908706 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:37:22.771-03:00  INFO 908706 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:37:22.772-03:00  INFO 908706 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:37:22.773-03:00  INFO 908706 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:37:22.843-03:00  INFO 908706 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:37:22.844-03:00  INFO 908706 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:37:22.846-03:00  INFO 908706 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T22:37:22.885-03:00  INFO 908706 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 15.155 seconds (process running for 16.43)
2026-12-04T22:37:23.522-03:00  INFO 908706 --- [           main] [53c00d5c-c2f4-41b5-8e37-e036d85d4a6b] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 182ms userId=player-record planId=-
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
2026-12-04T22:37:56.874-03:00  INFO 909484 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:37:56.876-03:00  INFO 909484 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:37:56.877-03:00  INFO 909484 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:37:56.878-03:00  INFO 909484 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:37:56.923-03:00  INFO 909484 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:37:56.923-03:00  INFO 909484 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:37:56.924-03:00  INFO 909484 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:37:56.958-03:00  INFO 909484 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.437 seconds (process running for 11.583)
2026-12-04T22:37:57.529-03:00  INFO 909484 --- [           main] [c4738b9e-888f-4b8f-892a-01383a17b68e] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 422 180ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#correctionSupers` - exit 0

```
2026-12-04T22:38:27.841-03:00  INFO 910008 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:38:27.842-03:00  INFO 910008 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:38:27.844-03:00  INFO 910008 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:38:27.845-03:00  INFO 910008 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:38:27.847-03:00  INFO 910008 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:38:27.898-03:00  INFO 910008 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:38:27.898-03:00  INFO 910008 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:38:27.900-03:00  INFO 910008 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:38:27.935-03:00  INFO 910008 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.404 seconds (process running for 13.042)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#folgaAfterDeadli` - exit 0

```
2026-12-04T22:38:58.049-03:00  INFO 910524 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:38:58.049-03:00  INFO 910524 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:38:58.051-03:00  INFO 910524 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:38:58.052-03:00  INFO 910524 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:38:58.053-03:00  INFO 910524 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:38:58.098-03:00  INFO 910524 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:38:58.099-03:00  INFO 910524 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:38:58.100-03:00  INFO 910524 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:38:58.134-03:00  INFO 910524 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.021 seconds (process running for 11.074)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#futureFolgaIs` - exit 0

```
2026-12-04T22:39:26.269-03:00  INFO 910982 --- [           main] [b31d7351-0e42-426b-8a1d-bf1b4175e2ab] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 93ms userId=player-tools planId=-
2026-12-04T22:39:26.333-03:00  INFO 910982 --- [           main] [c93bd195-6b6d-4f46-981d-3da54a6bbdfd] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=ok durationMs=12
2026-12-04T22:39:26.334-03:00  INFO 910982 --- [           main] [c93bd195-6b6d-4f46-981d-3da54a6bbdfd] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 16ms userId=player-tools planId=-
2026-12-04T22:39:26.358-03:00  INFO 910982 --- [           main] [5aa06da7-2b2d-43eb-aed4-0d95c621db4f] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=5
2026-12-04T22:39:26.359-03:00  INFO 910982 --- [           main] [5aa06da7-2b2d-43eb-aed4-0d95c621db4f] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 10ms userId=player-tools planId=-
2026-12-04T22:39:26.373-03:00  INFO 910982 --- [           main] [c060d3ef-3d44-4901-b0f5-11764a37faa0] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=9
2026-12-04T22:39:26.374-03:00  INFO 910982 --- [           main] [c060d3ef-3d44-4901-b0f5-11764a37faa0] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 13ms userId=player-tools planId=-
2026-12-04T22:39:26.384-03:00  INFO 910982 --- [           main] [617ee20e-9154-4893-acfe-82634f8580a3] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=remover_folga player=player-tools outcome=error durationMs=2
2026-12-04T22:39:26.385-03:00  INFO 910982 --- [           main] [617ee20e-9154-4893-acfe-82634f8580a3] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 6ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#secondFolgaInAWe` - exit 0

```
2026-12-04T22:39:52.778-03:00  INFO 911467 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:39:52.778-03:00  INFO 911467 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:39:52.781-03:00  INFO 911467 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:39:52.782-03:00  INFO 911467 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:39:52.783-03:00  INFO 911467 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:39:52.828-03:00  INFO 911467 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:39:52.828-03:00  INFO 911467 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:39:52.829-03:00  INFO 911467 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:39:52.862-03:00  INFO 911467 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.591 seconds (process running for 10.708)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#nightWithoutFactIs` - exit 0

```
2026-12-04T22:40:20.856-03:00  INFO 911925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:40:20.857-03:00  INFO 911925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:40:20.858-03:00  INFO 911925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:40:20.903-03:00  INFO 911925 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:40:20.904-03:00  INFO 911925 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:40:20.905-03:00  INFO 911925 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:40:20.937-03:00  INFO 911925 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.929 seconds (process running for 11.038)
2026-12-04T22:40:21.458-03:00  INFO 911925 --- [           main] [79a9c8ca-7257-4d66-a546-116b24822106] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 140ms userId=player-character planId=-
2026-12-04T22:40:21.538-03:00  INFO 911925 --- [           main] [d6c14286-d185-4e7b-9ffe-8d7447717177] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 7ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#lateRecordScores` - exit 0

```
2026-12-04T22:40:50.051-03:00  INFO 912379 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:40:50.052-03:00  INFO 912379 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:40:50.054-03:00  INFO 912379 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:40:50.055-03:00  INFO 912379 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:40:50.056-03:00  INFO 912379 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:40:50.101-03:00  INFO 912379 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:40:50.101-03:00  INFO 912379 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:40:50.102-03:00  INFO 912379 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:40:50.135-03:00  INFO 912379 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 11.304 seconds (process running for 12.426)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordAfterWindo` - exit 0

```
2026-12-04T22:41:17.083-03:00  INFO 912870 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:41:17.083-03:00  INFO 912870 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:41:17.085-03:00  INFO 912870 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:41:17.086-03:00  INFO 912870 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:41:17.088-03:00  INFO 912870 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:41:17.142-03:00  INFO 912870 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:41:17.142-03:00  INFO 912870 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:41:17.143-03:00  INFO 912870 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:41:17.179-03:00  INFO 912870 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.9 seconds (process running for 10.992)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaMcpToolsIT#registrarNoit` - exit 0

```
2026-12-04T22:41:44.936-03:00  INFO 913320 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:41:44.936-03:00  INFO 913320 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:41:44.937-03:00  INFO 913320 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:41:44.970-03:00  INFO 913320 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 10.325 seconds (process running for 11.454)
2026-12-04T22:41:45.483-03:00  INFO 913320 --- [           main] [d43dd2c0-dc9a-4263-aa36-7e626fb10404] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T22:41:45.503-03:00  INFO 913320 --- [           main] [d43dd2c0-dc9a-4263-aa36-7e626fb10404] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 147ms userId=player-tools planId=-
2026-12-04T22:41:45.515-03:00  INFO 913320 --- [           main] [70235caf-1370-4e90-8146-db9fe38d500d] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=player-tools planId=-
2026-12-04T22:41:45.595-03:00  INFO 913320 --- [           main] [c7be3550-a299-4c37-9303-9a46f2549f04] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=66
2026-12-04T22:41:45.612-03:00  INFO 913320 --- [           main] [c7be3550-a299-4c37-9303-9a46f2549f04] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 96ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaToolScopeIT#writeToolWit` - exit 0

```
2026-12-04T22:42:12.539-03:00  INFO 913819 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:42:12.540-03:00  INFO 913819 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:42:12.542-03:00  INFO 913819 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:42:12.587-03:00  INFO 913819 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:42:12.587-03:00  INFO 913819 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:42:12.589-03:00  INFO 913819 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:42:12.622-03:00  INFO 913819 --- [           main] [] com.lcs.daruma.mcp.DarumaToolScopeIT     : Started DarumaToolScopeIT in 9.704 seconds (process running for 10.819)
2026-12-04T22:42:13.019-03:00  INFO 913819 --- [           main] [54fec5ed-54e6-4129-8714-c8d75eab195c] c.l.f.shared.web.RequestLogFilter        : POST - 403 25ms userId=player-scope planId=-
2026-12-04T22:42:13.025-03:00  INFO 913819 --- [           main] [ded7b768-005f-4d7f-9050-ce89a63a0fd3] c.l.f.shared.web.RequestLogFilter        : POST - 403 1ms userId=player-scope planId=-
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
2026-12-04T22:42:46.226-03:00  INFO 914722 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:42:46.227-03:00  INFO 914722 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:42:46.229-03:00  INFO 914722 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:42:46.230-03:00  INFO 914722 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:42:46.231-03:00  INFO 914722 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:42:46.277-03:00  INFO 914722 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:42:46.277-03:00  INFO 914722 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:42:46.278-03:00  INFO 914722 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:42:46.311-03:00  INFO 914722 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.046 seconds (process running for 11.166)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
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
2026-12-04T22:43:26.214-03:00  INFO 916114 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:43:26.215-03:00  INFO 916114 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:43:26.216-03:00  INFO 916114 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:43:26.263-03:00  INFO 916114 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:43:26.263-03:00  INFO 916114 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:43:26.264-03:00  INFO 916114 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:43:26.298-03:00  INFO 916114 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.701 seconds (process running for 10.785)
2026-12-04T22:43:26.813-03:00  INFO 916114 --- [           main] [f6d718e1-ebde-442e-8644-5a0cadd69fd1] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 162ms userId=player-character planId=-
2026-12-04T22:43:26.890-03:00  INFO 916114 --- [           main] [101f8088-b766-403d-bc57-0dde3ee52c7f] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 36ms userId=player-character planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ScorePerformanceIT#tenYearsOfF` - exit 0

```
2026-12-04T22:43:55.499-03:00  INFO 916565 --- [           main] [4f6da120-098a-4053-b05c-cc1f94965448] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-04T22:43:55.515-03:00  INFO 916565 --- [           main] [8cb9c3f4-0bf5-4c19-8a9c-3cc6d0d2c640] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 14ms userId=player-ten-years planId=-
2026-12-04T22:43:55.532-03:00  INFO 916565 --- [           main] [b3f60526-ede7-40ae-b084-6c751a8a5c21] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 14ms userId=player-ten-years planId=-
2026-12-04T22:43:55.548-03:00  INFO 916565 --- [           main] [3f596b9d-8a2b-4096-a1b4-9ddb8e95edeb] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 13ms userId=player-ten-years planId=-
2026-12-04T22:43:55.562-03:00  INFO 916565 --- [           main] [61fdc825-007f-4800-8488-9c53d2b726bd] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-04T22:43:55.586-03:00  INFO 916565 --- [           main] [71a17731-26ec-48bb-959e-9ad6610b66f7] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 22ms userId=player-ten-years planId=-
2026-12-04T22:43:55.601-03:00  INFO 916565 --- [           main] [bead6ab8-f08d-4d9b-9adc-67824d447e11] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 12ms userId=player-ten-years planId=-
2026-12-04T22:43:55.614-03:00  INFO 916565 --- [           main] [e867f90b-80ca-44b4-b626-f773fdf44f4e] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 10ms userId=player-ten-years planId=-
2026-12-04T22:43:55.627-03:00  INFO 916565 --- [           main] [34938bd8-a204-45c6-b9f3-5d3518a02fd8] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 10ms userId=player-ten-years planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#tokenAudien` - exit 0

```
2026-12-04T22:44:23.366-03:00  INFO 917056 --- [           main] [2e703b49-dfe7-44dc-913c-96c9309f2fad] c.l.f.shared.web.RequestLogFilter        : POST - 200 50ms userId=- planId=-
2026-12-04T22:44:23.368-03:00  INFO 917056 --- [           main] [f11d48bf-efa9-48a2-a723-a8a2aaf9e562] c.l.f.shared.web.RequestLogFilter        : GET - 302 0ms userId=- planId=-
2026-12-04T22:44:23.432-03:00  INFO 917056 --- [           main] [d16a7241-e1fd-4a66-89b7-59f4dd2849bc] c.l.f.shared.web.RequestLogFilter        : POST - 302 63ms userId=- planId=-
2026-12-04T22:44:23.439-03:00  INFO 917056 --- [           main] [2ce6d901-74ff-4321-84ae-f3d1918a8093] c.l.f.shared.web.RequestLogFilter        : GET - 302 6ms userId=- planId=-
2026-12-04T22:44:23.455-03:00  INFO 917056 --- [           main] [426b5213-9191-4ccc-a3e7-ca80ad0977ac] c.l.f.shared.web.RequestLogFilter        : POST - 302 14ms userId=- planId=-
2026-12-04T22:44:23.479-03:00  INFO 917056 --- [           main] [f45604fd-49b9-4c02-b1a8-983e12f37393] c.l.f.shared.web.RequestLogFilter        : POST - 200 22ms userId=- planId=-
2026-12-04T22:44:23.560-03:00  INFO 917056 --- [           main] [37ae3878-cd40-42b2-8c49-01e76a2f7e02] c.l.f.shared.web.RequestLogFilter        : POST - 200 30ms userId=- planId=-
2026-12-04T22:44:23.583-03:00  INFO 917056 --- [           main] [66a0a799-6195-48ca-a18b-c1c48ac0ae19] c.l.f.shared.web.RequestLogFilter        : POST - 200 22ms userId=- planId=-
2026-12-04T22:44:23.605-03:00  INFO 917056 --- [           main] [9c14f122-4c40-440b-86dd-1043fa3c43ed] c.l.f.shared.web.RequestLogFilter        : POST - 200 20ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#darumaToken` - exit 0

```
2026-12-04T22:44:50.139-03:00  INFO 917518 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 9.873 seconds (process running for 10.918)
2026-12-04T22:44:50.607-03:00  WARN 917518 --- [           main] [b72a5270-5a7e-4d33-8953-a684631d93bd] c.l.f.a.s.CimdRegisteredClientRepository : Client metadata document http://127.0.0.1:1/oauth/test-client could not be fetched: ResourceAccessException
2026-12-04T22:44:50.616-03:00  INFO 917518 --- [           main] [b72a5270-5a7e-4d33-8953-a684631d93bd] c.l.f.shared.web.RequestLogFilter        : GET - 302 48ms userId=- planId=-
2026-12-04T22:44:50.978-03:00  INFO 917518 --- [           main] [475f0563-fa1f-4f9f-a6d9-dc91c6e2fe29] c.l.f.shared.web.RequestLogFilter        : POST - 302 358ms userId=- planId=-
2026-12-04T22:44:51.011-03:00  INFO 917518 --- [           main] [17765c77-ab5a-45ca-b60f-99579e1f1b16] c.l.f.shared.web.RequestLogFilter        : GET - 302 30ms userId=- planId=-
2026-12-04T22:44:51.060-03:00  INFO 917518 --- [           main] [ba06be22-6dfb-48ee-b6b2-41c13bc9406e] c.l.f.shared.web.RequestLogFilter        : POST - 302 48ms userId=- planId=-
2026-12-04T22:44:51.111-03:00  INFO 917518 --- [           main] [c1aeb4cf-c186-43f2-b83f-9a472d6680de] c.l.f.shared.web.RequestLogFilter        : POST - 200 49ms userId=- planId=-
2026-12-04T22:44:51.120-03:00  INFO 917518 --- [           main] [63863dc9-e09b-4354-aad8-7f156fd3088a] c.l.f.shared.web.RequestLogFilter        : POST - 401 8ms userId=- planId=-
2026-12-04T22:44:51.205-03:00  INFO 917518 --- [           main] [705751d3-1b3c-44a1-bd1a-5e3f5cea5dd0] c.l.f.shared.web.RequestLogFilter        : GET - 401 81ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ResourceAudienceIT#findracoTok` - exit 0

```
2026-12-04T22:45:18.082-03:00  INFO 917982 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:45:18.125-03:00  INFO 917982 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:45:18.126-03:00  INFO 917982 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:45:18.127-03:00  INFO 917982 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:45:18.159-03:00  INFO 917982 --- [           main] [] c.lcs.findraco.auth.ResourceAudienceIT   : Started ResourceAudienceIT in 9.776 seconds (process running for 10.842)
2026-12-04T22:45:18.688-03:00  INFO 917982 --- [           main] [2c9ec611-5db8-476d-afe4-ace73a349e66] c.l.f.shared.web.RequestLogFilter        : GET - 401 18ms userId=- planId=-
2026-12-04T22:45:18.695-03:00  INFO 917982 --- [           main] [223d400e-b13e-4237-aecf-82b470e7da16] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T22:45:18.700-03:00  INFO 917982 --- [           main] [f212ed4c-9ea8-4081-93a1-ea3adfdec466] c.l.f.shared.web.RequestLogFilter        : GET - 401 3ms userId=- planId=-
2026-12-04T22:45:18.702-03:00  INFO 917982 --- [           main] [2f35ab71-90f6-455f-a3e5-c0e7f7c4bb60] c.l.f.shared.web.RequestLogFilter        : POST - 401 1ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaProtectedResourceMetadat` - exit 0

```
2026-12-04T22:45:45.083-03:00  INFO 918465 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:45:45.086-03:00  INFO 918465 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:45:45.086-03:00  INFO 918465 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:45:45.088-03:00  INFO 918465 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:45:45.135-03:00  INFO 918465 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:45:45.135-03:00  INFO 918465 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:45:45.137-03:00  INFO 918465 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T22:45:45.171-03:00  INFO 918465 --- [           main] [] .l.d.m.DarumaProtectedResourceMetadataIT : Started DarumaProtectedResourceMetadataIT in 10.07 seconds (process running for 11.157)
2026-12-04T22:45:45.564-03:00  INFO 918465 --- [           main] [f22de38b-95e7-4aad-9564-303b1b57e5b6] c.l.f.shared.web.RequestLogFilter        : GET /daruma/.well-known/oauth-protected-resource 200 34ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaSessionIT#sessionsDoNotC` - exit 0

```
2026-12-04T22:46:14.030-03:00  INFO 918941 --- [           main] [54348743-2108-4a03-84c8-fd2012f2aca5] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/login 200 70ms userId=- planId=-
2026-12-04T22:46:14.059-03:00  INFO 918941 --- [           main] [f5a0ab92-cc2b-4414-a472-50d78b1b111d] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 401 27ms userId=- planId=-
2026-12-04T22:46:14.092-03:00  INFO 918941 --- [           main] [8d32b9a8-7b6c-4ae5-8417-173b3d0beee7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 401 5ms userId=- planId=-
2026-12-04T22:46:14.102-03:00  INFO 918941 --- [           main] [830d2017-e15f-4c05-b5a2-504527461992] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 8ms userId=- planId=-
2026-12-04T22:46:14.119-03:00  INFO 918941 --- [           main] [a1f5d5bf-e6da-45a3-b2e8-472319ad44b4] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 16ms userId=- planId=-
2026-12-04T22:46:14.125-03:00  INFO 918941 --- [           main] [d66ca899-6b9b-4766-9036-e81b59c1bda6] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/logout 204 4ms userId=- planId=-
2026-12-04T22:46:14.129-03:00  INFO 918941 --- [           main] [24af1291-4fd4-4064-b621-4dd7cd452222] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/logout 204 3ms userId=- planId=-
2026-12-04T22:46:14.137-03:00  INFO 918941 --- [           main] [247042a9-c65a-4e8c-ab85-c9ce4b1c59c4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/auth/refresh 200 7ms userId=- planId=-
2026-12-04T22:46:14.152-03:00  INFO 918941 --- [           main] [412063c2-a7a6-4865-b0cb-2c8b65b21421] c.l.f.shared.web.RequestLogFilter        : POST /api/account/session/daruma/refresh 200 13ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#playerIsIssu` - exit 0

```
2026-12-04T22:46:41.232-03:00  INFO 919409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:46:41.233-03:00  INFO 919409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:46:41.235-03:00  INFO 919409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:46:41.236-03:00  INFO 919409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:46:41.237-03:00  INFO 919409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:46:41.290-03:00  INFO 919409 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:46:41.290-03:00  INFO 919409 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:46:41.292-03:00  INFO 919409 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:46:41.325-03:00  INFO 919409 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 9.922 seconds (process running for 10.995)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaIsolationIT#darumaRoleCa` - exit 0

```
2026-12-04T22:47:08.687-03:00  INFO 919865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:47:08.688-03:00  INFO 919865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:47:08.690-03:00  INFO 919865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:47:08.691-03:00  INFO 919865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:47:08.693-03:00  INFO 919865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:47:08.738-03:00  INFO 919865 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:47:08.739-03:00  INFO 919865 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:47:08.740-03:00  INFO 919865 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:47:08.774-03:00  INFO 919865 --- [           main] [] c.l.d.shared.config.DarumaIsolationIT    : Started DarumaIsolationIT in 9.865 seconds (process running for 10.935)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ArchitectureTest#productsDoNotDepen` - exit 0

```
22:47:21.327 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
22:47:23.281 [main] INFO com.tngtech.archunit.core.PluginLoader -- Detected Java version 25.0.5
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='LogHygieneIT#darumaRecordLogsN` - exit 0

```
2026-12-04T22:47:43.795-03:00  INFO 920592 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:47:43.796-03:00  INFO 920592 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:47:43.832-03:00  INFO 920592 --- [           main] [] com.lcs.findraco.shared.LogHygieneIT     : Started LogHygieneIT in 10.78 seconds (process running for 11.929)
2026-12-04T22:47:44.403-03:00  INFO 920592 --- [           main] [3e4947aa-319e-4cdc-84fe-a468f6c5c614] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 185ms userId=hygiene-player planId=-
2026-12-04T22:47:44.447-03:00  INFO 920592 --- [           main] [4177cb75-e10d-4494-aa2b-8c4fe034c20e] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T22:47:44.464-03:00  INFO 920592 --- [           main] [4177cb75-e10d-4494-aa2b-8c4fe034c20e] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 43ms userId=hygiene-player planId=-
2026-12-04T22:47:44.473-03:00  INFO 920592 --- [           main] [902fa34e-9fe2-45b2-a8b0-10c78ae52f61] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=hygiene-player planId=-
2026-12-04T22:47:44.524-03:00  INFO 920592 --- [           main] [c8238b32-8ea1-421a-a923-cea2fcc431af] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=hygiene-player outcome=ok durationMs=35
2026-12-04T22:47:44.538-03:00  INFO 920592 --- [           main] [c8238b32-8ea1-421a-a923-cea2fcc431af] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 63ms userId=hygiene-player planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='AuthenticationIT,SessionIT,Aut` - exit 0

```
2026-12-04T22:48:22.806-03:00  WARN 921040 --- [           main] [37d3febb-4599-4b59-8713-199c4a5ab329] c.l.f.shared.ratelimit.RateLimiter       : Rate limit MCP_USER exceeded; retry in 3600s
2026-12-04T22:48:22.806-03:00  INFO 921040 --- [           main] [37d3febb-4599-4b59-8713-199c4a5ab329] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_plans user=1 plan=null outcome=rate-limited durationMs=0
2026-12-04T22:48:22.807-03:00  INFO 921040 --- [           main] [37d3febb-4599-4b59-8713-199c4a5ab329] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 2ms userId=1 planId=-
2026-12-04T22:48:22.863-03:00  INFO 921040 --- [           main] [ed22c97b-7746-4701-81ea-48efc25d5b1c] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T22:48:22.864-03:00  INFO 921040 --- [           main] [e79440e2-606e-4e82-b73d-4a8756cab415] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T22:48:22.915-03:00  INFO 921040 --- [           main] [4c96e7fa-70f1-467b-89ff-13f736c7da1b] c.l.f.shared.web.RequestLogFilter        : GET - 200 2ms userId=- planId=-
2026-12-04T22:48:22.916-03:00  INFO 921040 --- [           main] [6e0938ff-67db-4413-93d6-0bcf025fdde9] c.l.f.shared.web.RequestLogFilter        : GET - 200 0ms userId=- planId=-
2026-12-04T22:48:22.966-03:00  INFO 921040 --- [           main] [5cc78c1e-c92d-4ec3-a225-c2fb7ece9baf] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
2026-12-04T22:48:22.968-03:00  INFO 921040 --- [           main] [8776adac-b143-4113-b9ae-e143cf4ad0fe] c.l.f.shared.web.RequestLogFilter        : POST - 401 0ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#plannedPauseMarksNight` - exit 0

```
2026-12-04T22:48:49.561-03:00  INFO 921545 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:48:49.561-03:00  INFO 921545 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:48:49.563-03:00  INFO 921545 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:48:49.597-03:00  INFO 921545 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 9.722 seconds (process running for 10.842)
2026-12-04T22:48:50.090-03:00  INFO 921545 --- [           main] [f06de0e9-2af6-493e-b0a1-1b4281ad6842] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T22:48:50.110-03:00  INFO 921545 --- [           main] [f06de0e9-2af6-493e-b0a1-1b4281ad6842] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 156ms userId=player-pause planId=-
2026-12-04T22:48:50.121-03:00  INFO 921545 --- [           main] [a7073a3b-d55f-4483-ba32-ad0b627b3d24] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=player-pause planId=-
2026-12-04T22:48:50.171-03:00  INFO 921545 --- [           main] [5dcdd89b-cd3f-4195-8849-17ce76b7f436] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=planejar_pausa player=player-pause outcome=ok durationMs=36
2026-12-04T22:48:50.185-03:00  INFO 921545 --- [           main] [5dcdd89b-cd3f-4195-8849-17ce76b7f436] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 62ms userId=player-pause planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='PauseIT#pauseStartingTodayIsRe` - exit 0

```
2026-12-04T22:49:17.246-03:00  INFO 922042 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:49:17.246-03:00  INFO 922042 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:49:17.247-03:00  INFO 922042 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:49:17.281-03:00  INFO 922042 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 9.976 seconds (process running for 11.078)
2026-12-04T22:49:17.784-03:00  INFO 922042 --- [           main] [e4ca0b96-2a2c-4097-8435-819a9717c63d] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T22:49:17.805-03:00  INFO 922042 --- [           main] [e4ca0b96-2a2c-4097-8435-819a9717c63d] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 161ms userId=player-pause planId=-
2026-12-04T22:49:17.817-03:00  INFO 922042 --- [           main] [d968e388-2a90-4fc9-882c-94dfc2f8c61e] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 8ms userId=player-pause planId=-
2026-12-04T22:49:17.868-03:00  INFO 922042 --- [           main] [b7ce0dfd-5d3a-46b0-8fae-e405de50ac61] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=planejar_pausa player=player-pause outcome=error durationMs=34
2026-12-04T22:49:17.884-03:00  INFO 922042 --- [           main] [b7ce0dfd-5d3a-46b0-8fae-e405de50ac61] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 65ms userId=player-pause planId=-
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
2026-12-04T22:49:52.137-03:00  INFO 923329 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:49:52.137-03:00  INFO 923329 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:49:52.139-03:00  INFO 923329 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:49:52.140-03:00  INFO 923329 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:49:52.142-03:00  INFO 923329 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:49:52.187-03:00  INFO 923329 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:49:52.188-03:00  INFO 923329 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:49:52.189-03:00  INFO 923329 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:49:52.223-03:00  INFO 923329 --- [           main] [] com.lcs.daruma.pause.PauseIT             : Started PauseIT in 9.766 seconds (process running for 10.869)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#exportReturnsF` - exit 0

```
2026-12-04T22:50:19.116-03:00  INFO 923865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:50:19.118-03:00  INFO 923865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:50:19.119-03:00  INFO 923865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:50:19.120-03:00  INFO 923865 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:50:19.166-03:00  INFO 923865 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:50:19.166-03:00  INFO 923865 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:50:19.167-03:00  INFO 923865 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:50:19.201-03:00  INFO 923865 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 9.816 seconds (process running for 10.888)
2026-12-04T22:50:19.716-03:00  INFO 923865 --- [           main] [0319a61a-c4da-421c-800c-62e07394a556] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/export 200 137ms userId=player-account planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='DarumaAccountIT#deleteErasesDa` - exit 0

```
2026-12-04T22:50:46.606-03:00  INFO 924309 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:50:46.608-03:00  INFO 924309 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:50:46.609-03:00  INFO 924309 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:50:46.610-03:00  INFO 924309 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:50:46.655-03:00  INFO 924309 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:50:46.655-03:00  INFO 924309 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:50:46.656-03:00  INFO 924309 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:50:46.691-03:00  INFO 924309 --- [           main] [] com.lcs.daruma.account.DarumaAccountIT   : Started DarumaAccountIT in 9.864 seconds (process running for 11.028)
2026-12-04T22:50:47.326-03:00  INFO 924309 --- [           main] [60212817-3e71-4143-bc9c-6d67a169462e] c.l.f.shared.web.RequestLogFilter        : DELETE /api/daruma/data 204 151ms userId=player-account planId=-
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
2026-12-04T22:51:17.749-03:00  INFO 924990 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Registered tools: 12
2026-12-04T22:51:17.749-03:00  INFO 924990 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:51:17.751-03:00  INFO 924990 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:51:17.752-03:00  INFO 924990 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:51:17.754-03:00  INFO 924990 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:51:17.798-03:00  INFO 924990 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:51:17.799-03:00  INFO 924990 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:51:17.800-03:00  INFO 924990 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:51:17.834-03:00  INFO 924990 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.82 seconds (process running for 10.933)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#retryWithSameKey` - exit 0

```
2026-12-04T22:51:45.764-03:00  INFO 925446 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:51:45.765-03:00  INFO 925446 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:51:45.767-03:00  INFO 925446 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:51:45.811-03:00  INFO 925446 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:51:45.811-03:00  INFO 925446 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:51:45.812-03:00  INFO 925446 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:51:45.847-03:00  INFO 925446 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 10.245 seconds (process running for 11.467)
2026-12-04T22:51:46.484-03:00  INFO 925446 --- [           main] [2d537d53-c08b-4c53-9af0-03ebee26375d] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 176ms userId=player-record planId=-
2026-12-04T22:51:46.510-03:00  INFO 925446 --- [           main] [ddd87f0a-822f-4aca-b6eb-cc136a5826de] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 200 10ms userId=player-record planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='CharacterIT#emptyPlayerIsLevel` - exit 0

```
2026-12-04T22:52:13.106-03:00  INFO 925991 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:52:13.108-03:00  INFO 925991 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:52:13.109-03:00  INFO 925991 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:52:13.111-03:00  INFO 925991 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:52:13.155-03:00  INFO 925991 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:52:13.155-03:00  INFO 925991 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:52:13.156-03:00  INFO 925991 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:52:13.191-03:00  INFO 925991 --- [           main] [] com.lcs.daruma.score.CharacterIT         : Started CharacterIT in 9.782 seconds (process running for 10.916)
2026-12-04T22:52:13.705-03:00  INFO 925991 --- [           main] [c033981b-1d62-488a-b48c-1083183eb46c] c.l.f.shared.web.RequestLogFilter        : GET /api/daruma/character 200 140ms userId=player-nobody planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='NightRecordIT#recordOnPausedNi` - exit 0

```
2026-12-04T22:52:40.549-03:00  INFO 926495 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-04T22:52:40.551-03:00  INFO 926495 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-04T22:52:40.552-03:00  INFO 926495 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-04T22:52:40.553-03:00  INFO 926495 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-04T22:52:40.611-03:00  INFO 926495 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-04T22:52:40.611-03:00  INFO 926495 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-04T22:52:40.613-03:00  INFO 926495 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-04T22:52:40.648-03:00  INFO 926495 --- [           main] [] com.lcs.daruma.night.NightRecordIT       : Started NightRecordIT in 9.907 seconds (process running for 11.058)
2026-12-04T22:52:41.247-03:00  INFO 926495 --- [           main] [72a3c7aa-2677-4124-9449-b063c8f17a55] c.l.f.shared.web.RequestLogFilter        : POST /api/daruma/nights 422 159ms userId=player-record planId=-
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
2026-12-04T22:53:11.700-03:00  INFO 927183 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-04T22:53:11.741-03:00  INFO 927183 --- [           main] [] com.lcs.daruma.mcp.DarumaMcpToolsIT      : Started DarumaMcpToolsIT in 9.932 seconds (process running for 11.043)
2026-12-04T22:53:12.232-03:00  INFO 927183 --- [           main] [f7662191-a5f5-47cc-acf4-f905b6f66bb0] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-04T22:53:12.253-03:00  INFO 927183 --- [           main] [f7662191-a5f5-47cc-acf4-f905b6f66bb0] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 138ms userId=player-tools planId=-
2026-12-04T22:53:12.265-03:00  INFO 927183 --- [           main] [4ffbbc40-2c63-48f9-9d1d-8aaadeb9b14a] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 202 7ms userId=player-tools planId=-
2026-12-04T22:53:12.349-03:00  INFO 927183 --- [           main] [1e3f0410-9476-44d8-911a-c8f767615706] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=ver_personagem player=player-tools outcome=ok durationMs=69
2026-12-04T22:53:12.365-03:00  INFO 927183 --- [           main] [1e3f0410-9476-44d8-911a-c8f767615706] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 98ms userId=player-tools planId=-
2026-12-04T22:53:12.393-03:00  INFO 927183 --- [           main] [faabb27f-5507-4c86-811f-6cfbfb13469e] c.l.daruma.mcp.service.DarumaToolRunner  : Daruma tool=registrar_noite player=player-tools outcome=ok durationMs=22
2026-12-04T22:53:12.394-03:00  INFO 927183 --- [           main] [faabb27f-5507-4c86-811f-6cfbfb13469e] c.l.f.shared.web.RequestLogFilter        : POST /daruma/mcp 200 27ms userId=player-tools planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
