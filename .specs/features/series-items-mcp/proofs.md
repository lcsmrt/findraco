# series-items-mcp proofs

**HEAD**: 5f280e07
**Tree**: clean
**Shell**: /bin/sh
**Result**: 38 pass, 1 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#createdSeriesCop` | pass |
| C2 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#topUpCopiesTempl` | pass |
| C3 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisOneEditRepla` | pass |
| C4 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisAndFollowing` | pass |
| C5 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#allEditReplacesE` | pass |
| C6 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#itemsAboveAmount` | pass |
| C7 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='RecurrenceDefinitionTest#itemsMustF` | pass |
| C8 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#confirmBelowItem` | pass |
| C9 | `run unit / ✓ TransactionFormDrawer > shows items when creating a series` | pass |
| C10 | `run unit / ✓ buildDefaultValues > loads the occurrence items on a series edit` | pass |
| C11 | `run unit / ✓ TransactionFormDrawer > shows items when editing a series` | pass |
| C12 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#breakdownCountsO` | pass |
| C13 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#amountBelowItems` | pass |
| C14 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#emptyItemsRemove` | pass |
| C15 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#categoryReassign` | pass |
| C16 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#restoredOccurren` | pass |
| C17 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#installmentsF` | pass |
| C18 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#recurringOpen` | pass |
| C19 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#itemsReachEve` | pass |
| C20 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#answerDescrib` | pass |
| C21 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#unknownNamesC` | pass |
| C22 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#ruleBreakCrea` | pass |
| C23 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#viewerIsRefus` | pass |
| C24 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#createStores` | pass |
| C25 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#itemsWithNeu` | pass |
| C26 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#itemsReplaceTh` | pass |
| C27 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#removeItemsCle` | pass |
| C28 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#omittedItemsAr` | pass |
| C29 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#occurrenceWith` | pass |
| C30 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#thisAndFollowi` | pass |
| C31 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#allChangesEver` | pass |
| C32 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#scopedRuleBrea` | pass |
| C33 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpReadToolsIT#rowsListItems' ` | pass |
| C34 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#descriptionAsk` | pass |
| C35 | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#occurrencesKeepT` | pass |
| C36 | `run unit / ✓ toSeriesEditPayload > keeps the item quantities` | pass |
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | **fail** - src/features/transactions/components/transactionForm.series.test.ts(454,38): error TS2345: Argument  |

## Output

`Run unit` - exit 0

```
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > turns an income into a contact payment 479ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > gives the payment one receiving member whatever split came before, and lets the user choose who 475ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > shows the excess as credit 400ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > keeps what the user ticked when the amount changes afterwards 368ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > loads the allocations of the payment being edited 74ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > offers no contact payment to a contributor 116ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer > shows items when creating a series 260ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer > shows items when editing a series 67ms

 Test Files  7 passed (7)
      Tests  203 passed (203)
   Start at  13:17:30
   Duration  13.81s (transform 695ms, setup 703ms, collect 12.06s, tests 11.09s, environment 3.12s, prepare 321ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#createdSeriesCop` - exit 0

```
2026-12-01T13:18:04.771-03:00  WARN 300501 --- [           main] [af14e726-88ad-4970-bbdb-25f1043ebe97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:18:04.771-03:00  WARN 300501 --- [           main] [af14e726-88ad-4970-bbdb-25f1043ebe97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:18:04.772-03:00  WARN 300501 --- [           main] [af14e726-88ad-4970-bbdb-25f1043ebe97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:18:04.772-03:00  WARN 300501 --- [           main] [af14e726-88ad-4970-bbdb-25f1043ebe97] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:18:04.929-03:00  INFO 300501 --- [           main] [af14e726-88ad-4970-bbdb-25f1043ebe97] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 274ms userId=1 planId=1
2026-12-01T13:18:05.033-03:00  INFO 300501 --- [           main] [bfe46ec8-18fe-4121-bde8-44ac202b3214] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 27ms userId=1 planId=1
2026-12-01T13:18:05.060-03:00  INFO 300501 --- [           main] [a8e353d6-e4e0-49bd-b508-a01bd923caee] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:18:05.076-03:00  INFO 300501 --- [           main] [868e009a-6e78-431f-8081-a317ce578b5f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:18:05.090-03:00  INFO 300501 --- [           main] [4c304746-1627-40e0-b551-083c174d48f9] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#topUpCopiesTempl` - exit 0

