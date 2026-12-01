# series-items-mcp proofs

**HEAD**: 5c05ea37
**Tree**: clean
**Shell**: /bin/sh
**Result**: 39 pass, 0 fail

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
| Build | `cd frontend && pnpm build` | pass |

## Output

`Run unit` - exit 0

```
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > turns an income into a contact payment 472ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > gives the payment one receiving member whatever split came before, and lets the user choose who 489ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > shows the excess as credit 386ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > keeps what the user ticked when the amount changes afterwards 383ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > loads the allocations of the payment being edited 73ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > offers no contact payment to a contributor 118ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer > shows items when creating a series 258ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer > shows items when editing a series 67ms

 Test Files  7 passed (7)
      Tests  203 passed (203)
   Start at  13:32:09
   Duration  14.01s (transform 637ms, setup 679ms, collect 12.66s, tests 11.06s, environment 3.24s, prepare 341ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#createdSeriesCop` - exit 0

```
2026-12-01T13:32:43.264-03:00  WARN 318589 --- [           main] [afe8c182-7ad8-406e-879f-5b2496f3ea54] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:32:43.264-03:00  WARN 318589 --- [           main] [afe8c182-7ad8-406e-879f-5b2496f3ea54] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:32:43.264-03:00  WARN 318589 --- [           main] [afe8c182-7ad8-406e-879f-5b2496f3ea54] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:32:43.265-03:00  WARN 318589 --- [           main] [afe8c182-7ad8-406e-879f-5b2496f3ea54] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:32:43.442-03:00  INFO 318589 --- [           main] [afe8c182-7ad8-406e-879f-5b2496f3ea54] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 309ms userId=1 planId=1
2026-12-01T13:32:43.534-03:00  INFO 318589 --- [           main] [8193c8b2-6bf7-4da0-ba8f-616d11022fa2] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 25ms userId=1 planId=1
2026-12-01T13:32:43.558-03:00  INFO 318589 --- [           main] [c5459477-8f5c-4786-957a-5a56d1bc8159] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:32:43.573-03:00  INFO 318589 --- [           main] [686efd2b-cbaf-49bc-8a7f-fc9ed5e5585c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:32:43.587-03:00  INFO 318589 --- [           main] [11e3d2dc-0e21-4539-8b12-ac103027e308] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#topUpCopiesTempl` - exit 0

```
2026-12-01T13:33:08.002-03:00  WARN 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:33:08.003-03:00  WARN 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:33:08.003-03:00  WARN 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:33:08.003-03:00  WARN 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:33:08.004-03:00  WARN 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:33:08.217-03:00  INFO 319082 --- [           main] [7765a127-c4c2-4e90-82b7-fdaa6fb9612c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 334ms userId=1 planId=1
2026-12-01T13:33:08.357-03:00  INFO 319082 --- [           main] [e38adeb6-5cb5-4eed-aca5-48b6c8b5f348] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-01T13:33:08.379-03:00  INFO 319082 --- [           main] [22c3d587-fe7b-41d9-9ed4-61d6c39a24c4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:33:08.392-03:00  INFO 319082 --- [           main] [24a59c5f-c2d4-4a87-a6e7-1cb86df758b4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisOneEditRepla` - exit 0

```
2026-12-01T13:33:33.144-03:00  WARN 319589 --- [           main] [f9cc3eb8-2490-4808-a26e-bdde433146d3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:33:33.145-03:00  WARN 319589 --- [           main] [f9cc3eb8-2490-4808-a26e-bdde433146d3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:33:33.145-03:00  WARN 319589 --- [           main] [f9cc3eb8-2490-4808-a26e-bdde433146d3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:33:33.333-03:00  INFO 319589 --- [           main] [f9cc3eb8-2490-4808-a26e-bdde433146d3] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 305ms userId=1 planId=1
2026-12-01T13:33:33.451-03:00  INFO 319589 --- [           main] [549e799d-add7-4572-99c3-da9774b938bb] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 101ms userId=1 planId=1
2026-12-01T13:33:33.469-03:00  INFO 319589 --- [           main] [932de44b-717c-4daf-9208-481f5dcad14d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:33:33.549-03:00  INFO 319589 --- [           main] [2dcb0645-472b-463f-9467-f7edeecf4f2c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-01T13:33:33.577-03:00  INFO 319589 --- [           main] [602db0a5-0095-4895-bbcd-2e3c4c1a6abc] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-01T13:33:33.594-03:00  INFO 319589 --- [           main] [dc15038d-cd19-480c-9208-49ef977394f6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisAndFollowing` - exit 0

