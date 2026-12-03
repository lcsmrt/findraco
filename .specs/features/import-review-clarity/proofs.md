# import-review-clarity proofs

**HEAD**: 3f54ca9f
**Tree**: clean
**Shell**: /bin/sh
**Result**: 22 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#linkedRowCarri` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#distantSameAmo` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsNev` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesAre` | pass |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesSki` | pass |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchLinke` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsOff` | pass |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#chosenNearMatc` | pass |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#emptyStatement` | pass |
| C9 | `run unit / ✓ importCounts > words the confirm control by what happens` | pass |
| C10 | `run unit / ✓ ImportPage > shows a matched row as the recorded transaction` | pass |
| C11 | `run unit / ✓ ImportPage > says what a match changes` | pass |
| C12 | `run unit / ✓ ImportPage > shows a new row as the transaction it creates` | pass |
| C13 | `run unit / ✓ ImportPage > links a near match when the member confirms it` | pass |
| C14 | `run unit / ✓ ImportPage > shows only choices for a matched row` | pass |
| C15 | `run unit / ✓ ImportPage > picks another candidate for a matched row` | pass |
| C16 | `run unit / ✓ ImportPage > adds a matched row as new instead` | pass |
| C18 | `run unit / ✓ ImportPage > ignores a matched row from its sheet` | pass |
| C19 | `run unit / ✓ ImportPage > stays on the upload screen when the statement has no movements` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |

## Output

`Run unit` - exit 0

```
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > ignores a matched row from its sheet 99ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > saves a row change 139ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > shows the result after the commit 54ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > offers to continue an existing draft 18ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > continues with earlier choices 31ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > asks before replacing a draft 52ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > replaces the draft when the member discards it 60ms
 ✓ |unit| src/features/imports/ImportPage.test.tsx > ImportPage > undoes a past import after confirmation 66ms

 Test Files  3 passed (3)
      Tests  30 passed (30)
   Start at  21:59:31
   Duration  4.69s (transform 395ms, setup 353ms, collect 2.50s, tests 1.48s, environment 1.50s, prepare 144ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#linkedRowCarri` - exit 0

```
2026-12-02T21:59:56.041-03:00  INFO 606367 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T21:59:56.042-03:00  INFO 606367 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T21:59:56.044-03:00  INFO 606367 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T21:59:56.170-03:00  INFO 606367 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T21:59:56.170-03:00  INFO 606367 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T21:59:56.171-03:00  INFO 606367 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-02T21:59:56.205-03:00  INFO 606367 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.648 seconds (process running for 10.952)
2026-12-02T21:59:57.064-03:00  INFO 606367 --- [           main] [4ed9a55c-0a23-44ef-a30e-9ec1938926d6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 314ms userId=1 planId=1
2026-12-02T21:59:57.195-03:00  INFO 606367 --- [           main] [b4ac66ee-42c3-415e-be15-7afbac7280b1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 51ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#distantSameAmo` - exit 0

```
2026-12-02T22:00:23.729-03:00  INFO 606922 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T22:00:23.729-03:00  INFO 606922 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T22:00:23.731-03:00  INFO 606922 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T22:00:23.848-03:00  INFO 606922 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T22:00:23.848-03:00  INFO 606922 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:00:23.850-03:00  INFO 606922 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:00:23.883-03:00  INFO 606922 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.461 seconds (process running for 10.745)
2026-12-02T22:00:24.632-03:00  INFO 606922 --- [           main] [4f53ab37-cfaf-42d3-b69d-0530cd44aa62] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 228ms userId=1 planId=1
2026-12-02T22:00:24.783-03:00  INFO 606922 --- [           main] [6266dcb9-944f-4d15-8424-154205d28054] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 142ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsNev` - exit 0

```
2026-12-02T22:00:50.549-03:00  INFO 607482 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T22:00:50.550-03:00  INFO 607482 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T22:00:50.551-03:00  INFO 607482 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T22:00:50.676-03:00  INFO 607482 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T22:00:50.677-03:00  INFO 607482 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:00:50.678-03:00  INFO 607482 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:00:50.713-03:00  INFO 607482 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.738 seconds (process running for 11.053)
2026-12-02T22:00:51.540-03:00  INFO 607482 --- [           main] [31370c65-8433-43f1-b616-23ede54861ca] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 331ms userId=1 planId=1
2026-12-02T22:00:51.682-03:00  INFO 607482 --- [           main] [ec050015-d887-4f5a-ac04-47e45a8c23a6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 45ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesAre` - exit 0

```
2026-12-02T22:01:17.363-03:00  INFO 607955 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T22:01:17.365-03:00  INFO 607955 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T22:01:17.366-03:00  INFO 607955 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T22:01:17.368-03:00  INFO 607955 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T22:01:17.494-03:00  INFO 607955 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T22:01:17.494-03:00  INFO 607955 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:01:17.496-03:00  INFO 607955 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T22:01:17.530-03:00  INFO 607955 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.78 seconds (process running for 11.172)
2026-12-02T22:01:18.398-03:00  INFO 607955 --- [           main] [42e068ba-5f1c-4bcb-bfbe-7bfc90240b7d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 329ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchesSki` - exit 0

