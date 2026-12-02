# import-review proofs

**HEAD**: e710c462
**Tree**: clean
**Shell**: /bin/sh
**Result**: 53 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#uploadOpensDraft` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#newRowIsProposed` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#storedOrRepeated` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAr` | pass |
| C5 | `run unit / ✓ importCounts > counts import and link rows as N and the rest as M` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitCreatesCh` | pass |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitAnswersCo` | pass |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#invalidFileOpens` | pass |
| C9 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#matchingTransacti` | pass |
| C10 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#closestCandidateI` | pass |
| C11 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#oneTargetPerRevie` | pass |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkKeepsTransa` | pass |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkConfirmsFor` | pass |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#switchedLinkImp` | pass |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#goneTargetImpor` | pass |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#knownTextS` | pass |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#unknownTex` | pass |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#goneCatego` | pass |
| C19 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#neutralRow` | pass |
| C20 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#changedSugge` | pass |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#pastImportsAreLis` | pass |
| C22 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoTrashesCreate` | pass |
| C23 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoRevertsLinks'` | pass |
| C24 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoKeepsLaterEdi` | pass |
| C25 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#secondUndoIsRefus` | pass |
| C26 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAr` | pass |
| C28 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#discardDelet` | pass |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#secondUploadIsRe` | pass |
| C30 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitDeletesDr` | pass |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftExpiryIT#oldDraftsE` | pass |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#draftIsOwner` | pass |
| C34 | `run unit / ✓ importCounts > disables the commit when nothing is importable` | pass |
| C35 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#failedCommitKee` | pass |
| C36 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#concurrentCommi` | pass |
| C37 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#formerMemberCan` | pass |
| C38 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoredRowsAreNo` | pass |
| C39 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#viewerIsRefused' ` | pass |
| C40 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#actionRules' -Ds` | pass |
| C41 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='TransactionLinkTest#linkAndUnlink' ` | pass |
| C42 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportBatchTest#undoOnce' -Dsurefir` | pass |
| C43 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#neutralKindClear` | pass |
| C44 | `run unit / ✓ useCommitImport > commits and refreshes transactions` | pass |
| C45 | `run unit / ✓ ImportPage > shows the review after the upload` | pass |
| C46 | `run unit / ✓ ImportPage > saves a row change` | pass |
| C47 | `run unit / ✓ ImportPage > shows the result after the commit` | pass |
| C48 | `run unit / ✓ ImportPage > offers to continue an existing draft` | pass |
| C49 | `run unit / ✓ ImportPage > continues with earlier choices` | pass |
| C50 | `run unit / ✓ ImportPage > asks before replacing a draft` | pass |
| C51 | `run unit / ✓ ImportPage > undoes a past import after confirmation` | pass |
| C52 | `run unit / ✓ TransactionsPage > import opens the import page` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |

## Output

`Run unit` - exit 0

```
Creating Table Instance...

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > replaces a custom range with the This month preset (PNAV-03 AC 1) 260ms
stdout | src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05)
Creating Table Instance...

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > keeps the period when all filters are cleared (PNAV-02 AC 4) 119ms
 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05) 26ms

 Test Files  5 passed (5)
      Tests  71 passed (71)
   Start at  00:35:15
   Duration  13.62s (transform 741ms, setup 526ms, collect 5.67s, tests 11.31s, environment 2.39s, prepare 260ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#uploadOpensDraft` - exit 0

```
2026-12-02T00:35:53.685-03:00  INFO 421987 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:35:53.687-03:00  INFO 421987 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:35:53.688-03:00  INFO 421987 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:35:53.689-03:00  INFO 421987 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:35:53.827-03:00  INFO 421987 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:35:53.828-03:00  INFO 421987 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:35:53.830-03:00  INFO 421987 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T00:35:53.870-03:00  INFO 421987 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 12.43 seconds (process running for 13.931)
2026-12-02T00:35:54.808-03:00  INFO 421987 --- [           main] [635cb727-6112-40b2-985d-da4309ff8ec9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 421ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#newRowIsProposed` - exit 0

```
2026-12-02T00:36:24.485-03:00  INFO 423036 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:36:24.487-03:00  INFO 423036 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:36:24.488-03:00  INFO 423036 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:36:24.490-03:00  INFO 423036 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:36:24.641-03:00  INFO 423036 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:36:24.641-03:00  INFO 423036 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:36:24.642-03:00  INFO 423036 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:36:24.679-03:00  INFO 423036 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 11.88 seconds (process running for 14.068)
2026-12-02T00:36:25.548-03:00  INFO 423036 --- [           main] [3954a3b3-f6af-4495-b1c8-b81fddc5d0c5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 384ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#storedOrRepeated` - exit 0