```
2026-12-01T13:33:58.751-03:00  INFO 320095 --- [           main] [8da064ee-205b-48b4-9eac-531511ba269c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:33:58.762-03:00  INFO 320095 --- [           main] [8578eb74-1b39-4c1d-888a-7e383f958378] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:33:58.785-03:00  INFO 320095 --- [           main] [490e964c-cdd9-4c1d-8bc4-098f9fe8edb0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:33:58.810-03:00  INFO 320095 --- [           main] [51de4ddd-54eb-4a0d-8b80-9a4061fac52f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 22ms userId=1 planId=1
2026-12-01T13:33:58.822-03:00  INFO 320095 --- [           main] [fdaaa673-8c0f-4d01-abbf-cda866956a7f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:33:58.837-03:00  INFO 320095 --- [           main] [ec88e451-c9f2-496e-8c85-ff537f9b3b67] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:33:58.848-03:00  INFO 320095 --- [           main] [57fab56d-f0f5-4510-babc-9ae8ee11703b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:33:58.900-03:00  INFO 320095 --- [           main] [008a47d7-226e-4fb7-919d-220dc753a4f3] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:33:58.913-03:00  INFO 320095 --- [           main] [9fa3749b-d069-4ba2-9ec0-204a2cfce7b2] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#allEditReplacesE` - exit 0

```
2026-12-01T13:34:23.391-03:00  WARN 320581 --- [           main] [f793bec0-1c4b-437b-9989-75e6985c5558] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:34:23.391-03:00  WARN 320581 --- [           main] [f793bec0-1c4b-437b-9989-75e6985c5558] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:34:23.391-03:00  WARN 320581 --- [           main] [f793bec0-1c4b-437b-9989-75e6985c5558] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:34:23.569-03:00  INFO 320581 --- [           main] [f793bec0-1c4b-437b-9989-75e6985c5558] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 307ms userId=1 planId=1
2026-12-01T13:34:23.707-03:00  INFO 320581 --- [           main] [73c5363b-cc65-4ec0-a8ce-e8623e079ae4] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 120ms userId=1 planId=1
2026-12-01T13:34:23.727-03:00  INFO 320581 --- [           main] [11794b8a-7c89-41db-9a77-7f570730dec7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:34:23.812-03:00  INFO 320581 --- [           main] [fe9e0d7b-e874-4656-9463-48c2bfde3568] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T13:34:23.829-03:00  INFO 320581 --- [           main] [05bb5838-025a-47ea-a6ec-551b8a4ac994] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:34:23.846-03:00  INFO 320581 --- [           main] [ff3799b5-78d8-4be9-a92d-9bec9adc7472] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#itemsAboveAmount` - exit 0

```
2026-12-01T13:34:47.438-03:00  INFO 321086 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:34:47.472-03:00  INFO 321086 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.205 seconds (process running for 10.591)
2026-12-01T13:34:48.049-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:34:48.052-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:34:48.052-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:34:48.053-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:34:48.053-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:34:48.053-03:00  WARN 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:34:48.168-03:00  INFO 321086 --- [           main] [87e95d53-b8b8-469a-a39a-acdf2c129cf0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 422 232ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q test -Dtest='RecurrenceDefinitionTest#itemsMustF` - exit 0

```
(no output)
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#confirmBelowItem` - exit 0

```
2026-12-01T13:35:16.445-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:35:16.449-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:35:16.449-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:35:16.450-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:35:16.450-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:35:16.450-03:00  WARN 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:35:16.618-03:00  INFO 321825 --- [           main] [58922693-e35c-4df9-a22d-2d6452514672] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 284ms userId=1 planId=1
2026-12-01T13:35:16.673-03:00  INFO 321825 --- [           main] [e49efe2b-8b6a-4b61-9b21-d20929b56352] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/{id}/confirm 422 39ms userId=1 planId=1
2026-12-01T13:35:16.719-03:00  INFO 321825 --- [           main] [bd2968d0-17b7-411b-aa0e-b3c4bdf88794] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#breakdownCountsO` - exit 0