```
2026-12-01T13:18:29.969-03:00  WARN 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:18:29.969-03:00  WARN 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:18:29.970-03:00  WARN 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:18:29.970-03:00  WARN 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:18:29.971-03:00  WARN 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:18:30.206-03:00  INFO 300999 --- [           main] [0a273e1c-9698-4b6c-bce7-91ac8df0de2d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 351ms userId=1 planId=1
2026-12-01T13:18:30.377-03:00  INFO 300999 --- [           main] [2eb83763-3460-4da4-bf4d-5c1ca527073f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 24ms userId=1 planId=1
2026-12-01T13:18:30.405-03:00  INFO 300999 --- [           main] [a855f8c3-d239-4125-9544-fecbfe16a5ea] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:18:30.424-03:00  INFO 300999 --- [           main] [c41669b3-27e3-4801-9973-0b79b6794d2f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisOneEditRepla` - exit 0

```
2026-12-01T13:18:54.313-03:00  WARN 301497 --- [           main] [f764ecfb-9162-4355-a0f3-31e93e3f3ec6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:18:54.313-03:00  WARN 301497 --- [           main] [f764ecfb-9162-4355-a0f3-31e93e3f3ec6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:18:54.313-03:00  WARN 301497 --- [           main] [f764ecfb-9162-4355-a0f3-31e93e3f3ec6] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:18:54.505-03:00  INFO 301497 --- [           main] [f764ecfb-9162-4355-a0f3-31e93e3f3ec6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 314ms userId=1 planId=1
2026-12-01T13:18:54.607-03:00  INFO 301497 --- [           main] [423eca76-a497-4db0-a284-01b9aea3f258] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 84ms userId=1 planId=1
2026-12-01T13:18:54.624-03:00  INFO 301497 --- [           main] [53046ae3-9a1c-4dc0-a90e-c876b0afc70d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:18:54.722-03:00  INFO 301497 --- [           main] [484f4d75-efab-4d33-904b-a9fbca98f93f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-01T13:18:54.753-03:00  INFO 301497 --- [           main] [32702e5b-70e4-4cc9-9492-2ebf19bdb94d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-01T13:18:54.769-03:00  INFO 301497 --- [           main] [30c09d36-c99c-4829-ba6e-5510540c5fbd] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisAndFollowing` - exit 0

```
2026-12-01T13:19:19.904-03:00  INFO 301987 --- [           main] [683f246b-f8c0-4efc-81d0-47f8d8f075f0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:19:19.918-03:00  INFO 301987 --- [           main] [71ad62fb-ad1a-4ca5-b6ff-1571cff22c79] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T13:19:19.937-03:00  INFO 301987 --- [           main] [f6b22f6f-1c5c-48b7-9d43-863cfb1f2a91] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:19:19.951-03:00  INFO 301987 --- [           main] [f9e61471-5012-40c7-9fcd-fbef877c43f0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T13:19:19.967-03:00  INFO 301987 --- [           main] [597a37b5-492c-4803-ad9d-8aa89c43e138] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:19:19.985-03:00  INFO 301987 --- [           main] [2def878f-f670-439c-8b05-051d823db7b7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:19:20.012-03:00  INFO 301987 --- [           main] [c9327705-16bb-4226-b295-f60ce240dcd6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 24ms userId=1 planId=1
2026-12-01T13:19:20.070-03:00  INFO 301987 --- [           main] [1e69f1ed-9834-47f2-a994-bc402ff19539] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:19:20.084-03:00  INFO 301987 --- [           main] [275798cc-9f22-4c51-ac60-28558120a476] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#allEditReplacesE` - exit 0

```
2026-12-01T13:19:44.635-03:00  WARN 302489 --- [           main] [f2c97b6f-3ad5-40d0-ab51-c5326dc6e7c8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:19:44.635-03:00  WARN 302489 --- [           main] [f2c97b6f-3ad5-40d0-ab51-c5326dc6e7c8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:19:44.636-03:00  WARN 302489 --- [           main] [f2c97b6f-3ad5-40d0-ab51-c5326dc6e7c8] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:19:44.803-03:00  INFO 302489 --- [           main] [f2c97b6f-3ad5-40d0-ab51-c5326dc6e7c8] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 287ms userId=1 planId=1
2026-12-01T13:19:44.926-03:00  INFO 302489 --- [           main] [deae6e1c-521e-41e0-b8bf-ec49a8ec8bde] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 109ms userId=1 planId=1
2026-12-01T13:19:44.944-03:00  INFO 302489 --- [           main] [db87bb9a-3cc5-4eb3-9710-0de7c54d9d96] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:19:45.010-03:00  INFO 302489 --- [           main] [f3cfab66-4143-4610-94e9-c7d379c79b48] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:19:45.022-03:00  INFO 302489 --- [           main] [faabf8de-808c-4d1c-877c-418066ced21a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 10ms userId=1 planId=1
2026-12-01T13:19:45.034-03:00  INFO 302489 --- [           main] [e565ddd6-d5d3-4d82-8b63-a1cf2bc2f9c6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#itemsAboveAmount` - exit 0

