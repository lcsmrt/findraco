# import-review proofs

**HEAD**: 02dd0417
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

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > replaces a custom range with the This month preset (PNAV-03 AC 1) 255ms
stdout | src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05)
Creating Table Instance...

 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > keeps the period when all filters are cleared (PNAV-02 AC 4) 116ms
 ✓ |unit| src/features/transactions/TransactionsPage.test.tsx > TransactionsPage period navigator (PNAV-01, PNAV-02) > ignores the pre-feature from and to params and opens on the current month (PNAV-05) 30ms

 Test Files  6 passed (6)
      Tests  79 passed (79)
   Start at  08:14:41
   Duration  13.77s (transform 766ms, setup 634ms, collect 5.95s, tests 11.29s, environment 2.88s, prepare 307ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#uploadOpensDraft` - exit 0

```
2026-12-02T08:15:15.937-03:00  INFO 496109 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:15:15.939-03:00  INFO 496109 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:15:15.940-03:00  INFO 496109 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:15:15.942-03:00  INFO 496109 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:15:16.079-03:00  INFO 496109 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:15:16.080-03:00  INFO 496109 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:15:16.081-03:00  INFO 496109 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:15:16.119-03:00  INFO 496109 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.148 seconds (process running for 11.517)
2026-12-02T08:15:16.990-03:00  INFO 496109 --- [           main] [82599b75-0904-4673-9569-75a3c3046ae1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 400ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#newRowIsProposed` - exit 0

```
2026-12-02T08:15:43.503-03:00  INFO 496604 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:15:43.505-03:00  INFO 496604 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:15:43.506-03:00  INFO 496604 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:15:43.507-03:00  INFO 496604 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:15:43.633-03:00  INFO 496604 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:15:43.634-03:00  INFO 496604 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:15:43.635-03:00  INFO 496604 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:15:43.669-03:00  INFO 496604 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.101 seconds (process running for 11.52)
2026-12-02T08:15:44.557-03:00  INFO 496604 --- [           main] [e1f5db04-9366-494d-a7a9-92e1171fc25e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 398ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#storedOrRepeated` - exit 0

```
2026-12-02T08:16:10.681-03:00  INFO 497099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:16:10.683-03:00  INFO 497099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:16:10.684-03:00  INFO 497099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:16:10.686-03:00  INFO 497099 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:16:10.811-03:00  INFO 497099 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:16:10.811-03:00  INFO 497099 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:16:10.813-03:00  INFO 497099 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-02T08:16:10.847-03:00  INFO 497099 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.085 seconds (process running for 11.435)
2026-12-02T08:16:11.693-03:00  INFO 497099 --- [           main] [6a1ecf38-94d2-467c-b1f7-7ae97d43007c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 349ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#rowChangesAr` - exit 0

```
2026-12-02T08:16:39.343-03:00  INFO 497590 --- [           main] [16929732-97f8-4755-99a0-6ba355f834e5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 380ms userId=1 planId=1
2026-12-02T08:16:39.401-03:00  INFO 497590 --- [           main] [34d2ee2e-7332-4490-ac24-c2b123f61c78] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 42ms userId=1 planId=1
2026-12-02T08:16:39.426-03:00  WARN 497590 --- [           main] [96367317-f4f9-4a16-89e2-249552873af1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:16:39.430-03:00  WARN 497590 --- [           main] [96367317-f4f9-4a16-89e2-249552873af1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:16:39.431-03:00  WARN 497590 --- [           main] [96367317-f4f9-4a16-89e2-249552873af1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:16:39.511-03:00  INFO 497590 --- [           main] [96367317-f4f9-4a16-89e2-249552873af1] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 105ms userId=1 planId=1
2026-12-02T08:16:39.546-03:00  INFO 497590 --- [           main] [0f6ef2ed-7ebd-43e2-9b75-fa134e2a308d] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 33ms userId=1 planId=1
2026-12-02T08:16:39.631-03:00  INFO 497590 --- [           main] [c6a28a3e-c25f-44d1-a5b6-90edb676fdfb] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 29ms userId=1 planId=1
2026-12-02T08:16:39.671-03:00  INFO 497590 --- [           main] [27b405bb-408c-40c7-9c7b-280b1e42fe9a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 28ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitCreatesCh` - exit 0

```
2026-12-02T08:17:06.860-03:00  INFO 498090 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:17:06.894-03:00  INFO 498090 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 9.921 seconds (process running for 11.414)
2026-12-02T08:17:07.777-03:00  INFO 498090 --- [           main] [22f23a39-bfa7-40b8-acdd-9beba91e9577] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 379ms userId=1 planId=1
2026-12-02T08:17:07.813-03:00  WARN 498090 --- [           main] [b3cdb678-3f10-48c9-a70b-a29defb76087] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:17:07.817-03:00  WARN 498090 --- [           main] [b3cdb678-3f10-48c9-a70b-a29defb76087] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:17:07.817-03:00  WARN 498090 --- [           main] [b3cdb678-3f10-48c9-a70b-a29defb76087] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:17:07.925-03:00  INFO 498090 --- [           main] [b3cdb678-3f10-48c9-a70b-a29defb76087] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 133ms userId=1 planId=1
2026-12-02T08:17:07.964-03:00  INFO 498090 --- [           main] [b7252549-11a8-42af-898a-9824d16b5109] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 36ms userId=1 planId=1
2026-12-02T08:17:08.030-03:00  INFO 498090 --- [           main] [2c9ed047-c051-4d5d-bb2f-f797ca3becae] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 64ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitAnswersCo` - exit 0

```
2026-12-02T08:17:35.098-03:00  INFO 498582 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:17:35.142-03:00  INFO 498582 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.005 seconds (process running for 11.325)
2026-12-02T08:17:35.969-03:00  INFO 498582 --- [           main] [7842ec2e-d754-4b1d-8cf3-cd0691da630c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 341ms userId=1 planId=1
2026-12-02T08:17:36.005-03:00  WARN 498582 --- [           main] [2db16000-8cc9-41bf-8fe0-30a1cc2f1649] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:17:36.008-03:00  WARN 498582 --- [           main] [2db16000-8cc9-41bf-8fe0-30a1cc2f1649] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:17:36.009-03:00  WARN 498582 --- [           main] [2db16000-8cc9-41bf-8fe0-30a1cc2f1649] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:17:36.086-03:00  INFO 498582 --- [           main] [2db16000-8cc9-41bf-8fe0-30a1cc2f1649] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 102ms userId=1 planId=1
2026-12-02T08:17:36.157-03:00  INFO 498582 --- [           main] [98b9856d-884f-44a5-8c41-ea4d55bf279c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 68ms userId=1 planId=1
2026-12-02T08:17:36.299-03:00  INFO 498582 --- [           main] [252dc5f2-854b-4adf-92e9-865e5b1210e8] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 98ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#invalidFileOpens` - exit 0

```
2026-12-02T08:18:02.969-03:00  INFO 499074 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:18:02.970-03:00  INFO 499074 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:18:02.972-03:00  INFO 499074 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:18:03.105-03:00  INFO 499074 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:18:03.105-03:00  INFO 499074 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:18:03.107-03:00  INFO 499074 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:18:03.151-03:00  INFO 499074 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 10.086 seconds (process running for 11.459)
2026-12-02T08:18:03.917-03:00  INFO 499074 --- [           main] [f5bb83da-29ec-42ef-b468-8578ba8e5c99] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 422 234ms userId=1 planId=1
2026-12-02T08:18:04.055-03:00  INFO 499074 --- [           main] [528416ba-7087-49ac-b002-51cacf220451] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#matchingTransacti` - exit 0

```
2026-12-02T08:18:30.715-03:00  INFO 499557 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:18:30.716-03:00  INFO 499557 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:18:30.718-03:00  INFO 499557 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:18:30.862-03:00  INFO 499557 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:18:30.862-03:00  INFO 499557 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:18:30.864-03:00  INFO 499557 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:18:30.900-03:00  INFO 499557 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.248 seconds (process running for 11.716)
2026-12-02T08:18:31.752-03:00  INFO 499557 --- [           main] [90ac0235-50c6-40ef-ba65-185d2cb6d11c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 328ms userId=1 planId=1
2026-12-02T08:18:31.880-03:00  INFO 499557 --- [           main] [2119970c-bed1-42b9-93f4-a35c72afa957] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 38ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#closestCandidateI` - exit 0

```
2026-12-02T08:18:58.963-03:00  INFO 500039 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:18:58.964-03:00  INFO 500039 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:18:58.965-03:00  INFO 500039 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:18:59.101-03:00  INFO 500039 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:18:59.101-03:00  INFO 500039 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:18:59.103-03:00  INFO 500039 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:18:59.142-03:00  INFO 500039 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.016 seconds (process running for 11.483)
2026-12-02T08:18:59.871-03:00  INFO 500039 --- [           main] [d7edfe17-17a6-4487-8d6f-68bc41c89b30] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 212ms userId=1 planId=1
2026-12-02T08:18:59.994-03:00  INFO 500039 --- [           main] [50846b4d-5b6e-45cd-bc98-93fd4e8babeb] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 115ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportLinkIT#oneTargetPerRevie` - exit 0

```
2026-12-02T08:19:27.089-03:00  INFO 500519 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:19:27.091-03:00  INFO 500519 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:19:27.092-03:00  INFO 500519 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:19:27.094-03:00  INFO 500519 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:19:27.218-03:00  INFO 500519 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:19:27.218-03:00  INFO 500519 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:19:27.220-03:00  INFO 500519 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:19:27.253-03:00  INFO 500519 --- [           main] [] c.lcs.findraco.transaction.ImportLinkIT  : Started ImportLinkIT in 10.284 seconds (process running for 11.729)
2026-12-02T08:19:28.120-03:00  INFO 500519 --- [           main] [9a8b7cd1-6657-4c3a-a87a-1b65f41eb724] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 365ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkKeepsTransa` - exit 0

```
2026-12-02T08:19:54.614-03:00  INFO 500997 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:19:54.616-03:00  INFO 500997 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:19:54.774-03:00  INFO 500997 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:19:54.774-03:00  INFO 500997 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:19:54.776-03:00  INFO 500997 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:19:54.812-03:00  INFO 500997 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.17 seconds (process running for 11.609)
2026-12-02T08:19:55.653-03:00  INFO 500997 --- [           main] [e993d4ce-de49-4c19-a840-feeccbcca537] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 312ms userId=1 planId=1
2026-12-02T08:19:55.764-03:00  INFO 500997 --- [           main] [ae42649a-7cac-4e3b-8ad4-a35eb83006cd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 99ms userId=1 planId=1
2026-12-02T08:19:55.821-03:00  INFO 500997 --- [           main] [8a25035d-7159-4fa3-96f5-87bd96806aa3] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 32ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#linkConfirmsFor` - exit 0

```
2026-12-02T08:20:23.629-03:00  WARN 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-02T08:20:23.630-03:00  WARN 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-02T08:20:23.630-03:00  WARN 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:20:23.631-03:00  WARN 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T08:20:23.631-03:00  WARN 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-02T08:20:23.799-03:00  INFO 501484 --- [           main] [d1036812-e0ba-4f6b-900c-ea996366103a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 300ms userId=1 planId=1
2026-12-02T08:20:23.981-03:00  INFO 501484 --- [           main] [378133e1-cdce-4730-9c6a-bebe36463e15] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 112ms userId=1 planId=1
2026-12-02T08:20:24.076-03:00  INFO 501484 --- [           main] [8ddca196-b093-4e73-8e47-a772084a81bd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 93ms userId=1 planId=1
2026-12-02T08:20:24.120-03:00  INFO 501484 --- [           main] [1bcb287d-8e1d-4d8a-ad1c-8ae7fbd40795] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#switchedLinkImp` - exit 0

```
2026-12-02T08:20:51.385-03:00  INFO 501959 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:20:51.386-03:00  INFO 501959 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:20:51.422-03:00  INFO 501959 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.228 seconds (process running for 11.585)
2026-12-02T08:20:52.264-03:00  INFO 501959 --- [           main] [52760e52-e28f-4e5d-b3df-1f3df1a86b90] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 325ms userId=1 planId=1
2026-12-02T08:20:52.351-03:00  WARN 501959 --- [           main] [588a05a6-3a97-45a8-9d3d-e10c31edb6df] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:20:52.355-03:00  WARN 501959 --- [           main] [588a05a6-3a97-45a8-9d3d-e10c31edb6df] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:20:52.355-03:00  WARN 501959 --- [           main] [588a05a6-3a97-45a8-9d3d-e10c31edb6df] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:20:52.431-03:00  INFO 501959 --- [           main] [588a05a6-3a97-45a8-9d3d-e10c31edb6df] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 99ms userId=1 planId=1
2026-12-02T08:20:52.506-03:00  INFO 501959 --- [           main] [8f37dd58-dc78-4805-994b-02215654bc93] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 72ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#goneTargetImpor` - exit 0

```
2026-12-02T08:21:20.460-03:00  INFO 502445 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:21:20.503-03:00  INFO 502445 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.184 seconds (process running for 11.66)
2026-12-02T08:21:21.417-03:00  INFO 502445 --- [           main] [d623d876-03e6-4177-b622-7c88acf902dc] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 360ms userId=1 planId=1
2026-12-02T08:21:21.470-03:00  INFO 502445 --- [           main] [f979765a-c43e-4366-9921-2da53550729d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 38ms userId=2 planId=1
2026-12-02T08:21:21.630-03:00  INFO 502445 --- [           main] [e734857e-93d0-47bf-bd30-6c90e426045a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 94ms userId=1 planId=1
2026-12-02T08:21:21.714-03:00  INFO 502445 --- [           main] [56ecd29c-7f56-474a-a717-e0e217312508] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 55ms userId=2 planId=1
2026-12-02T08:21:21.854-03:00  INFO 502445 --- [           main] [799915f2-ad80-4ccc-8897-ac4c708e90fd] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 35ms userId=1 planId=1
2026-12-02T08:21:21.873-03:00  INFO 502445 --- [           main] [b31f73a9-6d50-4542-8067-dd122118167f] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-02T08:21:21.907-03:00  INFO 502445 --- [           main] [928d9644-b051-4e0e-819e-c7c81ad828a1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 31ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#knownTextS` - exit 0

```
2026-12-02T08:21:49.363-03:00  INFO 502925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:21:49.364-03:00  INFO 502925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:21:49.366-03:00  INFO 502925 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:21:49.522-03:00  INFO 502925 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:21:49.522-03:00  INFO 502925 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:21:49.524-03:00  INFO 502925 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:21:49.562-03:00  INFO 502925 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.717 seconds (process running for 12.203)
2026-12-02T08:21:50.380-03:00  INFO 502925 --- [           main] [309b2c76-0732-433e-a0d4-cae41fb5d1da] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 252ms userId=1 planId=1
2026-12-02T08:21:50.557-03:00  INFO 502925 --- [           main] [2699680d-a2f2-4421-bffc-6dc458109bc0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 169ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#unknownTex` - exit 0

```
2026-12-02T08:22:17.423-03:00  INFO 503407 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:22:17.425-03:00  INFO 503407 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:22:17.426-03:00  INFO 503407 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:22:17.428-03:00  INFO 503407 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:22:17.569-03:00  INFO 503407 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:22:17.569-03:00  INFO 503407 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:22:17.570-03:00  INFO 503407 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:22:17.607-03:00  INFO 503407 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.203 seconds (process running for 11.565)
2026-12-02T08:22:18.497-03:00  INFO 503407 --- [           main] [3af3e9fd-d1cd-4a93-b7cd-29c452c39d74] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 356ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#goneCatego` - exit 0

```
2026-12-02T08:22:46.300-03:00  INFO 503885 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:22:46.302-03:00  INFO 503885 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:22:46.303-03:00  INFO 503885 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:22:46.305-03:00  INFO 503885 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:22:46.446-03:00  INFO 503885 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:22:46.446-03:00  INFO 503885 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:22:46.448-03:00  INFO 503885 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:22:46.484-03:00  INFO 503885 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.745 seconds (process running for 12.275)
2026-12-02T08:22:47.470-03:00  INFO 503885 --- [           main] [80e89208-c9a9-4820-b946-9213cf43ab05] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 382ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportSuggestionsIT#neutralRow` - exit 0

```
2026-12-02T08:23:14.183-03:00  INFO 504353 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources capabilities, notification: true
2026-12-02T08:23:14.185-03:00  INFO 504353 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:23:14.186-03:00  INFO 504353 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:23:14.188-03:00  INFO 504353 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:23:14.331-03:00  INFO 504353 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:23:14.331-03:00  INFO 504353 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:23:14.333-03:00  INFO 504353 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:23:14.380-03:00  INFO 504353 --- [           main] [] c.l.f.transaction.ImportSuggestionsIT    : Started ImportSuggestionsIT in 10.281 seconds (process running for 11.684)
2026-12-02T08:23:15.321-03:00  INFO 504353 --- [           main] [f9da6dcd-26bf-4006-8106-c1bbfce0e3f9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 359ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#changedSugge` - exit 0

```
2026-12-02T08:23:42.491-03:00  INFO 504837 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 9.986 seconds (process running for 11.454)
2026-12-02T08:23:43.403-03:00  INFO 504837 --- [           main] [0a92611c-78f5-4bee-bfd3-02e1baf6fdb1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 395ms userId=1 planId=1
2026-12-02T08:23:43.495-03:00  WARN 504837 --- [           main] [854dab79-7024-4a63-9032-77dc3076783f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:23:43.499-03:00  WARN 504837 --- [           main] [854dab79-7024-4a63-9032-77dc3076783f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:23:43.499-03:00  WARN 504837 --- [           main] [854dab79-7024-4a63-9032-77dc3076783f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:23:43.567-03:00  INFO 504837 --- [           main] [854dab79-7024-4a63-9032-77dc3076783f] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 94ms userId=1 planId=1
2026-12-02T08:23:43.603-03:00  INFO 504837 --- [           main] [545d6727-4195-4fa8-b0da-0c655ddb1ae2] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 34ms userId=1 planId=1
2026-12-02T08:23:43.642-03:00  INFO 504837 --- [           main] [628aa8db-8e02-41ee-b278-049ab5f5f00f] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 37ms userId=1 planId=1
2026-12-02T08:23:43.674-03:00  INFO 504837 --- [           main] [1ba352d4-bfeb-447e-8dbf-872c3e4f39f4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 30ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#pastImportsAreLis` - exit 0

```
2026-12-02T08:24:10.428-03:00  INFO 505298 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:24:10.429-03:00  INFO 505298 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:24:10.430-03:00  INFO 505298 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:24:10.465-03:00  INFO 505298 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.135 seconds (process running for 11.615)
2026-12-02T08:24:11.305-03:00  INFO 505298 --- [           main] [dcd9dec4-01ab-4bd9-aaf4-2b5ffb704de0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 360ms userId=1 planId=1
2026-12-02T08:24:11.385-03:00  INFO 505298 --- [           main] [5712de99-b9e7-4125-b11a-c14bd622abb9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 74ms userId=1 planId=1
2026-12-02T08:24:11.464-03:00  INFO 505298 --- [           main] [bca1b1c6-30d3-4a70-ac9c-52859c5c13c6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 73ms userId=2 planId=1
2026-12-02T08:24:11.545-03:00  INFO 505298 --- [           main] [6aa8b5d9-c988-41d0-a5f4-bb32d7174854] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 78ms userId=2 planId=1
2026-12-02T08:24:11.590-03:00  INFO 505298 --- [           main] [669ab3d9-f247-4fab-a06d-fcfe1561b026] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoTrashesCreate` - exit 0

```
2026-12-02T08:24:38.629-03:00  INFO 505776 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:24:38.630-03:00  INFO 505776 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:24:38.631-03:00  INFO 505776 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:24:38.668-03:00  INFO 505776 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.209 seconds (process running for 11.664)
2026-12-02T08:24:39.544-03:00  INFO 505776 --- [           main] [4992c2c0-e50e-4582-ba76-109d9a301b30] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 352ms userId=1 planId=1
2026-12-02T08:24:39.648-03:00  INFO 505776 --- [           main] [6225a0c3-bcd6-4db4-b602-0983362daf70] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 97ms userId=1 planId=1
2026-12-02T08:24:39.786-03:00  INFO 505776 --- [           main] [7f785faf-08e8-468d-bfb0-728799244b3c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 49ms userId=1 planId=1
2026-12-02T08:24:39.901-03:00  INFO 505776 --- [           main] [0ca6f5db-ddf2-431f-a8cb-177d56f9c653] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 79ms userId=1 planId=1
2026-12-02T08:24:39.936-03:00  INFO 505776 --- [           main] [7fe96e08-20b3-4c3d-b3d9-72a2e1e83302] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/trash 200 33ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoRevertsLinks'` - exit 0

```
2026-12-02T08:25:07.662-03:00  WARN 506282 --- [           main] [a8115f53-7469-4f79-b6d9-80b2ad8053be] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T08:25:07.662-03:00  WARN 506282 --- [           main] [a8115f53-7469-4f79-b6d9-80b2ad8053be] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:25:07.662-03:00  WARN 506282 --- [           main] [a8115f53-7469-4f79-b6d9-80b2ad8053be] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-02T08:25:07.836-03:00  INFO 506282 --- [           main] [a8115f53-7469-4f79-b6d9-80b2ad8053be] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 300ms userId=1 planId=1
2026-12-02T08:25:07.967-03:00  INFO 506282 --- [           main] [11d26571-6d97-4cf8-9d4d-1a6f592170c5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 115ms userId=1 planId=1
2026-12-02T08:25:08.074-03:00  INFO 506282 --- [           main] [d448242b-863b-41a5-bd56-2e5437feb6ed] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 106ms userId=1 planId=1
2026-12-02T08:25:08.104-03:00  INFO 506282 --- [           main] [822ff44d-dd25-46ee-a0e1-168109461132] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
2026-12-02T08:25:08.167-03:00  INFO 506282 --- [           main] [a79c3dbe-deef-4c62-bc89-8def646243ec] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 36ms userId=1 planId=1
2026-12-02T08:25:08.185-03:00  INFO 506282 --- [           main] [e8571921-9567-4001-9725-fb5329974fb8] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoKeepsLaterEdi` - exit 0

```
2026-12-02T08:25:36.266-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:25:36.266-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:25:36.267-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:25:36.267-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-02T08:25:36.267-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T08:25:36.268-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-02T08:25:36.268-03:00  WARN 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T08:25:36.317-03:00  INFO 506759 --- [           main] [ca7def19-121a-4b85-81b2-dad74a62eaca] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 83ms userId=1 planId=1
2026-12-02T08:25:36.349-03:00  INFO 506759 --- [           main] [277961d0-9f66-4f62-9946-7e5e6ad9bc49] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 29ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#secondUndoIsRefus` - exit 0

```
2026-12-02T08:26:03.027-03:00  INFO 507233 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:26:03.027-03:00  INFO 507233 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:26:03.028-03:00  INFO 507233 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:26:03.066-03:00  INFO 507233 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.33 seconds (process running for 11.731)
2026-12-02T08:26:03.927-03:00  INFO 507233 --- [           main] [3d4849f8-6147-4ed1-a57a-07b272461598] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 376ms userId=1 planId=1
2026-12-02T08:26:04.023-03:00  INFO 507233 --- [           main] [b7b423ef-a640-4f6d-a0dc-a9e5a4991cf3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 90ms userId=1 planId=1
2026-12-02T08:26:04.071-03:00  INFO 507233 --- [           main] [a558dbfa-1253-40ed-919b-234de0b3ff96] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 40ms userId=1 planId=1
2026-12-02T08:26:04.095-03:00  INFO 507233 --- [           main] [6da7ccc5-d253-48bf-a412-eda204d3da00] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 21ms userId=1 planId=1
2026-12-02T08:26:04.246-03:00  INFO 507233 --- [           main] [0d11d3d0-0254-479f-92c0-8ed11c79478f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports 200 55ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#discardDelet` - exit 0

```
2026-12-02T08:26:30.162-03:00  INFO 507708 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:26:30.288-03:00  INFO 507708 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:26:30.288-03:00  INFO 507708 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:26:30.289-03:00  INFO 507708 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:26:30.330-03:00  INFO 507708 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 9.781 seconds (process running for 11.065)
2026-12-02T08:26:31.172-03:00  INFO 507708 --- [           main] [d0fa8696-ce5a-4813-a6fb-8c7135e96d18] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 369ms userId=1 planId=1
2026-12-02T08:26:31.239-03:00  INFO 507708 --- [           main] [b50c2aec-8d75-4a37-ac58-bf80c05c1d7d] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 53ms userId=1 planId=1
2026-12-02T08:26:31.265-03:00  INFO 507708 --- [           main] [1f650c27-64e1-4521-be3f-8b5a9a1f318c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 23ms userId=1 planId=1
2026-12-02T08:26:31.397-03:00  INFO 507708 --- [           main] [21609b3f-1059-4be3-8bf7-9b0076d6d34b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftIT#secondUploadIsRe` - exit 0

```
2026-12-02T08:26:57.406-03:00  INFO 508174 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:26:57.408-03:00  INFO 508174 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:26:57.536-03:00  INFO 508174 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:26:57.537-03:00  INFO 508174 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:26:57.538-03:00  INFO 508174 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:26:57.579-03:00  INFO 508174 --- [           main] [] c.l.findraco.transaction.ImportDraftIT   : Started ImportDraftIT in 9.973 seconds (process running for 11.332)
2026-12-02T08:26:58.466-03:00  INFO 508174 --- [           main] [cbf40525-08c6-4984-9fc5-a02116a90db9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 397ms userId=1 planId=1
2026-12-02T08:26:58.497-03:00  INFO 508174 --- [           main] [49e00676-9b63-4c3d-b785-8bae41f6ab79] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 409 23ms userId=1 planId=1
2026-12-02T08:26:58.574-03:00  INFO 508174 --- [           main] [02885603-475d-4480-8a63-2359ce0b725e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 45ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#commitDeletesDr` - exit 0

```
2026-12-02T08:27:25.385-03:00  INFO 508646 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:27:25.387-03:00  INFO 508646 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:27:25.547-03:00  INFO 508646 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:27:25.547-03:00  INFO 508646 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:27:25.549-03:00  INFO 508646 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:27:25.588-03:00  INFO 508646 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.483 seconds (process running for 11.865)
2026-12-02T08:27:26.478-03:00  INFO 508646 --- [           main] [2b6bcbfc-4629-469a-a807-31965d7010b0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 381ms userId=1 planId=1
2026-12-02T08:27:26.578-03:00  INFO 508646 --- [           main] [3c7d29d7-df35-4a82-bf85-7b73784f4474] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 88ms userId=1 planId=1
2026-12-02T08:27:26.605-03:00  INFO 508646 --- [           main] [02695813-da4b-4acc-bb74-633e0901611a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 24ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftExpiryIT#oldDraftsE` - exit 0

```
2026-12-02T08:27:53.799-03:00  INFO 509129 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:27:53.933-03:00  INFO 509129 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:27:53.934-03:00  INFO 509129 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:27:53.935-03:00  INFO 509129 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:27:53.973-03:00  INFO 509129 --- [           main] [] c.l.f.transaction.ImportDraftExpiryIT    : Started ImportDraftExpiryIT in 10.887 seconds (process running for 12.238)
2026-12-02T08:27:54.882-03:00  INFO 509129 --- [           main] [5e3b1261-ddd2-4258-87c3-166b5a454882] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 358ms userId=1 planId=1
2026-12-02T08:27:54.926-03:00  INFO 509129 --- [           main] [9ffe3b5f-66d2-4770-8863-7a13622f8d9a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 37ms userId=2 planId=1
2026-12-02T08:27:54.961-03:00  INFO 509129 --- [           main] [3a1e10b1-7c3b-4b14-a433-0bcb17cae735] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 33ms userId=3 planId=1
2026-12-02T08:27:54.977-03:00  INFO 509129 --- [           main] [] c.l.f.t.service.ImportDraftExpiryJob     : Deleted 2 import drafts untouched for 30 days
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportDraftEditIT#draftIsOwner` - exit 0

```
2026-12-02T08:28:22.269-03:00  INFO 509598 --- [           main] [6e5dec40-33d7-4b51-98ff-04f573a68230] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 404 50ms userId=2 planId=1
2026-12-02T08:28:22.322-03:00  WARN 509598 --- [           main] [ebc8ce03-356a-414d-8017-92a5169f3817] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:28:22.325-03:00  WARN 509598 --- [           main] [ebc8ce03-356a-414d-8017-92a5169f3817] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:28:22.326-03:00  WARN 509598 --- [           main] [ebc8ce03-356a-414d-8017-92a5169f3817] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:28:22.354-03:00  INFO 509598 --- [           main] [ebc8ce03-356a-414d-8017-92a5169f3817] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 52ms userId=2 planId=1
2026-12-02T08:28:22.388-03:00  INFO 509598 --- [           main] [05d83dd9-0bd8-45d5-8ee6-08d68e7ccd6f] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 31ms userId=2 planId=1
2026-12-02T08:28:22.411-03:00  INFO 509598 --- [           main] [86174c57-c59c-4e9c-a31d-548a17c57fed] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 404 21ms userId=2 planId=1
2026-12-02T08:28:22.439-03:00  INFO 509598 --- [           main] [36a028ec-a3f7-42e0-a974-dd37f991eda3] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/imports/draft 204 25ms userId=2 planId=1
2026-12-02T08:28:22.464-03:00  INFO 509598 --- [           main] [ed983cbe-871a-4779-b030-d0a33da8374e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 23ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#failedCommitKee` - exit 0

```
2026-12-02T08:28:49.496-03:00  INFO 510072 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:28:49.544-03:00  INFO 510072 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.308 seconds (process running for 11.657)
2026-12-02T08:28:50.415-03:00  INFO 510072 --- [           main] [f2f61da9-4f1e-40c2-b368-7b1a7159f51a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 358ms userId=1 planId=1
2026-12-02T08:28:50.503-03:00  WARN 510072 --- [           main] [734db681-ddc0-428b-b427-1c7e46a1538f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:28:50.506-03:00  WARN 510072 --- [           main] [734db681-ddc0-428b-b427-1c7e46a1538f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:28:50.507-03:00  WARN 510072 --- [           main] [734db681-ddc0-428b-b427-1c7e46a1538f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:28:50.587-03:00  INFO 510072 --- [           main] [734db681-ddc0-428b-b427-1c7e46a1538f] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 200 103ms userId=1 planId=1
2026-12-02T08:28:50.646-03:00  INFO 510072 --- [           main] [11bb4c3e-10c3-4849-922b-f5c073d26164] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 422 54ms userId=1 planId=1
2026-12-02T08:28:50.726-03:00  INFO 510072 --- [           main] [b2742a25-8a24-4773-8bbb-673402df62d9] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 24ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#concurrentCommi` - exit 0

```
2026-12-02T08:29:17.706-03:00  INFO 510538 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:29:17.850-03:00  INFO 510538 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:29:17.850-03:00  INFO 510538 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:29:17.851-03:00  INFO 510538 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:29:17.890-03:00  INFO 510538 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.749 seconds (process running for 12.096)
2026-12-02T08:29:18.838-03:00  INFO 510538 --- [           main] [3e2e1a6b-a5ac-42ef-bff9-8bdef27f8715] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 457ms userId=1 planId=1
2026-12-02T08:29:18.946-03:00  INFO 510538 --- [           main] [edb15001-2195-4ef9-a2e9-2a99ce383984] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 93ms userId=2 planId=1
2026-12-02T08:29:19.215-03:00  INFO 510538 --- [pool-3-thread-2] [10217c37-dcb6-416c-9d04-cb04f32bea7b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 264ms userId=2 planId=1
2026-12-02T08:29:19.289-03:00  INFO 510538 --- [pool-3-thread-1] [dab02765-b5b5-4d97-8b5f-3488e9731c2b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 338ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportCommitIT#formerMemberCan` - exit 0

```
2026-12-02T08:29:45.800-03:00  INFO 511016 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable resources templates capabilities, notification: true
2026-12-02T08:29:45.801-03:00  INFO 511016 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable prompts capabilities, notification: true
2026-12-02T08:29:45.803-03:00  INFO 511016 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-02T08:29:45.942-03:00  INFO 511016 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:29:45.943-03:00  INFO 511016 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:29:45.944-03:00  INFO 511016 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:29:45.979-03:00  INFO 511016 --- [           main] [] c.l.findraco.transaction.ImportCommitIT  : Started ImportCommitIT in 10.29 seconds (process running for 11.649)
2026-12-02T08:29:46.908-03:00  INFO 511016 --- [           main] [52308bf1-04a4-4bb4-b7e0-38f6be833a7d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 389ms userId=2 planId=1
2026-12-02T08:29:46.940-03:00  INFO 511016 --- [           main] [3174c14d-4039-4f18-97a9-693882385889] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 404 16ms userId=2 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoredRowsAreNo` - exit 0

```
2026-12-02T08:30:15.600-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-02T08:30:15.600-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-02T08:30:15.600-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-02T08:30:15.601-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-02T08:30:15.601-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-02T08:30:15.601-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-02T08:30:15.602-03:00  WARN 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-02T08:30:15.642-03:00  INFO 511480 --- [           main] [cca5c659-5057-41eb-9486-0645df6698cb] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/{id} 200 72ms userId=1 planId=1
2026-12-02T08:30:15.665-03:00  INFO 511480 --- [           main] [fb79b463-f4dc-4c21-82e1-94670f8c1fec] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 409 20ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#viewerIsRefused' ` - exit 0

```
2026-12-02T08:30:41.900-03:00  INFO 511950 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:30:41.900-03:00  INFO 511950 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:30:41.902-03:00  INFO 511950 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:30:41.936-03:00  INFO 511950 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 9.949 seconds (process running for 11.292)
2026-12-02T08:30:42.789-03:00  INFO 511950 --- [           main] [cb97d05a-9f7c-4ae1-b969-27c374ff037e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 366ms userId=1 planId=1
2026-12-02T08:30:42.893-03:00  INFO 511950 --- [           main] [8c84c89c-8969-4594-8c9e-23244d44b40c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 97ms userId=1 planId=1
2026-12-02T08:30:42.921-03:00  INFO 511950 --- [           main] [1ab3ead4-0c2a-44dc-9117-1114dec3072e] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 403 19ms userId=2 planId=1
2026-12-02T08:30:42.962-03:00  INFO 511950 --- [           main] [2d49c67e-8c2f-4d5a-a667-09df8eebccae] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 403 10ms userId=2 planId=1
2026-12-02T08:30:42.972-03:00  INFO 511950 --- [           main] [69484a85-f0d7-4084-a39c-5be29169f7ca] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 403 8ms userId=2 planId=1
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
2026-12-02T08:31:25.669-03:00  INFO 513373 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:31:25.670-03:00  INFO 513373 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:31:25.712-03:00  INFO 513373 --- [           main] [] c.l.f.transaction.ImportDraftEditIT      : Started ImportDraftEditIT in 10.293 seconds (process running for 11.627)
2026-12-02T08:31:26.667-03:00  INFO 513373 --- [           main] [b1b0e9f5-577c-4fa0-9ef3-ccd7a09d45c3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 381ms userId=1 planId=1
2026-12-02T08:31:26.761-03:00  WARN 513373 --- [           main] [0b2a929b-aba3-4f19-8cae-c61c3df438fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#com.lcs.findraco.transaction.request.ChangeImportRowRequest(ImportAction, String, Long, TransactionKind, List, Long)
2026-12-02T08:31:26.764-03:00  WARN 513373 --- [           main] [0b2a929b-aba3-4f19-8cae-c61c3df438fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: people
2026-12-02T08:31:26.765-03:00  WARN 513373 --- [           main] [0b2a929b-aba3-4f19-8cae-c61c3df438fe] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: ChangeImportRowRequest#people()
2026-12-02T08:31:26.827-03:00  INFO 513373 --- [           main] [0b2a929b-aba3-4f19-8cae-c61c3df438fe] c.l.f.shared.web.RequestLogFilter        : PATCH /api/findraco/plan/{planId}/imports/draft/rows/{rowId} 422 86ms userId=1 planId=1
2026-12-02T08:31:26.889-03:00  INFO 513373 --- [           main] [60888211-0b03-4c60-83ff-c9f17011620c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/imports/draft 200 27ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#undoneRowsCanBeIm` - exit 0

```
2026-12-02T08:31:53.275-03:00  INFO 513848 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-02T08:31:53.276-03:00  INFO 513848 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:31:53.278-03:00  INFO 513848 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-02T08:31:53.334-03:00  INFO 513848 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.272 seconds (process running for 11.65)
2026-12-02T08:31:54.341-03:00  INFO 513848 --- [           main] [c897fab6-6905-44cb-b2ff-2f00bdfd1e51] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 399ms userId=1 planId=1
2026-12-02T08:31:54.445-03:00  INFO 513848 --- [           main] [37cb2092-729e-4050-be0a-0ca90e04f0fe] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 97ms userId=1 planId=1
2026-12-02T08:31:54.499-03:00  INFO 513848 --- [           main] [e15fb55d-1477-44ad-859a-1f580d7f52f6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 48ms userId=1 planId=1
2026-12-02T08:31:54.546-03:00  INFO 513848 --- [           main] [e9f2ba8e-3924-4193-a202-009ca65c38db] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 44ms userId=1 planId=1
2026-12-02T08:31:54.663-03:00  INFO 513848 --- [           main] [07bb6cf9-7c43-4642-bd2e-e6f54d1eecd8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 45ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='ImportUndoIT#restoreIsRefusedW` - exit 0

```
2026-12-02T08:32:21.729-03:00  INFO 514319 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-02T08:32:21.730-03:00  INFO 514319 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-02T08:32:21.766-03:00  INFO 514319 --- [           main] [] c.lcs.findraco.transaction.ImportUndoIT  : Started ImportUndoIT in 10.586 seconds (process running for 12.042)
2026-12-02T08:32:22.629-03:00  INFO 514319 --- [           main] [694318f6-1306-4c4f-a2a9-5a71979d9bc9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 372ms userId=1 planId=1
2026-12-02T08:32:22.722-03:00  INFO 514319 --- [           main] [50ac8809-fffd-4341-8c9d-6c64a6cb063b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 87ms userId=1 planId=1
2026-12-02T08:32:22.769-03:00  INFO 514319 --- [           main] [e0b8b8e4-bce3-4b2f-bb13-5563d7e75ec2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/{batchId}/undo 200 40ms userId=1 planId=1
2026-12-02T08:32:22.814-03:00  INFO 514319 --- [           main] [d77fa6a5-06ef-497a-9e2a-71fb3f256af8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft 201 41ms userId=1 planId=1
2026-12-02T08:32:22.859-03:00  INFO 514319 --- [           main] [e0532be4-183f-482c-8fce-c308ac512701] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/imports/draft/commit 200 43ms userId=1 planId=1
2026-12-02T08:32:22.892-03:00  INFO 514319 --- [           main] [83cc7559-7db7-4a78-9dd1-4b7df6f5d42a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/trash/{deletionId}/restore 409 30ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