```
2026-12-01T13:35:41.313-03:00  WARN 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:35:41.314-03:00  WARN 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:35:41.314-03:00  WARN 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:35:41.315-03:00  WARN 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:35:41.315-03:00  WARN 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:35:41.517-03:00  INFO 322331 --- [           main] [73e56cf6-ef25-4055-9be7-5d8f72d772f4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 316ms userId=1 planId=1
2026-12-01T13:35:41.673-03:00  INFO 322331 --- [           main] [c3f3e89a-0ed1-49dc-967f-6bd2633e2e01] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 87ms userId=1 planId=1
2026-12-01T13:35:41.703-03:00  INFO 322331 --- [           main] [e282b246-f522-4cc5-871f-4ce4619e10ee] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 26ms userId=1 planId=1
2026-12-01T13:35:41.733-03:00  INFO 322331 --- [           main] [d73811e1-e334-4888-9b53-d34882657ca0] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 27ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#amountBelowItems` - exit 0

```
2026-12-01T13:36:06.436-03:00  WARN 322834 --- [           main] [610611c4-91e1-49a7-929b-ebab7d9d89cf] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:36:06.436-03:00  WARN 322834 --- [           main] [610611c4-91e1-49a7-929b-ebab7d9d89cf] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:36:06.641-03:00  INFO 322834 --- [           main] [610611c4-91e1-49a7-929b-ebab7d9d89cf] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 325ms userId=1 planId=1
2026-12-01T13:36:06.753-03:00  INFO 322834 --- [           main] [9c1c3cd4-4ee0-4c44-9285-3cfd511ae6a1] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 89ms userId=1 planId=1
2026-12-01T13:36:06.820-03:00  INFO 322834 --- [           main] [cb1b29c6-fe13-463e-8885-809aa4f601ed] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 30ms userId=1 planId=1
2026-12-01T13:36:06.884-03:00  INFO 322834 --- [           main] [94fdde20-8bb3-4e1f-889f-7749a99927c4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:36:06.907-03:00  INFO 322834 --- [           main] [98b5cdcc-fa41-49a7-8f45-b7d060dd7692] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T13:36:06.922-03:00  INFO 322834 --- [           main] [abd859ae-fa68-4942-bcc4-fdd120390cfb] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:36:06.937-03:00  INFO 322834 --- [           main] [e158f7e6-8c72-4ed2-96f9-76d75e401347] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#emptyItemsRemove` - exit 0

```
2026-12-01T13:36:31.356-03:00  WARN 323322 --- [           main] [5640d5ed-848c-4a8b-a14e-76f0257504a9] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:36:31.356-03:00  WARN 323322 --- [           main] [5640d5ed-848c-4a8b-a14e-76f0257504a9] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:36:31.357-03:00  WARN 323322 --- [           main] [5640d5ed-848c-4a8b-a14e-76f0257504a9] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:36:31.545-03:00  INFO 323322 --- [           main] [5640d5ed-848c-4a8b-a14e-76f0257504a9] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 314ms userId=1 planId=1
2026-12-01T13:36:31.656-03:00  INFO 323322 --- [           main] [fe02b8fe-56d3-432c-9791-4fb3109bbffd] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 94ms userId=1 planId=1
2026-12-01T13:36:31.677-03:00  INFO 323322 --- [           main] [f4840ccf-8c9a-40a0-9a14-14ffa528537e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-01T13:36:31.780-03:00  INFO 323322 --- [           main] [56433a82-ae89-469e-bf77-625c91dbb6e5] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:36:31.796-03:00  INFO 323322 --- [           main] [ee74406e-4c7c-402c-a5a9-c738759fdcec] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:36:31.810-03:00  INFO 323322 --- [           main] [398ca2fd-2c14-4239-bb5e-6ce218eb087b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#categoryReassign` - exit 0

