# import-review proofs

**HEAD**: 4b3c6d33
**Tree**: clean
**Shell**: /bin/sh
**Result**: 60 pass, 0 fail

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
| C59 | `run unit / ✓ ImportPage > replaces the draft when the member discards it` | pass |
| C51 | `run unit / ✓ ImportPage > undoes a past import after confirmation` | pass |
| C52 | `run unit / ✓ TransactionsPage > import opens the import page` | pass |
| C53 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#linkTargetOf` | pass |
| C54 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoneRowsCanBeIm` | pass |
| C55 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoreIsRefusedW` | pass |
| C56 | `run unit / ✓ importRowForm > sends no contact for a row with a kind, so the server never gets a contact on a c` | pass |
| C57 | `run unit / ✓ useUndoImport > refreshes the list when the batch was already undone` | pass |
| C58 | `run unit / ✓ counts in texts > counts the rows of an import result one by one` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |

## Output

`Run unit` - exit 0

```
Creating Table Instance...

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > replaces a custom range with the This month preset (PNAV-03 AC 1) 266ms
stdout | src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05)
Creating Table Instance...

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > keeps the period when all filters are cleared (PNAV-02 AC 4) 120ms
 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05) 30ms

 Test Files  6 passed (6)
      Tests  79 passed (79)
   Start at  08:39:10
   Duration  13.75s (transform 753ms, setup 617ms, collect 5.88s, tests 11.31s, environment 3.01s, prepare 313ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#uploadOpensDraft` - exit 0

```
2026-12-02T08:39:45.055-03:00  INFO 520654 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:39:45.057-03:00  INFO 520654 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:39:45.058-03:00  INFO 520654 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:39:45.059-03:00  INFO 520654 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:39:45.219-03:00  INFO 520654 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:39:45.220-03:00  INFO 520654 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:39:45.221-03:00  INFO 520654 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:39:45.261-03:00  INFO 520654 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.094 seconds (process running for 11.523)
2026-12-02T08:39:46.133-03:00  INFO 520654 --- [           main] [3a0639d1-8cb3-4799-95b8-82d29cc31c03] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 377ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#newRowIsProposed` - exit 0

```
2026-12-02T08:40:12.998-03:00  INFO 521152 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:40:13.000-03:00  INFO 521152 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:40:13.001-03:00  INFO 521152 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:40:13.003-03:00  INFO 521152 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:40:13.131-03:00  INFO 521152 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:40:13.131-03:00  INFO 521152 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:40:13.132-03:00  INFO 521152 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:40:13.168-03:00  INFO 521152 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.071 seconds (process running for 11.435)
2026-12-02T08:40:14.040-03:00  INFO 521152 --- [           main] [a2f1f53b-6aa8-42dc-bdfb-adb52dfb252a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 374ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#storedOrRepeated` - exit 0

```
2026-12-02T08:40:40.275-03:00  INFO 521630 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:40:40.277-03:00  INFO 521630 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:40:40.278-03:00  INFO 521630 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:40:40.280-03:00  INFO 521630 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:40:40.405-03:00  INFO 521630 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:40:40.405-03:00  INFO 521630 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:40:40.406-03:00  INFO 521630 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:40:40.441-03:00  INFO 521630 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 9.964 seconds (process running for 11.324)
2026-12-02T08:40:41.295-03:00  INFO 521630 --- [           main] [8de82736-0de3-43af-9133-5fb7e85b3eb0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 347ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAr` - exit 0

```
2026-12-02T08:41:09.279-03:00  INFO 522120 --- [           main] [14f05be7-c6db-4010-b6bc-6fa3a6fab1b7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 392ms userId=1 planId=1
2026-12-02T08:41:09.347-03:00  INFO 522120 --- [           main] [265d00d9-21fb-44d3-acda-5fc4b7715354] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 53ms userId=1 planId=1
2026-12-02T08:41:09.372-03:00  WARN 522120 --- [           main] [cf8f36f1-df97-4f80-9376-18a2b7fc46cd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:41:09.377-03:00  WARN 522120 --- [           main] [cf8f36f1-df97-4f80-9376-18a2b7fc46cd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:41:09.377-03:00  WARN 522120 --- [           main] [cf8f36f1-df97-4f80-9376-18a2b7fc46cd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:41:09.465-03:00  INFO 522120 --- [           main] [cf8f36f1-df97-4f80-9376-18a2b7fc46cd] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 114ms userId=1 planId=1
2026-12-02T08:41:09.499-03:00  INFO 522120 --- [           main] [db830a36-80d0-4a74-88b4-b79d54fa4da8] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 32ms userId=1 planId=1
2026-12-02T08:41:09.568-03:00  INFO 522120 --- [           main] [be8ac180-b7df-4168-94cb-e5adb2aa298b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 22ms userId=1 planId=1
2026-12-02T08:41:09.599-03:00  INFO 522120 --- [           main] [83313b2a-2733-4b7b-b1d2-526e056c5cdd] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 22ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitCreatesCh` - exit 0