```
2026-12-01T13:20:08.193-03:00  INFO 302988 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:20:08.227-03:00  INFO 302988 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.086 seconds (process running for 10.329)
2026-12-01T13:20:08.812-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:20:08.815-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:20:08.816-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:20:08.816-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:20:08.817-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:20:08.817-03:00  WARN 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:20:08.938-03:00  INFO 302988 --- [           main] [1f7523a0-56b5-405e-971c-f68afaa3a8a1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 422 239ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='RecurrenceDefinitionTest#itemsMustF` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#confirmBelowItem` - exit 0

```
2026-12-01T13:20:36.948-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:20:36.951-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:20:36.952-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:20:36.952-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:20:36.953-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:20:36.953-03:00  WARN 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:20:37.128-03:00  INFO 303724 --- [           main] [fc73ea1a-ed61-4536-84f1-d9c32b3a8656] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 290ms userId=1 planId=1
2026-12-01T13:20:37.183-03:00  INFO 303724 --- [           main] [748fb128-ee44-47c9-bb04-4c45f260cfc6] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/{id}/confirm 422 39ms userId=1 planId=1
2026-12-01T13:20:37.236-03:00  INFO 303724 --- [           main] [c766b26e-2d68-440f-8e14-d2c8166c57cb] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#breakdownCountsO` - exit 0

```
2026-12-01T13:21:01.571-03:00  WARN 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:21:01.571-03:00  WARN 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:21:01.572-03:00  WARN 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:21:01.572-03:00  WARN 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:21:01.572-03:00  WARN 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:21:01.762-03:00  INFO 304232 --- [           main] [169005af-861e-4234-8df0-7711f35f59d5] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 308ms userId=1 planId=1
2026-12-01T13:21:01.898-03:00  INFO 304232 --- [           main] [b753f83d-04e6-47b4-abcf-e1f34f0e9f91] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 81ms userId=1 planId=1
2026-12-01T13:21:01.924-03:00  INFO 304232 --- [           main] [f7a62ccf-a7f6-477d-8cc7-e57160f434ee] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 21ms userId=1 planId=1
2026-12-01T13:21:01.946-03:00  INFO 304232 --- [           main] [c7773e34-ca9e-4a22-b573-7961de57d9c6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 21ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#amountBelowItems` - exit 0

```
2026-12-01T13:21:26.213-03:00  WARN 304734 --- [           main] [bfb19229-6380-4d2c-86c4-457fbbc4c60d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:21:26.213-03:00  WARN 304734 --- [           main] [bfb19229-6380-4d2c-86c4-457fbbc4c60d] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:21:26.412-03:00  INFO 304734 --- [           main] [bfb19229-6380-4d2c-86c4-457fbbc4c60d] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 315ms userId=1 planId=1
2026-12-01T13:21:26.506-03:00  INFO 304734 --- [           main] [e1841533-3e58-4762-b5e0-c380980b573b] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 76ms userId=1 planId=1
2026-12-01T13:21:26.569-03:00  INFO 304734 --- [           main] [866a28be-807d-459a-b289-3785a8239404] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 27ms userId=1 planId=1
2026-12-01T13:21:26.639-03:00  INFO 304734 --- [           main] [71845533-69c8-40f2-b189-344f83b8b10a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
2026-12-01T13:21:26.665-03:00  INFO 304734 --- [           main] [67854829-431a-47bb-a918-85bdeff61860] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:21:26.683-03:00  INFO 304734 --- [           main] [af6c2b05-8868-4545-b4a8-85f55ae6ee3e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:21:26.698-03:00  INFO 304734 --- [           main] [129e48d5-d90b-4014-8fe9-347c56a5d0fc] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#emptyItemsRemove` - exit 0