```
2026-12-01T13:36:56.631-03:00  WARN 323823 --- [           main] [41997420-c95d-4471-b056-dd0b5f954c62] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:36:56.631-03:00  WARN 323823 --- [           main] [41997420-c95d-4471-b056-dd0b5f954c62] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:36:56.631-03:00  WARN 323823 --- [           main] [41997420-c95d-4471-b056-dd0b5f954c62] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:36:56.632-03:00  WARN 323823 --- [           main] [41997420-c95d-4471-b056-dd0b5f954c62] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:36:56.877-03:00  INFO 323823 --- [           main] [41997420-c95d-4471-b056-dd0b5f954c62] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 365ms userId=1 planId=1
2026-12-01T13:36:56.975-03:00  INFO 323823 --- [           main] [e3ca5175-7386-479f-80b5-6e98cf7f1047] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 78ms userId=1 planId=1
2026-12-01T13:36:57.116-03:00  INFO 323823 --- [           main] [7af99f2d-91fa-4a97-964e-1ca8ab9f96a4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-01T13:36:57.176-03:00  INFO 323823 --- [           main] [22f299d4-c595-4ce5-8cf6-8828283eec00] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 57ms userId=1 planId=1
2026-12-01T13:36:57.214-03:00  INFO 323823 --- [           main] [ad9dae8e-e151-4b73-b862-2bf36abdefa2] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 35ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#restoredOccurren` - exit 0

```
2026-12-01T13:37:21.745-03:00  WARN 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:37:21.746-03:00  WARN 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:37:21.746-03:00  WARN 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:37:21.747-03:00  WARN 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:37:21.747-03:00  WARN 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:37:21.920-03:00  INFO 324315 --- [           main] [a026ab12-2be8-42b5-9ba0-a6ffe957d0d2] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 290ms userId=1 planId=1
2026-12-01T13:37:21.972-03:00  INFO 324315 --- [           main] [dd30bd51-4e3b-42e6-9959-81bfddbebfc3] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 41ms userId=1 planId=1
2026-12-01T13:37:22.020-03:00  INFO 324315 --- [           main] [e3ad97af-d90a-44c3-b7aa-021596fcef8f] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/trash/{deletionId}/restore 200 46ms userId=1 planId=1
2026-12-01T13:37:22.037-03:00  INFO 324315 --- [           main] [a98136a7-ea68-44d4-88d6-8dfc45821d57] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#installmentsF` - exit 0

```
2026-12-01T13:37:46.133-03:00  INFO 324816 --- [           main] [20acf8e5-9d58-4e6e-9dda-fb0c9c8f6a8a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:37:46.285-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:37:46.289-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:37:46.289-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:37:46.290-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:37:46.290-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:37:46.290-03:00  WARN 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:37:46.354-03:00  INFO 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=202
2026-12-01T13:37:46.368-03:00  INFO 324816 --- [           main] [c7981acb-db0b-4525-a954-54ab2078b3c4] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 234ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#recurringOpen` - exit 0

```
2026-12-01T13:38:10.882-03:00  INFO 325321 --- [           main] [a3b4d046-cf2b-443c-9818-0f31faed3f5a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:38:11.039-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:38:11.043-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:38:11.043-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:38:11.043-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:38:11.044-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:38:11.044-03:00  WARN 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:38:11.127-03:00  INFO 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=227
2026-12-01T13:38:11.141-03:00  INFO 325321 --- [           main] [5c003d62-0b91-457d-ae38-f64f07691432] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 258ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#itemsReachEve` - exit 0

```
2026-12-01T13:38:35.739-03:00  INFO 325820 --- [           main] [8c8817a7-940b-4fa3-8592-9cf35dcb3c97] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:38:35.931-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:38:35.934-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:38:35.934-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:38:35.935-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:38:35.935-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:38:35.935-03:00  WARN 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:38:35.998-03:00  INFO 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=235
2026-12-01T13:38:36.016-03:00  INFO 325820 --- [           main] [f2e4f18c-1621-4de6-9fe2-dbf5b16da9f3] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 274ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#answerDescrib` - exit 0

```
2026-12-01T13:39:00.664-03:00  INFO 326314 --- [           main] [690cc24b-39fa-43d3-bef4-a8f22f6a7f1e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 15ms userId=- planId=-
2026-12-01T13:39:00.854-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:39:00.857-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:39:00.858-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:39:00.858-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:39:00.858-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:39:00.859-03:00  WARN 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:39:00.923-03:00  INFO 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=230
2026-12-01T13:39:00.941-03:00  INFO 326314 --- [           main] [2f6bdf0d-8a52-4c73-a51b-b16632332742] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 273ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#unknownNamesC` - exit 0