```
2026-12-02T08:41:36.873-03:00  INFO 522603 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:41:36.908-03:00  INFO 522603 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.058 seconds (process running for 11.523)
2026-12-02T08:41:37.765-03:00  INFO 522603 --- [           main] [a8a4a894-b4e1-44ff-b7db-0aedad7d1e73] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 347ms userId=1 planId=1
2026-12-02T08:41:37.802-03:00  WARN 522603 --- [           main] [3606822f-a640-4fad-9218-d5608fbc0703] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:41:37.806-03:00  WARN 522603 --- [           main] [3606822f-a640-4fad-9218-d5608fbc0703] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:41:37.806-03:00  WARN 522603 --- [           main] [3606822f-a640-4fad-9218-d5608fbc0703] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:41:37.898-03:00  INFO 522603 --- [           main] [3606822f-a640-4fad-9218-d5608fbc0703] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 116ms userId=1 planId=1
2026-12-02T08:41:37.932-03:00  INFO 522603 --- [           main] [932749bf-1b43-4cef-8812-64f8969ca841] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 32ms userId=1 planId=1
2026-12-02T08:41:37.991-03:00  INFO 522603 --- [           main] [940f53e7-7345-4b9f-b9d7-9af0b1ed0340] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 57ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitAnswersCo` - exit 0

```
2026-12-02T08:42:05.712-03:00  INFO 523079 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:42:05.757-03:00  INFO 523079 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.595 seconds (process running for 11.97)
2026-12-02T08:42:06.660-03:00  INFO 523079 --- [           main] [69483286-5461-438a-8a3f-8ef1fa56a96b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 361ms userId=1 planId=1
2026-12-02T08:42:06.693-03:00  WARN 523079 --- [           main] [2cf586e0-ed19-4543-a946-6f9b94072888] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:42:06.697-03:00  WARN 523079 --- [           main] [2cf586e0-ed19-4543-a946-6f9b94072888] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:42:06.698-03:00  WARN 523079 --- [           main] [2cf586e0-ed19-4543-a946-6f9b94072888] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:42:06.765-03:00  INFO 523079 --- [           main] [2cf586e0-ed19-4543-a946-6f9b94072888] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 92ms userId=1 planId=1
2026-12-02T08:42:06.840-03:00  INFO 523079 --- [           main] [60c26db1-2fa3-49f7-8423-49acd0c57760] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 72ms userId=1 planId=1
2026-12-02T08:42:06.956-03:00  INFO 523079 --- [           main] [2c944395-4d23-4411-b4a5-bfc225ec50b9] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 85ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#invalidFileOpens` - exit 0

```
2026-12-02T08:42:34.348-03:00  INFO 523561 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:42:34.349-03:00  INFO 523561 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:42:34.351-03:00  INFO 523561 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:42:34.488-03:00  INFO 523561 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:42:34.488-03:00  INFO 523561 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:42:34.489-03:00  INFO 523561 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:42:34.524-03:00  INFO 523561 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.294 seconds (process running for 11.799)
2026-12-02T08:42:35.272-03:00  INFO 523561 --- [           main] [05c1c1b5-b80c-4d2a-8bfc-6c8499dbe1d8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 422 240ms userId=1 planId=1
2026-12-02T08:42:35.441-03:00  INFO 523561 --- [           main] [c95231a9-d403-4c1a-817e-c5b8ddfbee3f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 54ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#matchingTransacti` - exit 0

```
2026-12-02T08:43:02.098-03:00  INFO 524048 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:43:02.099-03:00  INFO 524048 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:43:02.101-03:00  INFO 524048 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:43:02.258-03:00  INFO 524048 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:43:02.259-03:00  INFO 524048 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:43:02.260-03:00  INFO 524048 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:43:02.297-03:00  INFO 524048 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.081 seconds (process running for 11.42)
2026-12-02T08:43:03.105-03:00  INFO 524048 --- [           main] [5ef8c012-3ea8-444a-a6d6-606b778ca155] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 308ms userId=1 planId=1
2026-12-02T08:43:03.197-03:00  INFO 524048 --- [           main] [e599b6be-47a5-454c-9ab3-a1f2823e8490] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 33ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#closestCandidateI` - exit 0

```
2026-12-02T08:43:29.394-03:00  INFO 524520 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:43:29.395-03:00  INFO 524520 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:43:29.397-03:00  INFO 524520 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:43:29.533-03:00  INFO 524520 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:43:29.534-03:00  INFO 524520 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:43:29.535-03:00  INFO 524520 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:43:29.573-03:00  INFO 524520 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.108 seconds (process running for 11.479)
2026-12-02T08:43:30.385-03:00  INFO 524520 --- [           main] [1587f1a1-6528-4e28-a10a-f603b511ac3e] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 244ms userId=1 planId=1
2026-12-02T08:43:30.533-03:00  INFO 524520 --- [           main] [819796f5-c626-4ca9-a193-4c5b363e1a67] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 140ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#oneTargetPerRevie` - exit 0