```
2026-12-02T00:36:52.643-03:00  INFO 423733 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:36:52.645-03:00  INFO 423733 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:36:52.646-03:00  INFO 423733 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:36:52.648-03:00  INFO 423733 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:36:52.788-03:00  INFO 423733 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:36:52.788-03:00  INFO 423733 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:36:52.790-03:00  INFO 423733 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:36:52.826-03:00  INFO 423733 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.92 seconds (process running for 12.333)
2026-12-02T00:36:53.727-03:00  INFO 423733 --- [           main] [e6e16a98-e3fa-4887-9a50-3e79c7bcfc7c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 381ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAr` - exit 0

```
2026-12-02T00:37:21.848-03:00  INFO 424544 --- [           main] [fe34a084-5a65-4ef0-96e6-dd5884482d6a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 335ms userId=1 planId=1
2026-12-02T00:37:21.895-03:00  INFO 424544 --- [           main] [ae2c7aa2-5ba6-475e-9fcc-c4125511ecc0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 36ms userId=1 planId=1
2026-12-02T00:37:21.918-03:00  WARN 424544 --- [           main] [19fd4ee3-fbbb-4d66-8f81-4264aa6e5ef4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:37:21.921-03:00  WARN 424544 --- [           main] [19fd4ee3-fbbb-4d66-8f81-4264aa6e5ef4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:37:21.922-03:00  WARN 424544 --- [           main] [19fd4ee3-fbbb-4d66-8f81-4264aa6e5ef4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:37:21.983-03:00  INFO 424544 --- [           main] [19fd4ee3-fbbb-4d66-8f81-4264aa6e5ef4] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 84ms userId=1 planId=1
2026-12-02T00:37:22.018-03:00  INFO 424544 --- [           main] [89416da7-180f-4270-a422-77727c8a3d4f] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 32ms userId=1 planId=1
2026-12-02T00:37:22.103-03:00  INFO 424544 --- [           main] [6e8573b5-ac7e-469a-ac35-01ff800e434b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 25ms userId=1 planId=1
2026-12-02T00:37:22.138-03:00  INFO 424544 --- [           main] [c45a9522-b141-47d9-9220-20c4ef959481] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 25ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitCreatesCh` - exit 0

```
2026-12-02T00:37:48.136-03:00  INFO 425001 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:37:48.174-03:00  INFO 425001 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.347 seconds (process running for 11.674)
2026-12-02T00:37:49.076-03:00  INFO 425001 --- [           main] [78fcd894-8546-4efe-b8a9-990d782310c2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 366ms userId=1 planId=1
2026-12-02T00:37:49.107-03:00  WARN 425001 --- [           main] [6df0b25d-87b1-4547-9add-4e17c4170fab] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:37:49.111-03:00  WARN 425001 --- [           main] [6df0b25d-87b1-4547-9add-4e17c4170fab] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:37:49.111-03:00  WARN 425001 --- [           main] [6df0b25d-87b1-4547-9add-4e17c4170fab] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:37:49.197-03:00  INFO 425001 --- [           main] [6df0b25d-87b1-4547-9add-4e17c4170fab] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 107ms userId=1 planId=1
2026-12-02T00:37:49.235-03:00  INFO 425001 --- [           main] [ecce7af6-16e9-42ee-9482-1b71ba3037f3] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 35ms userId=1 planId=1
2026-12-02T00:37:49.296-03:00  INFO 425001 --- [           main] [793a013c-ef38-4c0e-852a-c45ebb076b3b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 59ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitAnswersCo` - exit 0

```
2026-12-02T00:38:14.680-03:00  INFO 425495 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T00:38:14.721-03:00  INFO 425495 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.323 seconds (process running for 11.669)
2026-12-02T00:38:15.634-03:00  INFO 425495 --- [           main] [67c8f060-234b-421e-8b7a-f61380ae2fdd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 370ms userId=1 planId=1
2026-12-02T00:38:15.672-03:00  WARN 425495 --- [           main] [867a4940-7581-42a2-aea2-127c997d59b6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:38:15.675-03:00  WARN 425495 --- [           main] [867a4940-7581-42a2-aea2-127c997d59b6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:38:15.675-03:00  WARN 425495 --- [           main] [867a4940-7581-42a2-aea2-127c997d59b6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:38:15.739-03:00  INFO 425495 --- [           main] [867a4940-7581-42a2-aea2-127c997d59b6] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 86ms userId=1 planId=1
2026-12-02T00:38:15.816-03:00  INFO 425495 --- [           main] [ce344f04-51e9-41e7-a70c-2cfd2bf031d4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 76ms userId=1 planId=1
2026-12-02T00:38:15.938-03:00  INFO 425495 --- [           main] [d95e2053-0233-434e-972c-a4fecd9d801a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 86ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#invalidFileOpens` - exit 0