```
2026-12-02T22:01:44.875-03:00  INFO 608443 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T22:01:44.877-03:00  INFO 608443 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T22:01:44.878-03:00  INFO 608443 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T22:01:44.879-03:00  INFO 608443 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T22:01:45.000-03:00  INFO 608443 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T22:01:45.000-03:00  INFO 608443 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:01:45.001-03:00  INFO 608443 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-02T22:01:45.036-03:00  INFO 608443 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.564 seconds (process running for 10.895)
2026-12-02T22:01:45.930-03:00  INFO 608443 --- [           main] [33081a60-a255-4fd1-93a7-5b0b21b45803] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 376ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchLinke` - exit 0

```
2026-12-02T22:02:12.110-03:00  INFO 608931 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:02:12.111-03:00  INFO 608931 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:02:12.143-03:00  INFO 608931 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.55 seconds (process running for 10.859)
2026-12-02T22:02:12.977-03:00  INFO 608931 --- [           main] [388fb60c-043b-4268-8960-c32a998af64b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 342ms userId=1 planId=1
2026-12-02T22:02:13.009-03:00  WARN 608931 --- [           main] [dcf419b7-6157-4ab7-b946-b11ffdf2d9a0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T22:02:13.012-03:00  WARN 608931 --- [           main] [dcf419b7-6157-4ab7-b946-b11ffdf2d9a0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T22:02:13.013-03:00  WARN 608931 --- [           main] [dcf419b7-6157-4ab7-b946-b11ffdf2d9a0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T22:02:13.111-03:00  INFO 608931 --- [           main] [dcf419b7-6157-4ab7-b946-b11ffdf2d9a0] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 120ms userId=1 planId=1
2026-12-02T22:02:13.177-03:00  INFO 608931 --- [           main] [9336d18f-cda1-4f6f-944a-6e429786ea1c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 57ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#nearMatchIsOff` - exit 0

```
2026-12-02T22:02:38.798-03:00  INFO 609419 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:02:38.799-03:00  INFO 609419 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:02:38.834-03:00  INFO 609419 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.619 seconds (process running for 10.884)
2026-12-02T22:02:39.670-03:00  INFO 609419 --- [           main] [f9cdeeb0-b6c1-4a01-aa32-00a256be75ae] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 331ms userId=1 planId=1
2026-12-02T22:02:39.723-03:00  WARN 609419 --- [           main] [81f27d85-cb81-427c-84d9-2a0acff0edfc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T22:02:39.727-03:00  WARN 609419 --- [           main] [81f27d85-cb81-427c-84d9-2a0acff0edfc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T22:02:39.727-03:00  WARN 609419 --- [           main] [81f27d85-cb81-427c-84d9-2a0acff0edfc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T22:02:39.804-03:00  INFO 609419 --- [           main] [81f27d85-cb81-427c-84d9-2a0acff0edfc] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 110ms userId=1 planId=1
2026-12-02T22:02:39.852-03:00  INFO 609419 --- [           main] [870210f0-4369-4a2c-89d8-807c2d6d7e13] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 46ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#chosenNearMatc` - exit 0

```
2026-12-02T22:03:06.237-03:00  INFO 609892 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:03:06.238-03:00  INFO 609892 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:03:06.277-03:00  INFO 609892 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.513 seconds (process running for 10.878)
2026-12-02T22:03:07.140-03:00  INFO 609892 --- [           main] [e8a62a24-b2c9-4ee2-9148-b128adfd3118] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 340ms userId=1 planId=1
2026-12-02T22:03:07.180-03:00  WARN 609892 --- [           main] [c13cf473-17c0-4f9c-9fa2-22bd9998eecf] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T22:03:07.184-03:00  WARN 609892 --- [           main] [c13cf473-17c0-4f9c-9fa2-22bd9998eecf] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T22:03:07.185-03:00  WARN 609892 --- [           main] [c13cf473-17c0-4f9c-9fa2-22bd9998eecf] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T22:03:07.262-03:00  INFO 609892 --- [           main] [c13cf473-17c0-4f9c-9fa2-22bd9998eecf] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 106ms userId=1 planId=1
2026-12-02T22:03:07.378-03:00  INFO 609892 --- [           main] [8531233e-1042-46dd-8762-bb3555d196cc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 60ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportClarityIT#emptyStatement` - exit 0

```
2026-12-02T22:03:33.414-03:00  INFO 610373 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T22:03:33.415-03:00  INFO 610373 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T22:03:33.416-03:00  INFO 610373 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T22:03:33.543-03:00  INFO 610373 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T22:03:33.544-03:00  INFO 610373 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T22:03:33.545-03:00  INFO 610373 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T22:03:33.579-03:00  INFO 610373 --- [           main] [] c.l.f.transaction.ImportClarityIT        : Started ImportClarityIT in 9.572 seconds (process running for 10.886)
2026-12-02T22:03:34.308-03:00  INFO 610373 --- [           main] [4dcce290-ee04-40a9-adaa-cc2b0df297cc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 422 229ms userId=1 planId=1
2026-12-02T22:03:34.386-03:00  INFO 610373 --- [           main] [1eed3bce-1316-47ba-bc6b-e634ab335538] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 43ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