```
2026-12-02T08:43:57.550-03:00  INFO 525015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:43:57.552-03:00  INFO 525015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:43:57.553-03:00  INFO 525015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:43:57.554-03:00  INFO 525015 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:43:57.679-03:00  INFO 525015 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:43:57.680-03:00  INFO 525015 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:43:57.681-03:00  INFO 525015 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:43:57.716-03:00  INFO 525015 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 9.925 seconds (process running for 11.344)
2026-12-02T08:43:58.565-03:00  INFO 525015 --- [           main] [fac51e54-0cf6-49d0-b431-c9c309c139de] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 335ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkKeepsTransa` - exit 0

```
2026-12-02T08:44:25.836-03:00  INFO 525475 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:44:25.838-03:00  INFO 525475 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:44:25.967-03:00  INFO 525475 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:44:25.967-03:00  INFO 525475 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:44:25.969-03:00  INFO 525475 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:44:26.004-03:00  INFO 525475 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.28 seconds (process running for 11.651)
2026-12-02T08:44:26.847-03:00  INFO 525475 --- [           main] [94ff6995-1f64-4800-a3c4-884bfde3e58b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 316ms userId=1 planId=1
2026-12-02T08:44:26.943-03:00  INFO 525475 --- [           main] [4e564f98-a238-4cb2-bc60-0efa300c605e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 85ms userId=1 planId=1
2026-12-02T08:44:26.999-03:00  INFO 525475 --- [           main] [42211759-6d28-4ce0-b31b-92021305d723] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 31ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkConfirmsFor` - exit 0

```
2026-12-02T08:44:55.546-03:00  WARN 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T08:44:55.547-03:00  WARN 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T08:44:55.547-03:00  WARN 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T08:44:55.548-03:00  WARN 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-02T08:44:55.548-03:00  WARN 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:44:55.717-03:00  INFO 525943 --- [           main] [73bf74f3-22bd-42b0-b4d6-4b9c2294f375] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 303ms userId=1 planId=1
2026-12-02T08:44:55.919-03:00  INFO 525943 --- [           main] [725aaa0e-f412-4e7f-84c7-14c4fe43e333] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 117ms userId=1 planId=1
2026-12-02T08:44:56.013-03:00  INFO 525943 --- [           main] [2d237e2b-0377-4157-817c-4b655faeaf72] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 91ms userId=1 planId=1
2026-12-02T08:44:56.058-03:00  INFO 525943 --- [           main] [cb7e2915-e460-4fd9-b44c-cf000a7458d0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#switchedLinkImp` - exit 0

```
2026-12-02T08:45:22.968-03:00  INFO 526413 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:45:22.969-03:00  INFO 526413 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:45:23.007-03:00  INFO 526413 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 9.985 seconds (process running for 11.291)
2026-12-02T08:45:23.821-03:00  INFO 526413 --- [           main] [e1a5f4e5-54cd-413c-946b-e80869013b6f] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 309ms userId=1 planId=1
2026-12-02T08:45:23.923-03:00  WARN 526413 --- [           main] [0a308197-8654-4010-8bd2-e36df3bd042b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:45:23.926-03:00  WARN 526413 --- [           main] [0a308197-8654-4010-8bd2-e36df3bd042b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:45:23.927-03:00  WARN 526413 --- [           main] [0a308197-8654-4010-8bd2-e36df3bd042b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:45:23.994-03:00  INFO 526413 --- [           main] [0a308197-8654-4010-8bd2-e36df3bd042b] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 92ms userId=1 planId=1
2026-12-02T08:45:24.067-03:00  INFO 526413 --- [           main] [a533bec4-7ebb-47f3-8731-10454b5dcfde] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 71ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#goneTargetImpor` - exit 0

```
2026-12-02T08:45:51.013-03:00  INFO 526885 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:45:51.052-03:00  INFO 526885 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.267 seconds (process running for 11.66)
2026-12-02T08:45:51.855-03:00  INFO 526885 --- [           main] [b2b80930-352b-4274-a378-fe98dfc7aebd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 290ms userId=1 planId=1
2026-12-02T08:45:51.900-03:00  INFO 526885 --- [           main] [9129e247-6556-40ae-a591-01b8e6d64df3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 31ms userId=2 planId=1
2026-12-02T08:45:52.044-03:00  INFO 526885 --- [           main] [27a42de8-a800-40a8-97a1-a7fd80ba95f7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 91ms userId=1 planId=1
2026-12-02T08:45:52.116-03:00  INFO 526885 --- [           main] [554c74be-ed8e-4243-82de-a76d2ca5e0c5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 45ms userId=2 planId=1
2026-12-02T08:45:52.242-03:00  INFO 526885 --- [           main] [cc557bd9-ea22-4508-be34-8ff9e4d92bb2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 36ms userId=1 planId=1
2026-12-02T08:45:52.267-03:00  INFO 526885 --- [           main] [b88315c1-fce9-4477-8770-1e03b70ab799] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
2026-12-02T08:45:52.310-03:00  INFO 526885 --- [           main] [19dc8375-9f0f-4c5c-9eb2-0d6292788855] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#knownTextS` - exit 0