```
2026-12-02T00:38:41.836-03:00  INFO 426133 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:38:41.837-03:00  INFO 426133 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:38:41.839-03:00  INFO 426133 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:38:42.049-03:00  INFO 426133 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:38:42.049-03:00  INFO 426133 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:38:42.052-03:00  INFO 426133 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T00:38:42.110-03:00  INFO 426133 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.384 seconds (process running for 11.699)
2026-12-02T00:38:42.998-03:00  INFO 426133 --- [           main] [defd6d66-6d46-4e4b-bb28-22d044f95db6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 422 335ms userId=1 planId=1
2026-12-02T00:38:43.223-03:00  INFO 426133 --- [           main] [304884d3-7a79-4779-bec9-67ed299d1f17] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 58ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#matchingTransacti` - exit 0

```
2026-12-02T00:39:09.583-03:00  INFO 426884 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:39:09.584-03:00  INFO 426884 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:39:09.586-03:00  INFO 426884 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:39:09.711-03:00  INFO 426884 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:39:09.712-03:00  INFO 426884 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:39:09.713-03:00  INFO 426884 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:39:09.749-03:00  INFO 426884 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.039 seconds (process running for 11.36)
2026-12-02T00:39:10.566-03:00  INFO 426884 --- [           main] [a5b9336e-2f25-48a3-8258-2c1bad515723] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 312ms userId=1 planId=1
2026-12-02T00:39:10.679-03:00  INFO 426884 --- [           main] [bd051ee2-928d-4587-af30-6a60242fa3ce] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 51ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#closestCandidateI` - exit 0

```
2026-12-02T00:39:36.810-03:00  INFO 427403 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:39:36.811-03:00  INFO 427403 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:39:36.812-03:00  INFO 427403 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:39:36.952-03:00  INFO 427403 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:39:36.953-03:00  INFO 427403 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:39:36.954-03:00  INFO 427403 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:39:36.994-03:00  INFO 427403 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.904 seconds (process running for 12.194)
2026-12-02T00:39:37.797-03:00  INFO 427403 --- [           main] [ba94a907-fd28-4d9d-b644-9ce3b7fecbf0] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 234ms userId=1 planId=1
2026-12-02T00:39:37.939-03:00  INFO 427403 --- [           main] [8b1c9a2e-cf36-4067-a1f2-765b62e17f36] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 134ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#oneTargetPerRevie` - exit 0

```
2026-12-02T00:40:04.927-03:00  INFO 428099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:40:04.929-03:00  INFO 428099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:40:04.930-03:00  INFO 428099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:40:04.932-03:00  INFO 428099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:40:05.091-03:00  INFO 428099 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:40:05.092-03:00  INFO 428099 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:40:05.093-03:00  INFO 428099 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:40:05.131-03:00  INFO 428099 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.827 seconds (process running for 12.353)
2026-12-02T00:40:06.032-03:00  INFO 428099 --- [           main] [2b85935b-0e99-4fc1-92c0-2f40837acfaa] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 368ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkKeepsTransa` - exit 0

```
2026-12-02T00:40:31.742-03:00  INFO 428805 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:40:31.743-03:00  INFO 428805 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:40:31.877-03:00  INFO 428805 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:40:31.877-03:00  INFO 428805 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:40:31.879-03:00  INFO 428805 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:40:31.914-03:00  INFO 428805 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.092 seconds (process running for 11.526)
2026-12-02T00:40:32.760-03:00  INFO 428805 --- [           main] [1c2ae98b-6e00-4d12-80a3-a3d5935ca39e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 313ms userId=1 planId=1
2026-12-02T00:40:32.863-03:00  INFO 428805 --- [           main] [f61fff31-3fe4-475c-b1ec-05b2af4b1483] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 89ms userId=1 planId=1
2026-12-02T00:40:32.925-03:00  INFO 428805 --- [           main] [f26d0c6f-f660-4fa6-b4d1-6b872ccc1427] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 29ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkConfirmsFor` - exit 0

```
2026-12-02T00:41:00.793-03:00  WARN 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T00:41:00.793-03:00  WARN 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T00:41:00.794-03:00  WARN 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-02T00:41:00.794-03:00  WARN 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T00:41:00.795-03:00  WARN 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T00:41:00.985-03:00  INFO 429536 --- [           main] [e361cbb8-59dc-4d77-83cd-eac3d7a44e61] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 333ms userId=1 planId=1
2026-12-02T00:41:01.177-03:00  INFO 429536 --- [           main] [1f35b989-08fb-4449-a46b-1a60e85da001] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 128ms userId=1 planId=1
2026-12-02T00:41:01.273-03:00  INFO 429536 --- [           main] [bf0b41cd-0bfe-45a6-bf01-f2566b0abde5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 94ms userId=1 planId=1
2026-12-02T00:41:01.330-03:00  INFO 429536 --- [           main] [77fb74d4-c448-429a-84d9-d7f845948728] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#switchedLinkImp` - exit 0