```
2026-12-01T13:39:26.208-03:00  INFO 326808 --- [           main] [cf6b9573-5646-48d6-8416-f69d1d54ddea] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:39:26.229-03:00  INFO 326808 --- [           main] [cf6b9573-5646-48d6-8416-f69d1d54ddea] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 139ms userId=- planId=-
2026-12-01T13:39:26.240-03:00  INFO 326808 --- [           main] [eb7c56f5-c914-4711-a7d0-6d7d3e03853c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:39:26.420-03:00  INFO 326808 --- [           main] [5e5a14df-3088-40a9-8d2c-7d138bcb0d44] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=161
2026-12-01T13:39:26.438-03:00  INFO 326808 --- [           main] [5e5a14df-3088-40a9-8d2c-7d138bcb0d44] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 196ms userId=- planId=-
2026-12-01T13:39:26.518-03:00  INFO 326808 --- [           main] [90f9841c-221d-4199-b2cd-813b5ae3c62c] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=32
2026-12-01T13:39:26.518-03:00  INFO 326808 --- [           main] [90f9841c-221d-4199-b2cd-813b5ae3c62c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 36ms userId=- planId=-
2026-12-01T13:39:26.543-03:00  INFO 326808 --- [           main] [dc831c37-228b-4ba8-a47e-ca9e6d49a2fd] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=19
2026-12-01T13:39:26.544-03:00  INFO 326808 --- [           main] [dc831c37-228b-4ba8-a47e-ca9e6d49a2fd] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 24ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#ruleBreakCrea` - exit 0

```
2026-12-01T13:39:50.870-03:00  INFO 327355 --- [           main] [221e5076-14a9-4a89-8bb5-8e962d38ad0e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 155ms userId=- planId=-
2026-12-01T13:39:50.925-03:00  INFO 327355 --- [           main] [3ae9e09f-78ab-4202-ad34-5ac0a4a1d562] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=11
2026-12-01T13:39:50.926-03:00  INFO 327355 --- [           main] [3ae9e09f-78ab-4202-ad34-5ac0a4a1d562] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 15ms userId=- planId=-
2026-12-01T13:39:50.941-03:00  INFO 327355 --- [           main] [961c8eb3-b220-432c-b581-b87b10ad6eff] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=11
2026-12-01T13:39:50.942-03:00  INFO 327355 --- [           main] [961c8eb3-b220-432c-b581-b87b10ad6eff] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 14ms userId=- planId=-
2026-12-01T13:39:50.953-03:00  INFO 327355 --- [           main] [6252a78f-0026-4726-a7c3-8abfad62fa41] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=7
2026-12-01T13:39:50.954-03:00  INFO 327355 --- [           main] [6252a78f-0026-4726-a7c3-8abfad62fa41] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 11ms userId=- planId=-
2026-12-01T13:39:50.982-03:00  INFO 327355 --- [           main] [0cb3a8e5-ba60-4c41-9f18-58c9b165d3c3] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=20
2026-12-01T13:39:50.983-03:00  INFO 327355 --- [           main] [0cb3a8e5-ba60-4c41-9f18-58c9b165d3c3] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 25ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#viewerIsRefus` - exit 0

```
2026-12-01T13:40:15.564-03:00  INFO 327847 --- [           main] [e8bbf334-40e5-413e-b93f-3a43ff4727b2] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:40:15.701-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:40:15.704-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:40:15.705-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:40:15.705-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:40:15.705-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:40:15.706-03:00  WARN 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:40:15.712-03:00  INFO 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=2 plan=1 outcome=error durationMs=130
2026-12-01T13:40:15.727-03:00  INFO 327847 --- [           main] [b1721ab1-fdda-404e-b568-98625a37228b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 161ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#createStores` - exit 0

```
2026-12-01T13:40:40.442-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#participants()
2026-12-01T13:40:40.442-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:40:40.442-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:40:40.442-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#com.lcs.findraco.transaction.request.CreateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List)
2026-12-01T13:40:40.443-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:40:40.443-03:00  WARN 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:40:40.484-03:00  INFO 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=ok durationMs=205
2026-12-01T13:40:40.500-03:00  INFO 328344 --- [           main] [42a8bc35-173f-47fb-a456-111a64f572e2] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 241ms userId=- planId=-
2026-12-01T13:40:40.597-03:00  INFO 328344 --- [           main] [6c9d0c31-2f67-4665-b657-f4a6f224876a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 54ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#itemsWithNeu` - exit 0