```
2026-12-02T08:46:18.715-03:00  INFO 527361 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:46:18.716-03:00  INFO 527361 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:46:18.718-03:00  INFO 527361 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:46:18.843-03:00  INFO 527361 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:46:18.844-03:00  INFO 527361 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:46:18.845-03:00  INFO 527361 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:46:18.880-03:00  INFO 527361 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 9.863 seconds (process running for 11.307)
2026-12-02T08:46:19.587-03:00  INFO 527361 --- [           main] [a8119140-8cbf-4183-b6fc-78237284e926] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 195ms userId=1 planId=1
2026-12-02T08:46:19.793-03:00  INFO 527361 --- [           main] [e6c2d89e-5459-44d1-a445-8d9b3d4e0f04] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 198ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#unknownTex` - exit 0

```
2026-12-02T08:46:46.470-03:00  INFO 527831 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:46:46.472-03:00  INFO 527831 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:46:46.473-03:00  INFO 527831 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:46:46.475-03:00  INFO 527831 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:46:46.627-03:00  INFO 527831 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:46:46.628-03:00  INFO 527831 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:46:46.629-03:00  INFO 527831 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:46:46.671-03:00  INFO 527831 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.217 seconds (process running for 11.489)
2026-12-02T08:46:47.564-03:00  INFO 527831 --- [           main] [a5bf40a8-b41a-44bc-9361-d3d5171157c0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 344ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#goneCatego` - exit 0

```
2026-12-02T08:47:14.806-03:00  INFO 528299 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:47:14.808-03:00  INFO 528299 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:47:14.809-03:00  INFO 528299 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:47:14.811-03:00  INFO 528299 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:47:14.945-03:00  INFO 528299 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:47:14.946-03:00  INFO 528299 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:47:14.947-03:00  INFO 528299 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:47:14.984-03:00  INFO 528299 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.384 seconds (process running for 11.734)
2026-12-02T08:47:15.964-03:00  INFO 528299 --- [           main] [76241f0e-528f-404f-9d58-b97923df75d4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 364ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#neutralRow` - exit 0

```
2026-12-02T08:47:42.615-03:00  INFO 528769 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:47:42.617-03:00  INFO 528769 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:47:42.618-03:00  INFO 528769 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:47:42.620-03:00  INFO 528769 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:47:42.756-03:00  INFO 528769 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:47:42.757-03:00  INFO 528769 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:47:42.758-03:00  INFO 528769 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:47:42.798-03:00  INFO 528769 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.177 seconds (process running for 11.541)
2026-12-02T08:47:43.725-03:00  INFO 528769 --- [           main] [554440bd-6965-402e-b576-d3de815cb8bc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 325ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#changedSugge` - exit 0

```
2026-12-02T08:48:11.260-03:00  INFO 529232 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.309 seconds (process running for 11.611)
2026-12-02T08:48:12.217-03:00  INFO 529232 --- [           main] [1a7dea28-c7e8-4745-959f-12956002c3b3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 397ms userId=1 planId=1
2026-12-02T08:48:12.294-03:00  WARN 529232 --- [           main] [857b60a0-de83-414f-aff1-3316f8f90f90] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:48:12.297-03:00  WARN 529232 --- [           main] [857b60a0-de83-414f-aff1-3316f8f90f90] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:48:12.298-03:00  WARN 529232 --- [           main] [857b60a0-de83-414f-aff1-3316f8f90f90] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:48:12.365-03:00  INFO 529232 --- [           main] [857b60a0-de83-414f-aff1-3316f8f90f90] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 89ms userId=1 planId=1
2026-12-02T08:48:12.401-03:00  INFO 529232 --- [           main] [b4db1412-aac3-47ec-ab15-e76db1df34e1] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 34ms userId=1 planId=1
2026-12-02T08:48:12.436-03:00  INFO 529232 --- [           main] [009f35c8-2670-4780-a3b2-b7d816d7afe2] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 33ms userId=1 planId=1
2026-12-02T08:48:12.463-03:00  INFO 529232 --- [           main] [d5ead08a-5af7-47c6-a2f1-83cbcfafa172] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 24ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#pastImportsAreLis` - exit 0