```
2026-12-02T00:41:27.518-03:00  INFO 430052 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:41:27.519-03:00  INFO 430052 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:41:27.558-03:00  INFO 430052 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.499 seconds (process running for 11.872)
2026-12-02T00:41:28.454-03:00  INFO 430052 --- [           main] [b24d0939-033a-4565-ac6f-979d963f6557] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 331ms userId=1 planId=1
2026-12-02T00:41:28.530-03:00  WARN 430052 --- [           main] [ffe41b56-8885-44c5-9720-03f102c9aa32] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:41:28.533-03:00  WARN 430052 --- [           main] [ffe41b56-8885-44c5-9720-03f102c9aa32] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:41:28.534-03:00  WARN 430052 --- [           main] [ffe41b56-8885-44c5-9720-03f102c9aa32] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:41:28.599-03:00  INFO 430052 --- [           main] [ffe41b56-8885-44c5-9720-03f102c9aa32] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 88ms userId=1 planId=1
2026-12-02T00:41:28.669-03:00  INFO 430052 --- [           main] [a3250013-8806-42ff-9b53-a159b25420c3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 68ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#goneTargetImpor` - exit 0

```
2026-12-02T00:41:54.820-03:00  INFO 430567 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:41:54.822-03:00  INFO 430567 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:41:54.961-03:00  INFO 430567 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:41:54.962-03:00  INFO 430567 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:41:54.963-03:00  INFO 430567 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:41:55.001-03:00  INFO 430567 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.469 seconds (process running for 11.943)
2026-12-02T00:41:55.827-03:00  INFO 430567 --- [           main] [be0d7d61-6e8e-4be4-9706-9ce81a2a4144] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 321ms userId=1 planId=1
2026-12-02T00:41:55.899-03:00  INFO 430567 --- [           main] [1286687f-82c5-4157-bf06-f6bc0e4aeeab] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-02T00:41:55.998-03:00  INFO 430567 --- [           main] [654f75c0-d3aa-4f21-b453-58c8311eb7b0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 96ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#knownTextS` - exit 0

```
2026-12-02T00:42:21.722-03:00  INFO 431034 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:42:21.723-03:00  INFO 431034 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:42:21.725-03:00  INFO 431034 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:42:21.868-03:00  INFO 431034 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:42:21.868-03:00  INFO 431034 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:42:21.870-03:00  INFO 431034 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T00:42:21.909-03:00  INFO 431034 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.268 seconds (process running for 11.596)
2026-12-02T00:42:22.694-03:00  INFO 431034 --- [           main] [e6a4fb9f-bbfd-45f0-9684-93331f288a4e] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 222ms userId=1 planId=1
2026-12-02T00:42:22.894-03:00  INFO 431034 --- [           main] [60a90e09-d4cc-4400-91da-65e4f39fac1c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 192ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#unknownTex` - exit 0

```
2026-12-02T00:42:49.140-03:00  INFO 431508 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:42:49.143-03:00  INFO 431508 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:42:49.144-03:00  INFO 431508 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:42:49.145-03:00  INFO 431508 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:42:49.285-03:00  INFO 431508 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:42:49.285-03:00  INFO 431508 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:42:49.287-03:00  INFO 431508 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T00:42:49.325-03:00  INFO 431508 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.41 seconds (process running for 11.789)
2026-12-02T00:42:50.188-03:00  INFO 431508 --- [           main] [70e50c17-3c10-4e75-a508-1f2f31c6fd9b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 329ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#goneCatego` - exit 0

```
2026-12-02T00:43:16.124-03:00  INFO 432028 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:43:16.126-03:00  INFO 432028 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:43:16.127-03:00  INFO 432028 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:43:16.128-03:00  INFO 432028 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:43:16.260-03:00  INFO 432028 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:43:16.260-03:00  INFO 432028 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:43:16.262-03:00  INFO 432028 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:43:16.298-03:00  INFO 432028 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.289 seconds (process running for 11.549)
2026-12-02T00:43:17.211-03:00  INFO 432028 --- [           main] [9bfe3c07-c48c-4947-905c-beee28005274] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 348ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#neutralRow` - exit 0