```
2026-12-01T13:41:04.200-03:00  INFO 328845 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:41:04.200-03:00  INFO 328845 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:41:04.202-03:00  INFO 328845 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-01T13:41:04.237-03:00  INFO 328845 --- [           main] [] com.lcs.findraco.mcp.McpCaptureToolsIT   : Started McpCaptureToolsIT in 9.279 seconds (process running for 10.557)
2026-12-01T13:41:04.776-03:00  INFO 328845 --- [           main] [015fe930-4b00-4d46-bcf1-23d781de81fe] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:41:04.797-03:00  INFO 328845 --- [           main] [015fe930-4b00-4d46-bcf1-23d781de81fe] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 138ms userId=- planId=-
2026-12-01T13:41:04.808-03:00  INFO 328845 --- [           main] [bc563ef7-6de9-4917-9473-10dd2b820a74] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:41:04.936-03:00  INFO 328845 --- [           main] [e44c0a98-f4ed-4a00-bc44-91974eab1967] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=error durationMs=106
2026-12-01T13:41:04.949-03:00  INFO 328845 --- [           main] [e44c0a98-f4ed-4a00-bc44-91974eab1967] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 138ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#itemsReplaceTh` - exit 0

```
2026-12-01T13:41:29.312-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:41:29.312-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:41:29.313-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:41:29.313-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:41:29.313-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:41:29.314-03:00  WARN 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-01T13:41:29.377-03:00  INFO 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=244
2026-12-01T13:41:29.393-03:00  INFO 329343 --- [           main] [7765b98f-87e9-4e69-9816-97ed3fe9ab0c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 278ms userId=- planId=-
2026-12-01T13:41:29.479-03:00  INFO 329343 --- [           main] [1e375bb5-95eb-4399-87a4-68a38dbb6b71] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 41ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#removeItemsCle` - exit 0

```
2026-12-01T13:41:53.743-03:00  WARN 329838 --- [           main] [20b37b5c-8faf-48d8-97aa-1a27e4018d7b] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:41:53.797-03:00  INFO 329838 --- [           main] [20b37b5c-8faf-48d8-97aa-1a27e4018d7b] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=187
2026-12-01T13:41:53.815-03:00  INFO 329838 --- [           main] [20b37b5c-8faf-48d8-97aa-1a27e4018d7b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 220ms userId=- planId=-
2026-12-01T13:41:53.896-03:00  INFO 329838 --- [           main] [cad6fe6a-636b-4a6b-97b1-7ec6f2f821ea] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 43ms userId=1 planId=1
2026-12-01T13:41:53.982-03:00  INFO 329838 --- [           main] [f4e9960c-95da-4993-b26b-187fad960434] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:41:53.984-03:00  INFO 329838 --- [           main] [f4e9960c-95da-4993-b26b-187fad960434] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 4ms userId=- planId=-
2026-12-01T13:41:53.987-03:00  INFO 329838 --- [           main] [4aaf8de2-dc85-4222-8a56-f2c81c2a8b68] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 2ms userId=- planId=-
2026-12-01T13:41:54.006-03:00  INFO 329838 --- [           main] [b4f3a9cf-18b7-4290-907a-a228c531912b] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=11
2026-12-01T13:41:54.007-03:00  INFO 329838 --- [           main] [b4f3a9cf-18b7-4290-907a-a228c531912b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 18ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#omittedItemsAr` - exit 0

```
2026-12-01T13:42:18.211-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:42:18.211-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:42:18.211-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:42:18.211-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:42:18.212-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:42:18.212-03:00  WARN 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:42:18.274-03:00  INFO 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=199
2026-12-01T13:42:18.295-03:00  INFO 330334 --- [           main] [d79dd2a1-2e1a-4000-9150-fa9fe60319bb] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 234ms userId=- planId=-
2026-12-01T13:42:18.369-03:00  INFO 330334 --- [           main] [3d2493e6-13b0-47ed-93b4-6c020ce53bb6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 35ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#occurrenceWith` - exit 0