```
2026-12-02T08:48:39.670-03:00  INFO 529703 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:48:39.670-03:00  INFO 529703 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:48:39.671-03:00  INFO 529703 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:48:39.710-03:00  INFO 529703 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.207 seconds (process running for 11.554)
2026-12-02T08:48:40.599-03:00  INFO 529703 --- [           main] [38c3aeb4-7e69-4659-aa44-b2c2f6f937ae] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 390ms userId=1 planId=1
2026-12-02T08:48:40.680-03:00  INFO 529703 --- [           main] [fa8b0bbd-b7be-4ee5-8b57-6ad37f75b209] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 73ms userId=1 planId=1
2026-12-02T08:48:40.756-03:00  INFO 529703 --- [           main] [b41a5371-3cf3-4f4d-8533-e1be17a3e7b2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 70ms userId=2 planId=1
2026-12-02T08:48:40.806-03:00  INFO 529703 --- [           main] [5c393fa7-0406-4be7-b792-d05044bedb69] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 47ms userId=2 planId=1
2026-12-02T08:48:40.844-03:00  INFO 529703 --- [           main] [c492e688-af4e-4a03-942a-c0183a8e2784] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 36ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoTrashesCreate` - exit 0

```
2026-12-02T08:49:08.474-03:00  INFO 530164 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:49:08.474-03:00  INFO 530164 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:49:08.476-03:00  INFO 530164 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:49:08.512-03:00  INFO 530164 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.168 seconds (process running for 11.538)
2026-12-02T08:49:09.400-03:00  INFO 530164 --- [           main] [699e3de9-0832-4365-9571-dd0056939c5c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 394ms userId=1 planId=1
2026-12-02T08:49:09.500-03:00  INFO 530164 --- [           main] [0fda2dc9-cec2-418b-a2cc-4b876301b5af] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 94ms userId=1 planId=1
2026-12-02T08:49:09.632-03:00  INFO 530164 --- [           main] [7ca72049-8e19-407b-9d52-2e7c5b62af2e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 45ms userId=1 planId=1
2026-12-02T08:49:09.761-03:00  INFO 530164 --- [           main] [de133b06-67a1-4bd2-85dd-65edec949d56] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 91ms userId=1 planId=1
2026-12-02T08:49:09.790-03:00  INFO 530164 --- [           main] [631609d2-c3ed-4982-9bd7-9cfda3fbda46] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/trash 200 27ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoRevertsLinks'` - exit 0

```
2026-12-02T08:49:41.031-03:00  WARN 530626 --- [           main] [818d8b59-9bcc-4826-93f7-47848071cfc1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T08:49:41.031-03:00  WARN 530626 --- [           main] [818d8b59-9bcc-4826-93f7-47848071cfc1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:49:41.031-03:00  WARN 530626 --- [           main] [818d8b59-9bcc-4826-93f7-47848071cfc1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-02T08:49:41.183-03:00  INFO 530626 --- [           main] [818d8b59-9bcc-4826-93f7-47848071cfc1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 283ms userId=1 planId=1
2026-12-02T08:49:41.312-03:00  INFO 530626 --- [           main] [9b264313-e58c-402e-9eef-fa5372a272b1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 113ms userId=1 planId=1
2026-12-02T08:49:41.409-03:00  INFO 530626 --- [           main] [9c3d680b-611d-4ef0-8141-9018cec20b0b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 95ms userId=1 planId=1
2026-12-02T08:49:41.437-03:00  INFO 530626 --- [           main] [eb618b1c-bcd9-4c97-b9bd-d89db6ebb999] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-02T08:49:41.520-03:00  INFO 530626 --- [           main] [b1093228-4bb7-44e1-8c97-a354109a5a1e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 42ms userId=1 planId=1
2026-12-02T08:49:41.536-03:00  INFO 530626 --- [           main] [6e59d03f-cffe-44eb-859a-e5da2ffb3617] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoKeepsLaterEdi` - exit 0

```
2026-12-02T08:50:09.219-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-02T08:50:09.219-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-02T08:50:09.220-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:50:09.220-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:50:09.220-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:50:09.221-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:50:09.221-03:00  WARN 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T08:50:09.273-03:00  INFO 531090 --- [           main] [d83d5e4f-50e6-49f0-888a-a00c5e39ee42] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 85ms userId=1 planId=1
2026-12-02T08:50:09.303-03:00  INFO 531090 --- [           main] [3fc843a9-9a37-473a-9e0a-ccd9c07f806f] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 28ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#secondUndoIsRefus` - exit 0

```
2026-12-02T08:50:36.466-03:00  INFO 531553 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:50:36.466-03:00  INFO 531553 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:50:36.467-03:00  INFO 531553 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:50:36.512-03:00  INFO 531553 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.219 seconds (process running for 11.575)
2026-12-02T08:50:37.406-03:00  INFO 531553 --- [           main] [c35326be-0b60-4b10-aaca-fb2ad06a3bfd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 407ms userId=1 planId=1
2026-12-02T08:50:37.506-03:00  INFO 531553 --- [           main] [e7162f2d-97de-4bde-8340-cf2cb1906dd0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 93ms userId=1 planId=1
2026-12-02T08:50:37.557-03:00  INFO 531553 --- [           main] [040ef514-9706-433e-aa31-e2f922b924a6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 43ms userId=1 planId=1
2026-12-02T08:50:37.578-03:00  INFO 531553 --- [           main] [a09bc9d1-593b-46c9-a011-e2f20c9475c0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 20ms userId=1 planId=1
2026-12-02T08:50:37.723-03:00  INFO 531553 --- [           main] [602658b1-bccc-47e7-800f-c8561694cbc1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 46ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#discardDelet` - exit 0