```
2026-12-02T00:43:43.317-03:00  INFO 432580 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T00:43:43.319-03:00  INFO 432580 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:43:43.320-03:00  INFO 432580 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:43:43.322-03:00  INFO 432580 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:43:43.449-03:00  INFO 432580 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:43:43.449-03:00  INFO 432580 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:43:43.451-03:00  INFO 432580 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:43:43.494-03:00  INFO 432580 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.562 seconds (process running for 11.966)
2026-12-02T00:43:44.396-03:00  INFO 432580 --- [           main] [690956ea-1a89-4a3f-90c6-a79a3bd09997] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 361ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#changedSugge` - exit 0

```
2026-12-02T00:44:10.642-03:00  INFO 433159 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.239 seconds (process running for 11.546)
2026-12-02T00:44:11.645-03:00  INFO 433159 --- [           main] [cf926686-2440-4730-9c8a-cbd1ce2ec080] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 466ms userId=1 planId=1
2026-12-02T00:44:11.816-03:00  WARN 433159 --- [           main] [80829989-b7ce-4a56-8f12-a498a540800b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:44:11.820-03:00  WARN 433159 --- [           main] [80829989-b7ce-4a56-8f12-a498a540800b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:44:11.821-03:00  WARN 433159 --- [           main] [80829989-b7ce-4a56-8f12-a498a540800b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:44:11.904-03:00  INFO 433159 --- [           main] [80829989-b7ce-4a56-8f12-a498a540800b] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 128ms userId=1 planId=1
2026-12-02T00:44:11.948-03:00  INFO 433159 --- [           main] [dc75ca18-764f-4230-b85d-93313fbfbe01] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 40ms userId=1 planId=1
2026-12-02T00:44:11.992-03:00  INFO 433159 --- [           main] [da36dbae-931e-432e-a2f9-effdca666017] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 41ms userId=1 planId=1
2026-12-02T00:44:12.024-03:00  INFO 433159 --- [           main] [73d5a98f-186d-4325-904e-5e56ea3f84b4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 30ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#pastImportsAreLis` - exit 0

```
2026-12-02T00:44:38.782-03:00  INFO 433673 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:44:38.782-03:00  INFO 433673 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:44:38.784-03:00  INFO 433673 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:44:38.819-03:00  INFO 433673 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.433 seconds (process running for 11.817)
2026-12-02T00:44:39.681-03:00  INFO 433673 --- [           main] [789318f2-1761-4299-8127-0b8bd5e2be11] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 358ms userId=1 planId=1
2026-12-02T00:44:39.771-03:00  INFO 433673 --- [           main] [ee0d2637-6649-4bc4-9e5b-7eb55bf487f8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 84ms userId=1 planId=1
2026-12-02T00:44:39.849-03:00  INFO 433673 --- [           main] [fcd86c46-101b-4633-9bc3-01ec2c7f17a3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 70ms userId=2 planId=1
2026-12-02T00:44:39.901-03:00  INFO 433673 --- [           main] [6e771f40-0f8e-49f6-b9d4-d766da480daa] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 50ms userId=2 planId=1
2026-12-02T00:44:39.930-03:00  INFO 433673 --- [           main] [d3b25d18-5881-404a-92c3-cbfa4f355752] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 26ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoTrashesCreate` - exit 0

```
2026-12-02T00:45:06.875-03:00  INFO 434225 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:45:06.875-03:00  INFO 434225 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:45:06.876-03:00  INFO 434225 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:45:06.915-03:00  INFO 434225 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.06 seconds (process running for 11.479)
2026-12-02T00:45:07.782-03:00  INFO 434225 --- [           main] [5d70bf59-a24a-4c6c-8a75-e233646b47f3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 371ms userId=1 planId=1
2026-12-02T00:45:07.867-03:00  INFO 434225 --- [           main] [ddb7a0bd-5daf-479d-ba1a-9f1ce498f2bf] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 77ms userId=1 planId=1
2026-12-02T00:45:07.989-03:00  INFO 434225 --- [           main] [25a2b284-06e8-41fe-8318-c26711e6e3bc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 41ms userId=1 planId=1
2026-12-02T00:45:08.094-03:00  INFO 434225 --- [           main] [a42d1201-d4e6-4746-9669-b544d3141ba7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 67ms userId=1 planId=1
2026-12-02T00:45:08.124-03:00  INFO 434225 --- [           main] [7cdc5c8a-fc97-4588-8d61-873eab05ae44] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/trash 200 27ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoRevertsLinks'` - exit 0