```
2026-12-01T13:21:51.357-03:00  WARN 305233 --- [           main] [1a808fd7-d3c7-4744-aa4d-c38bad553b1a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:21:51.358-03:00  WARN 305233 --- [           main] [1a808fd7-d3c7-4744-aa4d-c38bad553b1a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:21:51.358-03:00  WARN 305233 --- [           main] [1a808fd7-d3c7-4744-aa4d-c38bad553b1a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:21:51.551-03:00  INFO 305233 --- [           main] [1a808fd7-d3c7-4744-aa4d-c38bad553b1a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 309ms userId=1 planId=1
2026-12-01T13:21:51.665-03:00  INFO 305233 --- [           main] [1a066e54-b9c4-4624-ba5d-cbd555d94817] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 97ms userId=1 planId=1
2026-12-01T13:21:51.687-03:00  INFO 305233 --- [           main] [7c1e8597-3394-43f2-94d2-7073dc0ed55b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-01T13:21:51.768-03:00  INFO 305233 --- [           main] [a1056262-d71b-414d-892b-d7ca3e49275d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:21:51.781-03:00  INFO 305233 --- [           main] [bce34c32-ab57-4474-9c5c-d8df3dbe3b3b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T13:21:51.793-03:00  INFO 305233 --- [           main] [4c8c08d5-3062-403a-b01b-ee8509a8a935] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#categoryReassign` - exit 0

```
2026-12-01T13:22:16.086-03:00  WARN 305744 --- [           main] [9c41381f-511f-4ab3-9426-beff358cea56] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:22:16.087-03:00  WARN 305744 --- [           main] [9c41381f-511f-4ab3-9426-beff358cea56] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:22:16.087-03:00  WARN 305744 --- [           main] [9c41381f-511f-4ab3-9426-beff358cea56] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:22:16.087-03:00  WARN 305744 --- [           main] [9c41381f-511f-4ab3-9426-beff358cea56] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:22:16.340-03:00  INFO 305744 --- [           main] [9c41381f-511f-4ab3-9426-beff358cea56] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 369ms userId=1 planId=1
2026-12-01T13:22:16.424-03:00  INFO 305744 --- [           main] [84debce7-b1e1-4a01-8273-92dad2a68771] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 67ms userId=1 planId=1
2026-12-01T13:22:16.574-03:00  INFO 305744 --- [           main] [03932b23-d777-4ae4-92e2-89b9510cbf50] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 24ms userId=1 planId=1
2026-12-01T13:22:16.641-03:00  INFO 305744 --- [           main] [76575299-ce42-4485-902c-5930efef6841] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 63ms userId=1 planId=1
2026-12-01T13:22:16.666-03:00  INFO 305744 --- [           main] [8e479456-ab11-47ec-b9dd-1e8daa6e1ee8] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 23ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#restoredOccurren` - exit 0

```
2026-12-01T13:22:40.865-03:00  WARN 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:22:40.866-03:00  WARN 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:22:40.866-03:00  WARN 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:22:40.867-03:00  WARN 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:22:40.867-03:00  WARN 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:22:41.037-03:00  INFO 306234 --- [           main] [6ed71c97-7ba1-45f8-b248-f2c85df3a9f2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 288ms userId=1 planId=1
2026-12-01T13:22:41.087-03:00  INFO 306234 --- [           main] [834b9b61-0dd7-451a-b365-3f2a1b504d9b] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 39ms userId=1 planId=1
2026-12-01T13:22:41.145-03:00  INFO 306234 --- [           main] [32745715-2dd5-4829-a678-5795412858f1] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/trash/{deletionId}/restore 200 56ms userId=1 planId=1
2026-12-01T13:22:41.164-03:00  INFO 306234 --- [           main] [76d29a0d-9414-4a44-8548-f2e031dc9d34] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#installmentsF` - exit 0

```
2026-12-01T13:23:04.953-03:00  INFO 306734 --- [           main] [422d6ea1-e84a-4dfb-9210-87ad59bf810f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 6ms userId=- planId=-
2026-12-01T13:23:05.090-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:05.093-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:05.094-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:23:05.094-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:23:05.094-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:23:05.095-03:00  WARN 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:23:05.157-03:00  INFO 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=185
2026-12-01T13:23:05.171-03:00  INFO 306734 --- [           main] [3de0695c-6c8b-4568-a896-e102ca0baf05] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 217ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#recurringOpen` - exit 0

```
2026-12-01T13:23:29.229-03:00  INFO 307228 --- [           main] [c860bd8f-37a3-4f8a-8033-2361385e2461] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:23:29.369-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:29.372-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:29.373-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:23:29.373-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:23:29.373-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:23:29.374-03:00  WARN 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:23:29.452-03:00  INFO 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=205
2026-12-01T13:23:29.466-03:00  INFO 307228 --- [           main] [802b264b-2105-413d-9a7b-ef54a02d0428] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 236ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#itemsReachEve` - exit 0