```
2026-12-02T08:51:04.176-03:00  INFO 532032 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:51:04.323-03:00  INFO 532032 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:51:04.324-03:00  INFO 532032 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:51:04.325-03:00  INFO 532032 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:51:04.363-03:00  INFO 532032 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.114 seconds (process running for 11.454)
2026-12-02T08:51:05.239-03:00  INFO 532032 --- [           main] [a0757baa-9c9b-4f0c-a675-b2761660eee4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 367ms userId=1 planId=1
2026-12-02T08:51:05.298-03:00  INFO 532032 --- [           main] [0a8d77da-3a18-4636-b48a-ea3ebd4a6eb0] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 47ms userId=1 planId=1
2026-12-02T08:51:05.327-03:00  INFO 532032 --- [           main] [6ab3e96f-5c29-4635-be54-a0b7cfc04f3c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 26ms userId=1 planId=1
2026-12-02T08:51:05.444-03:00  INFO 532032 --- [           main] [6958a126-e890-4b96-a514-01bcbe96e9a0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#secondUploadIsRe` - exit 0

```
2026-12-02T08:51:32.663-03:00  INFO 532486 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:51:32.665-03:00  INFO 532486 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:51:32.832-03:00  INFO 532486 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:51:32.832-03:00  INFO 532486 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:51:32.833-03:00  INFO 532486 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:51:32.870-03:00  INFO 532486 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.182 seconds (process running for 11.536)
2026-12-02T08:51:33.776-03:00  INFO 532486 --- [           main] [0afa4115-258e-4985-8067-bfa89a06b757] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 390ms userId=1 planId=1
2026-12-02T08:51:33.807-03:00  INFO 532486 --- [           main] [f26f71f7-c1fa-4d23-bf82-c9b1513e5132] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 409 24ms userId=1 planId=1
2026-12-02T08:51:33.879-03:00  INFO 532486 --- [           main] [0d38b3e5-357d-430a-826b-958453612de0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 42ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitDeletesDr` - exit 0

```
2026-12-02T08:52:00.780-03:00  INFO 532951 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:52:00.781-03:00  INFO 532951 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:52:00.930-03:00  INFO 532951 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:52:00.930-03:00  INFO 532951 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:52:00.932-03:00  INFO 532951 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:52:00.971-03:00  INFO 532951 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.202 seconds (process running for 11.543)
2026-12-02T08:52:01.854-03:00  INFO 532951 --- [           main] [d56541c8-96cc-4918-b754-e4b01206767c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 374ms userId=1 planId=1
2026-12-02T08:52:01.954-03:00  INFO 532951 --- [           main] [1e97f19b-dd93-4b2d-8346-2c8279846e61] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 87ms userId=1 planId=1
2026-12-02T08:52:01.983-03:00  INFO 532951 --- [           main] [da08ec6b-1846-4cc8-bcb3-61ae6bf92d51] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 26ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftExpiryIT#oldDraftsE` - exit 0

```
2026-12-02T08:52:29.143-03:00  INFO 533409 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:52:29.279-03:00  INFO 533409 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:52:29.280-03:00  INFO 533409 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:52:29.281-03:00  INFO 533409 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:52:29.318-03:00  INFO 533409 --- [           main] [] c.l.f.transaction.ImportDraftExpiryIT    : Started ImportDraftExpiryIT in 10.425 seconds (process running for 11.765)
2026-12-02T08:52:30.188-03:00  INFO 533409 --- [           main] [c42ba25c-2154-4236-a329-ffd202bb00fc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 374ms userId=1 planId=1
2026-12-02T08:52:30.227-03:00  INFO 533409 --- [           main] [d054e55f-aa7c-490d-bad9-f5841a1b6ef9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 32ms userId=2 planId=1
2026-12-02T08:52:30.260-03:00  INFO 533409 --- [           main] [8b4d8b57-78f9-4a94-8ceb-982efcc9ceeb] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 31ms userId=3 planId=1
2026-12-02T08:52:30.278-03:00  INFO 533409 --- [           main] [] c.l.f.t.service.ImportDraftExpiryJob     : Deleted 2 import drafts untouched for 30 days
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#draftIsOwner` - exit 0