```
2026-12-02T00:45:34.990-03:00  WARN 434766 --- [           main] [f34e74b0-ca3e-47ab-8739-9aadbb03209c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T00:45:34.991-03:00  WARN 434766 --- [           main] [f34e74b0-ca3e-47ab-8739-9aadbb03209c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T00:45:34.991-03:00  WARN 434766 --- [           main] [f34e74b0-ca3e-47ab-8739-9aadbb03209c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T00:45:35.161-03:00  INFO 434766 --- [           main] [f34e74b0-ca3e-47ab-8739-9aadbb03209c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 288ms userId=1 planId=1
2026-12-02T00:45:35.298-03:00  INFO 434766 --- [           main] [f656b532-7d3c-4153-ab1d-fc452d3d7871] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 122ms userId=1 planId=1
2026-12-02T00:45:35.397-03:00  INFO 434766 --- [           main] [8c1e5b36-9ee0-4921-97d8-a45f6db28387] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 97ms userId=1 planId=1
2026-12-02T00:45:35.421-03:00  INFO 434766 --- [           main] [994ede61-985a-4341-9da1-810c18ea0ae6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-02T00:45:35.473-03:00  INFO 434766 --- [           main] [cd804fac-13a3-421b-a74d-0b05b456f30b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 25ms userId=1 planId=1
2026-12-02T00:45:35.485-03:00  INFO 434766 --- [           main] [6603af9a-132f-4177-9d50-6430725556a0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoKeepsLaterEdi` - exit 0

```
2026-12-02T00:46:03.165-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:46:03.166-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:46:03.166-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:46:03.166-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T00:46:03.166-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T00:46:03.167-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T00:46:03.167-03:00  WARN 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-02T00:46:03.224-03:00  INFO 435307 --- [           main] [9b903133-8d54-4887-b9ed-aed23daa8ac5] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 92ms userId=1 planId=1
2026-12-02T00:46:03.252-03:00  INFO 435307 --- [           main] [a400b673-6cba-47ea-b553-b468a46afc1b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 26ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#secondUndoIsRefus` - exit 0

```
2026-12-02T00:46:29.428-03:00  INFO 435803 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:46:29.428-03:00  INFO 435803 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:46:29.430-03:00  INFO 435803 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:46:29.465-03:00  INFO 435803 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.012 seconds (process running for 11.39)
2026-12-02T00:46:30.343-03:00  INFO 435803 --- [           main] [c9b9abf4-b685-4be3-b419-59823b5590ff] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 405ms userId=1 planId=1
2026-12-02T00:46:30.442-03:00  INFO 435803 --- [           main] [27d7e771-336a-434f-9a88-d56739c45c23] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 91ms userId=1 planId=1
2026-12-02T00:46:30.486-03:00  INFO 435803 --- [           main] [9736fc64-aee4-4156-9975-b37e9abd7f7d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 37ms userId=1 planId=1
2026-12-02T00:46:30.504-03:00  INFO 435803 --- [           main] [0f9b86bf-ec92-4031-8646-ef5cb6f807df] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 17ms userId=1 planId=1
2026-12-02T00:46:30.630-03:00  INFO 435803 --- [           main] [2697383d-600c-4f72-8dc6-218bda78ded7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 31ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#discardDelet` - exit 0

```
2026-12-02T00:46:57.143-03:00  INFO 436306 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:46:57.284-03:00  INFO 436306 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:46:57.284-03:00  INFO 436306 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:46:57.286-03:00  INFO 436306 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:46:57.325-03:00  INFO 436306 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.408 seconds (process running for 11.784)
2026-12-02T00:46:58.210-03:00  INFO 436306 --- [           main] [4e779be7-9391-4ebb-a443-d8abd79f75cb] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 383ms userId=1 planId=1
2026-12-02T00:46:58.272-03:00  INFO 436306 --- [           main] [df57865a-5137-4dd1-aabf-3fdc87698610] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 48ms userId=1 planId=1
2026-12-02T00:46:58.301-03:00  INFO 436306 --- [           main] [6ff64cda-9568-4111-9172-5d3f91535ab4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 27ms userId=1 planId=1
2026-12-02T00:46:58.444-03:00  INFO 436306 --- [           main] [70464fa1-c4df-4b06-8982-219545e74b5a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 43ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#secondUploadIsRe` - exit 0

```
2026-12-02T00:47:24.393-03:00  INFO 436805 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:47:24.394-03:00  INFO 436805 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:47:24.521-03:00  INFO 436805 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:47:24.522-03:00  INFO 436805 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:47:24.523-03:00  INFO 436805 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:47:24.562-03:00  INFO 436805 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.034 seconds (process running for 11.521)
2026-12-02T00:47:25.417-03:00  INFO 436805 --- [           main] [96098f85-854c-40e6-9365-d289a7948966] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 371ms userId=1 planId=1
2026-12-02T00:47:25.450-03:00  INFO 436805 --- [           main] [44f240fd-0fa2-45de-97df-b34af5c1b272] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 409 26ms userId=1 planId=1
2026-12-02T00:47:25.524-03:00  INFO 436805 --- [           main] [5ef53db8-e672-4f39-9e13-23add7d414b4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 43ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitDeletesDr` - exit 0