```
2026-12-01T13:42:43.150-03:00  WARN 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:42:43.150-03:00  WARN 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:42:43.151-03:00  WARN 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-01T13:42:43.151-03:00  WARN 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:42:43.185-03:00  INFO 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=83
2026-12-01T13:42:43.200-03:00  INFO 330832 --- [           main] [4f3ac424-f46d-481e-a274-d26ef0fbd7fd] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 113ms userId=- planId=-
2026-12-01T13:42:43.217-03:00  INFO 330832 --- [           main] [2a66c68b-d91d-43ab-bcd1-c1b687ebed8a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:42:43.272-03:00  INFO 330832 --- [           main] [9048846b-ad24-4c5e-94c0-28983642fc34] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T13:42:43.282-03:00  INFO 330832 --- [           main] [9f38f79b-f63d-4fdb-a1ee-cf03d8b0d518] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#thisAndFollowi` - exit 0

```
2026-12-01T13:43:07.898-03:00  INFO 331319 --- [           main] [14b79b5d-2f32-4cc5-bc15-db97eaab4cb3] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:43:07.921-03:00  INFO 331319 --- [           main] [14b79b5d-2f32-4cc5-bc15-db97eaab4cb3] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 61ms userId=- planId=-
2026-12-01T13:43:07.932-03:00  INFO 331319 --- [           main] [3561853f-bdef-40a4-9784-b4627d33b0c8] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 8ms userId=- planId=-
2026-12-01T13:43:08.112-03:00  INFO 331319 --- [           main] [761aad95-9249-42f3-8783-f747d63f104f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=159
2026-12-01T13:43:08.127-03:00  INFO 331319 --- [           main] [761aad95-9249-42f3-8783-f747d63f104f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 194ms userId=- planId=-
2026-12-01T13:43:08.199-03:00  INFO 331319 --- [           main] [6aa1afbc-7691-41bf-9555-4bf44a89c78a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-01T13:43:08.216-03:00  INFO 331319 --- [           main] [d85f77bb-8d71-45e5-8ad9-13becefe715a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:43:08.230-03:00  INFO 331319 --- [           main] [7d968f46-1151-4f74-9db3-5be90568d9a8] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T13:43:08.244-03:00  INFO 331319 --- [           main] [a9f0b1ee-063d-466f-8a70-309a87f992a8] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#allChangesEver` - exit 0

```
2026-12-01T13:43:32.827-03:00  INFO 331804 --- [           main] [f9c379db-70f9-4b59-ab98-142d9a3e6ed7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 261ms userId=1 planId=1
2026-12-01T13:43:32.888-03:00  INFO 331804 --- [           main] [dc161d7b-7ca0-4cd2-bd73-65dd6edf6e02] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:43:32.909-03:00  INFO 331804 --- [           main] [dc161d7b-7ca0-4cd2-bd73-65dd6edf6e02] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 51ms userId=- planId=-
2026-12-01T13:43:32.921-03:00  INFO 331804 --- [           main] [05f6cea7-93f3-4033-b0ff-bb84f0d195dc] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 9ms userId=- planId=-
2026-12-01T13:43:33.134-03:00  INFO 331804 --- [           main] [de0a90b1-f57e-4328-833b-ad4678de1a95] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=189
2026-12-01T13:43:33.148-03:00  INFO 331804 --- [           main] [de0a90b1-f57e-4328-833b-ad4678de1a95] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 225ms userId=- planId=-
2026-12-01T13:43:33.169-03:00  INFO 331804 --- [           main] [a5748e19-c083-4a78-9111-629dfcccc9d1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:43:33.245-03:00  INFO 331804 --- [           main] [bfd8c180-ed0b-4ff1-8265-2f335bb41bb1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T13:43:33.264-03:00  INFO 331804 --- [           main] [81fa29ae-35d3-4852-8e77-da829a9b249e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#scopedRuleBrea` - exit 0