```
2026-12-02T08:52:58.226-03:00  INFO 533886 --- [           main] [9e40c808-5483-4abe-b681-ed81b28dd965] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 35ms userId=2 planId=1
2026-12-02T08:52:58.277-03:00  WARN 533886 --- [           main] [434fcbbd-c51d-43aa-8c98-158922e1e3bc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:52:58.281-03:00  WARN 533886 --- [           main] [434fcbbd-c51d-43aa-8c98-158922e1e3bc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:52:58.281-03:00  WARN 533886 --- [           main] [434fcbbd-c51d-43aa-8c98-158922e1e3bc] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:52:58.307-03:00  INFO 533886 --- [           main] [434fcbbd-c51d-43aa-8c98-158922e1e3bc] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 48ms userId=2 planId=1
2026-12-02T08:52:58.345-03:00  INFO 533886 --- [           main] [b65d92e7-344b-4a19-bdab-19408672d132] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 36ms userId=2 planId=1
2026-12-02T08:52:58.377-03:00  INFO 533886 --- [           main] [4e2046dd-3abb-4a23-978f-f9b07b70dd01] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 29ms userId=2 planId=1
2026-12-02T08:52:58.407-03:00  INFO 533886 --- [           main] [342533e0-0e37-4207-a315-2782895563a1] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 27ms userId=2 planId=1
2026-12-02T08:52:58.433-03:00  INFO 533886 --- [           main] [de767215-ccf0-414e-82f5-fc7ab75acd0d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 24ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#failedCommitKee` - exit 0

```
2026-12-02T08:53:24.832-03:00  INFO 534338 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:53:24.868-03:00  INFO 534338 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 9.937 seconds (process running for 11.222)
2026-12-02T08:53:25.748-03:00  INFO 534338 --- [           main] [9af29d40-c8e1-4f96-b42e-d11ea1f4a198] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 364ms userId=1 planId=1
2026-12-02T08:53:25.837-03:00  WARN 534338 --- [           main] [205647c7-d4a7-459b-b96c-0a3f6efa5cb8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:53:25.840-03:00  WARN 534338 --- [           main] [205647c7-d4a7-459b-b96c-0a3f6efa5cb8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:53:25.841-03:00  WARN 534338 --- [           main] [205647c7-d4a7-459b-b96c-0a3f6efa5cb8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:53:25.920-03:00  INFO 534338 --- [           main] [205647c7-d4a7-459b-b96c-0a3f6efa5cb8] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 104ms userId=1 planId=1
2026-12-02T08:53:25.987-03:00  INFO 534338 --- [           main] [ae0aa2b1-4f54-47c7-b26a-6d69cb7b5656] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 422 62ms userId=1 planId=1
2026-12-02T08:53:26.053-03:00  INFO 534338 --- [           main] [68da02ba-005c-4868-9fac-bafebbbadc90] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 24ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#concurrentCommi` - exit 0

```
2026-12-02T08:53:53.177-03:00  INFO 534800 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:53:53.319-03:00  INFO 534800 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:53:53.319-03:00  INFO 534800 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:53:53.321-03:00  INFO 534800 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:53:53.358-03:00  INFO 534800 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.124 seconds (process running for 11.499)
2026-12-02T08:53:54.328-03:00  INFO 534800 --- [           main] [b8cae73e-54eb-425e-987e-6706d8b814a0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 471ms userId=1 planId=1
2026-12-02T08:53:54.448-03:00  INFO 534800 --- [           main] [b8ab574e-81fa-42fd-b1f4-8f9fe49641e3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 106ms userId=2 planId=1
2026-12-02T08:53:54.705-03:00  INFO 534800 --- [pool-3-thread-2] [1a59198d-0c4c-4556-83cd-c194eaedc45a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 251ms userId=2 planId=1
2026-12-02T08:53:54.762-03:00  INFO 534800 --- [pool-3-thread-1] [799eab4b-ba1e-4ca8-a0a7-d6873f004200] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 309ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#formerMemberCan` - exit 0

```
2026-12-02T08:54:21.937-03:00  INFO 535265 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:54:21.939-03:00  INFO 535265 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:54:21.940-03:00  INFO 535265 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:54:22.074-03:00  INFO 535265 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:54:22.075-03:00  INFO 535265 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:54:22.076-03:00  INFO 535265 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:54:22.113-03:00  INFO 535265 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.305 seconds (process running for 11.596)
2026-12-02T08:54:23.027-03:00  INFO 535265 --- [           main] [1ae0b6ea-343d-44d0-a49a-dbc7c68bebd6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 378ms userId=2 planId=1
2026-12-02T08:54:23.064-03:00  INFO 535265 --- [           main] [af04b9e6-d87a-465d-ae9d-8c6b534c15d9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 404 19ms userId=2 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoredRowsAreNo` - exit 0

```
2026-12-02T08:54:51.798-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:54:51.798-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:54:51.798-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T08:54:51.799-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-02T08:54:51.799-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T08:54:51.799-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-02T08:54:51.800-03:00  WARN 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:54:51.843-03:00  INFO 535728 --- [           main] [35313bed-c793-493f-95a2-c37eb0e4c0ad] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 83ms userId=1 planId=1
2026-12-02T08:54:51.863-03:00  INFO 535728 --- [           main] [71e591e2-9c17-43cb-969f-1b517ef2e54b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 18ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#viewerIsRefused' ` - exit 0