```
2026-12-02T00:47:52.293-03:00  INFO 437306 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:47:52.294-03:00  INFO 437306 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:47:52.424-03:00  INFO 437306 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:47:52.425-03:00  INFO 437306 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:47:52.426-03:00  INFO 437306 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:47:52.464-03:00  INFO 437306 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.391 seconds (process running for 11.804)
2026-12-02T00:47:53.338-03:00  INFO 437306 --- [           main] [79bd1a4e-639e-42b6-9fc0-2c6bf2314d30] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 368ms userId=1 planId=1
2026-12-02T00:47:53.433-03:00  INFO 437306 --- [           main] [0881f6c0-c2e2-4bed-af07-de510a2865fe] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 83ms userId=1 planId=1
2026-12-02T00:47:53.464-03:00  INFO 437306 --- [           main] [623b5234-642c-498b-bd84-39f299e19b13] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 28ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftExpiryIT#oldDraftsE` - exit 0

```
2026-12-02T00:48:19.582-03:00  INFO 437791 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:48:19.716-03:00  INFO 437791 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:48:19.717-03:00  INFO 437791 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:48:19.718-03:00  INFO 437791 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:48:19.764-03:00  INFO 437791 --- [           main] [] c.l.f.transaction.ImportDraftExpiryIT    : Started ImportDraftExpiryIT in 10.101 seconds (process running for 11.437)
2026-12-02T00:48:20.632-03:00  INFO 437791 --- [           main] [cbd6eac4-6674-4789-b8ac-b7acc1e99caa] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 343ms userId=1 planId=1
2026-12-02T00:48:20.667-03:00  INFO 437791 --- [           main] [6d63e136-46a2-496e-ba3e-a5d2c9aa339e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 29ms userId=2 planId=1
2026-12-02T00:48:20.698-03:00  INFO 437791 --- [           main] [c0c699e1-22ad-490c-bc38-90e1a2c47dda] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 29ms userId=3 planId=1
2026-12-02T00:48:20.713-03:00  INFO 437791 --- [           main] [] c.l.f.t.service.ImportDraftExpiryJob     : Deleted 2 import drafts untouched for 30 days
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#draftIsOwner` - exit 0

```
2026-12-02T00:48:48.114-03:00  INFO 438293 --- [           main] [1784fa54-30ce-408a-9212-6c1a7459137a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 29ms userId=2 planId=1
2026-12-02T00:48:48.164-03:00  WARN 438293 --- [           main] [4f73de0b-b8c1-4323-92ed-dd5b99a97f02] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:48:48.168-03:00  WARN 438293 --- [           main] [4f73de0b-b8c1-4323-92ed-dd5b99a97f02] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:48:48.168-03:00  WARN 438293 --- [           main] [4f73de0b-b8c1-4323-92ed-dd5b99a97f02] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:48:48.198-03:00  INFO 438293 --- [           main] [4f73de0b-b8c1-4323-92ed-dd5b99a97f02] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 52ms userId=2 planId=1
2026-12-02T00:48:48.242-03:00  INFO 438293 --- [           main] [cd197af4-fb6f-413d-8add-242d495cf73c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 42ms userId=2 planId=1
2026-12-02T00:48:48.278-03:00  INFO 438293 --- [           main] [df64e364-0041-424b-a105-cb8e2b621df1] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 33ms userId=2 planId=1
2026-12-02T00:48:48.317-03:00  INFO 438293 --- [           main] [34321ccf-8724-4468-aff5-eb79125a756b] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 36ms userId=2 planId=1
2026-12-02T00:48:48.343-03:00  INFO 438293 --- [           main] [a7336a17-03b4-4b58-ac30-54096e485757] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 25ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#failedCommitKee` - exit 0