```
2026-12-01T13:23:53.839-03:00  INFO 307720 --- [           main] [b403bff6-2c85-468b-8d7c-bfb8c5c9cfdf] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:23:54.031-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:23:54.034-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:23:54.034-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:23:54.035-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:54.035-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:23:54.035-03:00  WARN 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:23:54.096-03:00  INFO 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=233
2026-12-01T13:23:54.113-03:00  INFO 307720 --- [           main] [c298b48c-765c-4808-91f2-45c140973fac] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 271ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#answerDescrib` - exit 0

```
2026-12-01T13:24:18.458-03:00  INFO 308212 --- [           main] [f5b3cd5a-262b-445f-9e1b-8b6192c6d37a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:24:18.640-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:24:18.643-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:24:18.644-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:24:18.644-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:24:18.645-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:24:18.645-03:00  WARN 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:24:18.712-03:00  INFO 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=231
2026-12-01T13:24:18.733-03:00  INFO 308212 --- [           main] [f3aa5c43-db1b-426c-a2f5-467365937376] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 271ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#unknownNamesC` - exit 0

```
2026-12-01T13:24:43.089-03:00  INFO 308721 --- [           main] [f90e8678-0e3a-4ccf-8630-3914c5982b03] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:24:43.109-03:00  INFO 308721 --- [           main] [f90e8678-0e3a-4ccf-8630-3914c5982b03] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 141ms userId=- planId=-
2026-12-01T13:24:43.120-03:00  INFO 308721 --- [           main] [6cceec19-1956-46b6-9e01-bb30f6e2d203] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:24:43.298-03:00  INFO 308721 --- [           main] [23df3dc3-d2dc-4c8b-84c6-c99401218a1a] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=158
2026-12-01T13:24:43.315-03:00  INFO 308721 --- [           main] [23df3dc3-d2dc-4c8b-84c6-c99401218a1a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 193ms userId=- planId=-
2026-12-01T13:24:43.394-03:00  INFO 308721 --- [           main] [281ae88c-c3f1-44ed-ab3d-2b8d31185c5f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=31
2026-12-01T13:24:43.395-03:00  INFO 308721 --- [           main] [281ae88c-c3f1-44ed-ab3d-2b8d31185c5f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 36ms userId=- planId=-
2026-12-01T13:24:43.419-03:00  INFO 308721 --- [           main] [0ea469ed-a7d4-4189-83bf-5b50ec5d32c3] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=18
2026-12-01T13:24:43.420-03:00  INFO 308721 --- [           main] [0ea469ed-a7d4-4189-83bf-5b50ec5d32c3] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 23ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#ruleBreakCrea` - exit 0

```
2026-12-01T13:25:07.706-03:00  INFO 309216 --- [           main] [8418649d-ea6a-4d7e-b0c3-d21f73feaff4] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 168ms userId=- planId=-
2026-12-01T13:25:07.774-03:00  INFO 309216 --- [           main] [63b7cbd7-0403-4919-a9ed-5c41b45ae91b] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=13
2026-12-01T13:25:07.775-03:00  INFO 309216 --- [           main] [63b7cbd7-0403-4919-a9ed-5c41b45ae91b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 17ms userId=- planId=-
2026-12-01T13:25:07.788-03:00  INFO 309216 --- [           main] [4b4d9147-d4dd-43d6-8b94-c3485d2fd7db] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=9
2026-12-01T13:25:07.789-03:00  INFO 309216 --- [           main] [4b4d9147-d4dd-43d6-8b94-c3485d2fd7db] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 12ms userId=- planId=-
2026-12-01T13:25:07.799-03:00  INFO 309216 --- [           main] [93610314-e8fe-4ad7-b1ac-6d619e73c574] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=6
2026-12-01T13:25:07.800-03:00  INFO 309216 --- [           main] [93610314-e8fe-4ad7-b1ac-6d619e73c574] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 10ms userId=- planId=-
2026-12-01T13:25:07.827-03:00  INFO 309216 --- [           main] [50ddfdb1-6f12-490a-b14d-96520d3d35f6] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=19
2026-12-01T13:25:07.828-03:00  INFO 309216 --- [           main] [50ddfdb1-6f12-490a-b14d-96520d3d35f6] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 24ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#viewerIsRefus` - exit 0