```
2026-12-01T13:43:58.028-03:00  INFO 332294 --- [           main] [e84567a0-e568-46cd-b15b-9c2ff013de92] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:43:58.050-03:00  INFO 332294 --- [           main] [e84567a0-e568-46cd-b15b-9c2ff013de92] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 56ms userId=- planId=-
2026-12-01T13:43:58.059-03:00  INFO 332294 --- [           main] [67b1460f-1ddb-4a59-bd52-ea622769760f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 8ms userId=- planId=-
2026-12-01T13:43:58.190-03:00  INFO 332294 --- [           main] [737c1c2f-7bac-42d7-9b1d-11f1aeb45a6f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=111
2026-12-01T13:43:58.205-03:00  INFO 332294 --- [           main] [737c1c2f-7bac-42d7-9b1d-11f1aeb45a6f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 144ms userId=- planId=-
2026-12-01T13:43:58.286-03:00  INFO 332294 --- [           main] [f1e95b84-d192-49b7-b86b-227990ebebce] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 23ms userId=1 planId=1
2026-12-01T13:43:58.301-03:00  INFO 332294 --- [           main] [6501226f-7558-48df-a747-e1de9eb804e6] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T13:43:58.311-03:00  INFO 332294 --- [           main] [be8be83f-de0e-450f-bdd0-143e251fb50a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 8ms userId=1 planId=1
2026-12-01T13:43:58.322-03:00  INFO 332294 --- [           main] [6e229b35-30e6-424a-8143-db54e5af914a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpReadToolsIT#rowsListItems' ` - exit 0

```
2026-12-01T13:44:22.594-03:00  INFO 332791 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:44:22.594-03:00  INFO 332791 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:44:22.596-03:00  INFO 332791 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:44:22.634-03:00  INFO 332791 --- [           main] [] com.lcs.findraco.mcp.McpReadToolsIT      : Started McpReadToolsIT in 9.4 seconds (process running for 10.676)
2026-12-01T13:44:23.222-03:00  INFO 332791 --- [           main] [acfcecfa-2990-4dc4-95ad-e71e1b06684b] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:44:23.242-03:00  INFO 332791 --- [           main] [acfcecfa-2990-4dc4-95ad-e71e1b06684b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 135ms userId=- planId=-
2026-12-01T13:44:23.254-03:00  INFO 332791 --- [           main] [f94f8cfb-dec0-4def-82a0-f500daeaa381] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:44:23.445-03:00  INFO 332791 --- [           main] [d5a55414-2ee6-44f3-af5f-1e3b8946dc87] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_transactions user=1 plan=1 outcome=ok durationMs=170
2026-12-01T13:44:23.462-03:00  INFO 332791 --- [           main] [d5a55414-2ee6-44f3-af5f-1e3b8946dc87] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 207ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#descriptionAsk` - exit 0

```
2026-12-01T13:44:46.968-03:00  INFO 333282 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-01T13:44:47.092-03:00  INFO 333282 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:44:47.092-03:00  INFO 333282 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:44:47.093-03:00  INFO 333282 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:44:47.126-03:00  INFO 333282 --- [           main] [] com.lcs.findraco.mcp.McpUpdateToolIT     : Started McpUpdateToolIT in 9.373 seconds (process running for 10.652)
2026-12-01T13:44:47.678-03:00  INFO 333282 --- [           main] [ea2587f0-4468-4407-b056-6b4b1f966ac3] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:44:47.698-03:00  INFO 333282 --- [           main] [ea2587f0-4468-4407-b056-6b4b1f966ac3] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 134ms userId=- planId=-
2026-12-01T13:44:47.709-03:00  INFO 333282 --- [           main] [05cb759d-2139-4549-ba82-ae8c610c26dc] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:44:47.733-03:00  INFO 333282 --- [           main] [c0747e3f-4459-40ba-bf93-e3a99c853ef9] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 22ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#occurrencesKeepT` - exit 0

```
2026-12-01T13:45:11.659-03:00  INFO 333772 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.222 seconds (process running for 10.493)
2026-12-01T13:45:12.240-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:45:12.244-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:45:12.245-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:45:12.245-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:45:12.245-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:45:12.246-03:00  WARN 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:45:12.459-03:00  INFO 333772 --- [           main] [e233a900-fb59-464c-a62a-452b492c300c] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 330ms userId=1 planId=1
2026-12-01T13:45:12.568-03:00  INFO 333772 --- [           main] [2fb29815-9793-47f8-a93c-326a299596f4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 102ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