```
2026-12-02T08:55:19.065-03:00  INFO 536190 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:55:19.065-03:00  INFO 536190 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:55:19.066-03:00  INFO 536190 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:55:19.113-03:00  INFO 536190 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.222 seconds (process running for 11.538)
2026-12-02T08:55:19.985-03:00  INFO 536190 --- [           main] [f9f4e02f-86bf-4bbb-93d7-32129fa5fcab] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 362ms userId=1 planId=1
2026-12-02T08:55:20.076-03:00  INFO 536190 --- [           main] [e6fc1a45-b318-4459-a179-24b57dc05714] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 85ms userId=1 planId=1
2026-12-02T08:55:20.098-03:00  INFO 536190 --- [           main] [aa71115b-84cd-4669-9f7b-6ba5bd21f8ed] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 403 16ms userId=2 planId=1
2026-12-02T08:55:20.135-03:00  INFO 536190 --- [           main] [4bf5322d-11f0-47c5-a6a8-0c84a6a4b2c6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 403 9ms userId=2 planId=1
2026-12-02T08:55:20.144-03:00  INFO 536190 --- [           main] [08e05a24-bf0d-4331-a0f3-9a0757f03f94] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 403 7ms userId=2 planId=1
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

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#linkTargetOf` - exit 0

```
2026-12-02T08:56:02.322-03:00  INFO 537571 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:56:02.324-03:00  INFO 537571 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:56:02.361-03:00  INFO 537571 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.227 seconds (process running for 11.631)
2026-12-02T08:56:03.273-03:00  INFO 537571 --- [           main] [6a104e39-71a4-4eca-8002-a77fc5ad7b47] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 353ms userId=1 planId=1
2026-12-02T08:56:03.383-03:00  WARN 537571 --- [           main] [6c91b8ac-8203-4b96-9efd-88e8ececb9f5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:56:03.387-03:00  WARN 537571 --- [           main] [6c91b8ac-8203-4b96-9efd-88e8ececb9f5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:56:03.388-03:00  WARN 537571 --- [           main] [6c91b8ac-8203-4b96-9efd-88e8ececb9f5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:56:03.450-03:00  INFO 537571 --- [           main] [6c91b8ac-8203-4b96-9efd-88e8ececb9f5] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 422 88ms userId=1 planId=1
2026-12-02T08:56:03.511-03:00  INFO 537571 --- [           main] [05ee7628-fb8d-458c-9887-524ad6ac41cf] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 31ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoneRowsCanBeIm` - exit 0

```
2026-12-02T08:56:30.250-03:00  INFO 538038 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:56:30.251-03:00  INFO 538038 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:56:30.252-03:00  INFO 538038 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:56:30.288-03:00  INFO 538038 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.1 seconds (process running for 11.478)
2026-12-02T08:56:31.187-03:00  INFO 538038 --- [           main] [83cee86f-64aa-4dfb-b648-6dd07d62d154] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 399ms userId=1 planId=1
2026-12-02T08:56:31.291-03:00  INFO 538038 --- [           main] [96f70d4f-3d3b-4013-a042-c7c72193aaad] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 96ms userId=1 planId=1
2026-12-02T08:56:31.342-03:00  INFO 538038 --- [           main] [aeef7272-57bb-4a30-b266-6e790154f420] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 45ms userId=1 planId=1
2026-12-02T08:56:31.390-03:00  INFO 538038 --- [           main] [dd76fa1d-032b-482e-989a-6cf26fa730ee] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 46ms userId=1 planId=1
2026-12-02T08:56:31.518-03:00  INFO 538038 --- [           main] [d6027afa-8291-46c5-8b7c-50449ef8d4b8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 58ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoreIsRefusedW` - exit 0

```
2026-12-02T08:56:59.303-03:00  INFO 538498 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:56:59.304-03:00  INFO 538498 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:56:59.340-03:00  INFO 538498 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.108 seconds (process running for 11.763)
2026-12-02T08:57:00.192-03:00  INFO 538498 --- [           main] [b8d3c1d8-e1de-4bb6-82a8-8385247573ad] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 367ms userId=1 planId=1
2026-12-02T08:57:00.297-03:00  INFO 538498 --- [           main] [7defce80-ac14-4bf8-843c-0fd44cc111fc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 98ms userId=1 planId=1
2026-12-02T08:57:00.340-03:00  INFO 538498 --- [           main] [bb3a8851-ad3a-4428-828c-6e5ebcdfb190] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 38ms userId=1 planId=1
2026-12-02T08:57:00.392-03:00  INFO 538498 --- [           main] [c943ceaf-83f5-45e0-8eb2-7303ac8dc3f5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 48ms userId=1 planId=1
2026-12-02T08:57:00.444-03:00  INFO 538498 --- [           main] [9d7b8b05-0225-432f-99c9-2914fe7a3976] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 51ms userId=1 planId=1
2026-12-02T08:57:00.479-03:00  INFO 538498 --- [           main] [78dcdf99-342a-45b6-873a-a7993ed03fae] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/trash/{deletionId}/restore 409 31ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