```
2026-12-01T13:25:32.788-03:00  INFO 309716 --- [           main] [0c2b25be-b483-4575-9d86-0a62c3ffa50d] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:25:32.925-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:25:32.928-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:25:32.929-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:25:32.929-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:25:32.929-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:25:32.930-03:00  WARN 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:25:32.943-03:00  INFO 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=2 plan=1 outcome=error durationMs=135
2026-12-01T13:25:32.957-03:00  INFO 309716 --- [           main] [906c103c-1d64-44d3-86e8-b1121c376d25] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 167ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#createStores` - exit 0

```
2026-12-01T13:25:57.435-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:25:57.435-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:25:57.435-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:25:57.435-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#items()
2026-12-01T13:25:57.436-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#participants()
2026-12-01T13:25:57.436-03:00  WARN 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#allocations()
2026-12-01T13:25:57.480-03:00  INFO 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=ok durationMs=222
2026-12-01T13:25:57.497-03:00  INFO 310203 --- [           main] [1c6c8ae2-9960-4cb6-b9a4-04f0f131acc4] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 259ms userId=- planId=-
2026-12-01T13:25:57.575-03:00  INFO 310203 --- [           main] [033b1944-251b-4bf6-a59f-7f6215df8656] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 45ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#itemsWithNeu` - exit 0

```
2026-12-01T13:26:21.171-03:00  INFO 310700 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:26:21.172-03:00  INFO 310700 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:26:21.173-03:00  INFO 310700 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:26:21.222-03:00  INFO 310700 --- [           main] [] com.lcs.findraco.mcp.McpCaptureToolsIT   : Started McpCaptureToolsIT in 9.564 seconds (process running for 10.83)
2026-12-01T13:26:21.768-03:00  INFO 310700 --- [           main] [7aced8f9-1ea4-4f83-a9f9-a0db4de0ec6e] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:26:21.788-03:00  INFO 310700 --- [           main] [7aced8f9-1ea4-4f83-a9f9-a0db4de0ec6e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 144ms userId=- planId=-
2026-12-01T13:26:21.800-03:00  INFO 310700 --- [           main] [aa4005d9-5e73-40d3-9086-3bf1c8949945] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:26:21.931-03:00  INFO 310700 --- [           main] [4e4d0bf6-cbf9-49e5-862c-26161d59cbfe] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=error durationMs=109
2026-12-01T13:26:21.944-03:00  INFO 310700 --- [           main] [4e4d0bf6-cbf9-49e5-862c-26161d59cbfe] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 141ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#itemsReplaceTh` - exit 0

```
2026-12-01T13:26:46.243-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:26:46.243-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:26:46.243-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:26:46.244-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:26:46.244-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:26:46.244-03:00  WARN 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:26:46.307-03:00  INFO 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=262
2026-12-01T13:26:46.323-03:00  INFO 311204 --- [           main] [63fd1334-61ae-45d9-9c2d-fb827c0c9c46] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 294ms userId=- planId=-
2026-12-01T13:26:46.415-03:00  INFO 311204 --- [           main] [d73fa67d-fdc5-4fef-a1a1-b268ed51e152] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 48ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#removeItemsCle` - exit 0

```
2026-12-01T13:27:10.623-03:00  WARN 311700 --- [           main] [be9da154-df79-4673-bc3f-390ee0ac7410] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:27:10.669-03:00  INFO 311700 --- [           main] [be9da154-df79-4673-bc3f-390ee0ac7410] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=173
2026-12-01T13:27:10.687-03:00  INFO 311700 --- [           main] [be9da154-df79-4673-bc3f-390ee0ac7410] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 206ms userId=- planId=-
2026-12-01T13:27:10.791-03:00  INFO 311700 --- [           main] [a94479c3-1a54-407e-83ba-cc6192c59198] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 45ms userId=1 planId=1
2026-12-01T13:27:10.858-03:00  INFO 311700 --- [           main] [3ccd6d43-fca2-4617-a4b8-586c91b3c58a] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:27:10.858-03:00  INFO 311700 --- [           main] [3ccd6d43-fca2-4617-a4b8-586c91b3c58a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 3ms userId=- planId=-
2026-12-01T13:27:10.861-03:00  INFO 311700 --- [           main] [ee9d3e1a-e0a9-43d8-88b3-3c5f04e70007] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 2ms userId=- planId=-
2026-12-01T13:27:10.879-03:00  INFO 311700 --- [           main] [891c0338-c9de-4c63-a080-df0b502f45ea] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=10
2026-12-01T13:27:10.880-03:00  INFO 311700 --- [           main] [891c0338-c9de-4c63-a080-df0b502f45ea] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 16ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#omittedItemsAr` - exit 0