```
2026-12-02T00:49:15.507-03:00  INFO 438789 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:49:15.546-03:00  INFO 438789 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.275 seconds (process running for 11.739)
2026-12-02T00:49:16.434-03:00  INFO 438789 --- [           main] [32e834b9-5f7b-49aa-b8ea-8ebf2797587d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 358ms userId=1 planId=1
2026-12-02T00:49:16.530-03:00  WARN 438789 --- [           main] [f591d1b2-7e2f-43da-9a59-ee0aa9fb53fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T00:49:16.534-03:00  WARN 438789 --- [           main] [f591d1b2-7e2f-43da-9a59-ee0aa9fb53fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T00:49:16.535-03:00  WARN 438789 --- [           main] [f591d1b2-7e2f-43da-9a59-ee0aa9fb53fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T00:49:16.612-03:00  INFO 438789 --- [           main] [f591d1b2-7e2f-43da-9a59-ee0aa9fb53fe] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 103ms userId=1 planId=1
2026-12-02T00:49:16.675-03:00  INFO 438789 --- [           main] [f6e2c840-5e59-45da-81ed-0dd359ff2be6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 422 58ms userId=1 planId=1
2026-12-02T00:49:16.732-03:00  INFO 438789 --- [           main] [1fcb70af-b472-42ff-bdb8-03144fec5d42] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 23ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#concurrentCommi` - exit 0

```
2026-12-02T00:49:42.907-03:00  INFO 439264 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:49:43.041-03:00  INFO 439264 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:49:43.041-03:00  INFO 439264 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:49:43.042-03:00  INFO 439264 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:49:43.091-03:00  INFO 439264 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.288 seconds (process running for 11.666)
2026-12-02T00:49:44.077-03:00  INFO 439264 --- [           main] [5f6d366a-062f-4c44-9724-59a71a6e9153] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 481ms userId=1 planId=1
2026-12-02T00:49:44.204-03:00  INFO 439264 --- [           main] [a5c29b17-7f86-4b36-a900-2a6e164dc0d5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 108ms userId=2 planId=1
2026-12-02T00:49:44.463-03:00  INFO 439264 --- [pool-3-thread-1] [4dd9c01b-fbaa-40c7-b0c9-c569db7605a5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 253ms userId=1 planId=1
2026-12-02T00:49:44.525-03:00  INFO 439264 --- [pool-3-thread-2] [0a0467af-56be-435f-a8ff-713113aa7591] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 314ms userId=2 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#formerMemberCan` - exit 0

```
2026-12-02T00:50:12.062-03:00  INFO 439759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T00:50:12.063-03:00  INFO 439759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T00:50:12.065-03:00  INFO 439759 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T00:50:12.228-03:00  INFO 439759 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:50:12.228-03:00  INFO 439759 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:50:12.229-03:00  INFO 439759 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:50:12.270-03:00  INFO 439759 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.508 seconds (process running for 11.977)
2026-12-02T00:50:13.131-03:00  INFO 439759 --- [           main] [97c4127d-4a52-49f1-afb2-e6b13b9691b7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 366ms userId=2 planId=1
2026-12-02T00:50:13.170-03:00  INFO 439759 --- [           main] [09c084c5-ae46-47d0-8516-e3e21da79d30] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 404 16ms userId=2 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoredRowsAreNo` - exit 0

```
2026-12-02T00:50:41.233-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T00:50:41.233-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T00:50:41.234-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:50:41.234-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:50:41.234-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T00:50:41.235-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-02T00:50:41.235-03:00  WARN 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T00:50:41.297-03:00  INFO 440261 --- [           main] [d84a6514-1d78-4939-bc8b-c22b2f08aa97] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 101ms userId=1 planId=1
2026-12-02T00:50:41.321-03:00  INFO 440261 --- [           main] [9f2eb91c-b53c-482d-bda3-876629bdc3ee] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 21ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#viewerIsRefused' ` - exit 0

```
2026-12-02T00:51:08.162-03:00  INFO 440776 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T00:51:08.162-03:00  INFO 440776 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T00:51:08.163-03:00  INFO 440776 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T00:51:08.209-03:00  INFO 440776 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.327 seconds (process running for 11.698)
2026-12-02T00:51:09.046-03:00  INFO 440776 --- [           main] [1577127e-fa17-4ab8-a215-d584ca68712a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 347ms userId=1 planId=1
2026-12-02T00:51:09.131-03:00  INFO 440776 --- [           main] [f031871b-0037-4f7c-bc4d-4d7e13d7d8a5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 79ms userId=1 planId=1
2026-12-02T00:51:09.177-03:00  INFO 440776 --- [           main] [452d39d1-3cf6-4053-9532-3a074c90e65a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 403 31ms userId=2 planId=1
2026-12-02T00:51:09.216-03:00  INFO 440776 --- [           main] [181ce7fb-9501-49ee-907c-3657117e1582] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 403 10ms userId=2 planId=1
2026-12-02T00:51:09.225-03:00  INFO 440776 --- [           main] [31744778-0e6b-4bd2-849b-72d53cad9136] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 403 7ms userId=2 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#actionRules' -Ds` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='TransactionLinkTest#linkAndUnlink' ` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportBatchTest#undoOnce' -Dsurefir` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='ImportDraftRowTest#neutralKindClear` - exit 0

```
(no output)
```