```
2026-12-01T13:27:35.023-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:27:35.023-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:27:35.023-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:27:35.024-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:27:35.024-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:27:35.024-03:00  WARN 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-01T13:27:35.080-03:00  INFO 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=185
2026-12-01T13:27:35.097-03:00  INFO 312205 --- [           main] [69986e27-a0d5-4b25-a50f-b3661d28c2da] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 217ms userId=- planId=-
2026-12-01T13:27:35.179-03:00  INFO 312205 --- [           main] [e18803a0-5a00-41d4-b3b1-ca14f6f810b2] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 46ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#occurrenceWith` - exit 0

```
2026-12-01T13:27:59.476-03:00  WARN 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:27:59.476-03:00  WARN 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:27:59.477-03:00  WARN 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:27:59.477-03:00  WARN 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:27:59.529-03:00  INFO 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=103
2026-12-01T13:27:59.546-03:00  INFO 312716 --- [           main] [2944748f-419c-4d85-9e32-3d09c33625dd] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 134ms userId=- planId=-
2026-12-01T13:27:59.563-03:00  INFO 312716 --- [           main] [708e4e0b-93af-4446-90b9-217a7dbbbe74] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:27:59.620-03:00  INFO 312716 --- [           main] [79d89e4f-9525-47f9-83c2-31031e803a8f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:27:59.637-03:00  INFO 312716 --- [           main] [9b3996f7-435a-4932-b879-13f4830640e8] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#thisAndFollowi` - exit 0

```
2026-12-01T13:28:23.926-03:00  INFO 313197 --- [           main] [d0e7c9cc-9e47-4d8d-bc62-d609a8900346] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:28:23.946-03:00  INFO 313197 --- [           main] [d0e7c9cc-9e47-4d8d-bc62-d609a8900346] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 54ms userId=- planId=-
2026-12-01T13:28:23.956-03:00  INFO 313197 --- [           main] [6f74b6b4-fb29-4339-ada6-b83756577075] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:28:24.162-03:00  INFO 313197 --- [           main] [84c70f84-3415-4f9b-b56d-fb8f64b390a8] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=167
2026-12-01T13:28:24.179-03:00  INFO 313197 --- [           main] [84c70f84-3415-4f9b-b56d-fb8f64b390a8] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 221ms userId=- planId=-
2026-12-01T13:28:24.259-03:00  INFO 313197 --- [           main] [c5757510-ad2d-4cb0-97ab-575d57ab6fb7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
2026-12-01T13:28:24.277-03:00  INFO 313197 --- [           main] [cf659081-b81b-400b-a74d-0020ebda2a23] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:28:24.292-03:00  INFO 313197 --- [           main] [30c8e6c3-5572-4a5e-8566-db15b54fbaac] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:28:24.307-03:00  INFO 313197 --- [           main] [dc14b7b8-6c5c-4c8d-9e90-257ffe28199b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#allChangesEver` - exit 0

```
2026-12-01T13:28:48.751-03:00  INFO 313686 --- [           main] [2ef0295f-a669-497b-b82b-6ba30316dd9b] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 271ms userId=1 planId=1
2026-12-01T13:28:48.819-03:00  INFO 313686 --- [           main] [fa7e1f7a-8721-4155-975e-4767ae909608] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:28:48.840-03:00  INFO 313686 --- [           main] [fa7e1f7a-8721-4155-975e-4767ae909608] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 56ms userId=- planId=-
2026-12-01T13:28:48.850-03:00  INFO 313686 --- [           main] [a015d610-dcd7-46d0-a7cf-fb028439eb82] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 8ms userId=- planId=-
2026-12-01T13:28:49.077-03:00  INFO 313686 --- [           main] [25c3dafd-288a-4842-a6df-fb060c47f07c] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=205
2026-12-01T13:28:49.092-03:00  INFO 313686 --- [           main] [25c3dafd-288a-4842-a6df-fb060c47f07c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 240ms userId=- planId=-
2026-12-01T13:28:49.113-03:00  INFO 313686 --- [           main] [e175f5d3-38d1-4fe0-99c1-ec5fabf6bd4d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:28:49.198-03:00  INFO 313686 --- [           main] [2c6bd209-f6cf-4958-bf81-903ec56a55f3] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-01T13:28:49.215-03:00  INFO 313686 --- [           main] [e1039c24-2d3d-4161-89a3-5f8447ae68ce] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#scopedRuleBrea` - exit 0

```
2026-12-01T13:29:13.671-03:00  INFO 314174 --- [           main] [fe9d388a-c533-4e8c-8855-0977e514df6e] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:29:13.710-03:00  INFO 314174 --- [           main] [fe9d388a-c533-4e8c-8855-0977e514df6e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 75ms userId=- planId=-
2026-12-01T13:29:13.723-03:00  INFO 314174 --- [           main] [c884b985-8560-4b92-b985-d45acb788046] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 10ms userId=- planId=-
2026-12-01T13:29:13.869-03:00  INFO 314174 --- [           main] [846c43c2-3db3-4ef9-90ec-edb5da9ef9d4] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=127
2026-12-01T13:29:13.885-03:00  INFO 314174 --- [           main] [846c43c2-3db3-4ef9-90ec-edb5da9ef9d4] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 160ms userId=- planId=-
2026-12-01T13:29:13.944-03:00  INFO 314174 --- [           main] [e9913f2d-ccab-4628-baa5-b414f687695a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-01T13:29:13.957-03:00  INFO 314174 --- [           main] [4feaa3c9-fe32-4fde-b7ff-0cd7aabe1c3f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 10ms userId=1 planId=1
2026-12-01T13:29:13.971-03:00  INFO 314174 --- [           main] [4820ce95-3532-4d9c-a5c2-4212e1f10425] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T13:29:13.985-03:00  INFO 314174 --- [           main] [a4038ccc-874c-4d4f-b037-f20a49270fd1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpReadToolsIT#rowsListItems' ` - exit 0

```
2026-12-01T13:29:37.725-03:00  INFO 314661 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:29:37.726-03:00  INFO 314661 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:29:37.727-03:00  INFO 314661 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:29:37.761-03:00  INFO 314661 --- [           main] [] com.lcs.findraco.mcp.McpReadToolsIT      : Started McpReadToolsIT in 9.407 seconds (process running for 10.694)
2026-12-01T13:29:38.328-03:00  INFO 314661 --- [           main] [b0e65607-2a0c-48b9-9797-e4d5f7d2680d] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:29:38.349-03:00  INFO 314661 --- [           main] [b0e65607-2a0c-48b9-9797-e4d5f7d2680d] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 131ms userId=- planId=-
2026-12-01T13:29:38.360-03:00  INFO 314661 --- [           main] [0f8c3a39-299a-4804-8e8a-ea5bf19c7484] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:29:38.566-03:00  INFO 314661 --- [           main] [b408f01f-096b-4565-9b14-373d03dc88d2] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_transactions user=1 plan=1 outcome=ok durationMs=191
2026-12-01T13:29:38.584-03:00  INFO 314661 --- [           main] [b408f01f-096b-4565-9b14-373d03dc88d2] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 223ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#descriptionAsk` - exit 0

```
2026-12-01T13:30:02.468-03:00  INFO 315153 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-01T13:30:02.602-03:00  INFO 315153 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:30:02.602-03:00  INFO 315153 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:30:02.603-03:00  INFO 315153 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:30:02.638-03:00  INFO 315153 --- [           main] [] com.lcs.findraco.mcp.McpUpdateToolIT     : Started McpUpdateToolIT in 9.347 seconds (process running for 10.642)
2026-12-01T13:30:03.156-03:00  INFO 315153 --- [           main] [19cc045d-2bc2-4a49-bc38-98bbe113538a] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:30:03.175-03:00  INFO 315153 --- [           main] [19cc045d-2bc2-4a49-bc38-98bbe113538a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 140ms userId=- planId=-
2026-12-01T13:30:03.185-03:00  INFO 315153 --- [           main] [3572c590-52bd-4b34-8380-72a66b75f801] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 6ms userId=- planId=-
2026-12-01T13:30:03.213-03:00  INFO 315153 --- [           main] [f6fcf942-360e-4ed7-9468-a4774777d31f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 26ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#occurrencesKeepT` - exit 0

```
2026-12-01T13:30:27.282-03:00  INFO 315646 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.292 seconds (process running for 10.64)
2026-12-01T13:30:27.899-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:30:27.903-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:30:27.903-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:30:27.903-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:30:27.904-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:30:27.904-03:00  WARN 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:30:28.124-03:00  INFO 315646 --- [           main] [f0a262a2-7051-407e-9c8e-2ca312ccaba2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 336ms userId=1 planId=1
2026-12-01T13:30:28.218-03:00  INFO 315646 --- [           main] [996c8909-3bdb-49d3-81de-20bc0c38d4a7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 89ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
