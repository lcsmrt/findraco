# series-items-mcp proofs

**HEAD**: 7e726050
**Tree**: clean
**Shell**: /bin/sh
**Result**: 38 pass, 0 fail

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
| C9 | `run unit / ✓ toSeriesCreatePayload > sends the items` | pass |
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
| Build | `cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -DskipITs -Dsurefire.skip=true` | pass |
| Build | `cd frontend && pnpm lint` | pass |
| Build | `cd frontend && pnpm build` | pass |

## Output

`Run unit` - exit 0

```
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer contacts > offers no contact to a contributor 40ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > turns an income into a contact payment 464ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > gives the payment one receiving member whatever split came before, and lets the user choose who 491ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > shows the excess as credit 375ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > keeps what the user ticked when the amount changes afterwards 384ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > loads the allocations of the payment being edited 72ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer repayment > offers no contact payment to a contributor 116ms
 ✓ |unit| src/features/transactions/components/TransactionFormDrawer.test.tsx > TransactionFormDrawer > shows items when editing a series 65ms

 Test Files  7 passed (7)
      Tests  201 passed (201)
   Start at  12:53:32
   Duration  16.07s (transform 798ms, setup 1.00s, collect 21.93s, tests 10.73s, environment 5.78s, prepare 350ms)

No story files found for the specified pattern: src/**/*.mdx
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#createdSeriesCop` - exit 0

```
2026-12-01T12:54:18.651-03:00  WARN 277216 --- [           main] [024a7cc9-968f-4c37-a609-3939435ecae7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:54:18.651-03:00  WARN 277216 --- [           main] [024a7cc9-968f-4c37-a609-3939435ecae7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:54:18.652-03:00  WARN 277216 --- [           main] [024a7cc9-968f-4c37-a609-3939435ecae7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:54:18.652-03:00  WARN 277216 --- [           main] [024a7cc9-968f-4c37-a609-3939435ecae7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:54:18.824-03:00  INFO 277216 --- [           main] [024a7cc9-968f-4c37-a609-3939435ecae7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 291ms userId=1 planId=1
2026-12-01T12:54:18.916-03:00  INFO 277216 --- [           main] [d01c7d5f-a97a-4187-bec0-69ff835ed30d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 23ms userId=1 planId=1
2026-12-01T12:54:18.960-03:00  INFO 277216 --- [           main] [fb70b885-c487-42d1-bb5a-4a09c86d0196] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 29ms userId=1 planId=1
2026-12-01T12:54:18.977-03:00  INFO 277216 --- [           main] [0b5cd828-2515-40d2-88cb-8b7b86816f87] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T12:54:18.994-03:00  INFO 277216 --- [           main] [ef22a379-c4ea-4767-b651-38f1bb63dd8c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#topUpCopiesTempl` - exit 0

```
2026-12-01T12:54:42.510-03:00  WARN 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:54:42.511-03:00  WARN 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:54:42.511-03:00  WARN 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:54:42.512-03:00  WARN 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:54:42.512-03:00  WARN 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:54:42.713-03:00  INFO 277726 --- [           main] [9a930b50-7283-44ab-b590-8e9ad26ba8c0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 333ms userId=1 planId=1
2026-12-01T12:54:42.874-03:00  INFO 277726 --- [           main] [eade4fce-7b64-42e2-9064-73c8584b2223] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 24ms userId=1 planId=1
2026-12-01T12:54:42.903-03:00  INFO 277726 --- [           main] [17a28866-dfdd-4ccc-9d18-d38ce07dfecd] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T12:54:42.922-03:00  INFO 277726 --- [           main] [6dd04390-05bb-4fe8-be55-8ea8661300ab] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisOneEditRepla` - exit 0

```
2026-12-01T12:55:06.769-03:00  WARN 278208 --- [           main] [da7712d9-fb79-4bfb-9ad9-2cb10d3de8e0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:55:06.769-03:00  WARN 278208 --- [           main] [da7712d9-fb79-4bfb-9ad9-2cb10d3de8e0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:55:06.769-03:00  WARN 278208 --- [           main] [da7712d9-fb79-4bfb-9ad9-2cb10d3de8e0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:55:06.950-03:00  INFO 278208 --- [           main] [da7712d9-fb79-4bfb-9ad9-2cb10d3de8e0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 294ms userId=1 planId=1
2026-12-01T12:55:07.060-03:00  INFO 278208 --- [           main] [2649736e-ceaf-4fa9-b3b3-b47440ad23b8] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 93ms userId=1 planId=1
2026-12-01T12:55:07.082-03:00  INFO 278208 --- [           main] [de3c67cf-cbd5-4d84-a193-fbf5d637269e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 20ms userId=1 planId=1
2026-12-01T12:55:07.182-03:00  INFO 278208 --- [           main] [07edf97d-1ca9-4146-903d-dfd0b2bd72ea] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-01T12:55:07.206-03:00  INFO 278208 --- [           main] [119ad71b-b3bf-4354-a93a-98256198818c] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T12:55:07.221-03:00  INFO 278208 --- [           main] [3530dcd3-719b-41c7-82a4-9975b7b110b5] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#thisAndFollowing` - exit 0

```
2026-12-01T12:55:31.249-03:00  INFO 278690 --- [           main] [208735ef-752e-48cc-a0cb-50be95cfd938] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T12:55:31.264-03:00  INFO 278690 --- [           main] [1543b123-be50-4b74-9ada-da1eb80aadb7] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T12:55:31.280-03:00  INFO 278690 --- [           main] [ec7dbc5f-2851-4495-a595-a58419606f38] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
2026-12-01T12:55:31.301-03:00  INFO 278690 --- [           main] [ff67393d-659c-4383-a8e6-b06cc22af06b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 19ms userId=1 planId=1
2026-12-01T12:55:31.328-03:00  INFO 278690 --- [           main] [d61c1844-1042-4b44-a17d-90b408090e19] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 23ms userId=1 planId=1
2026-12-01T12:55:31.341-03:00  INFO 278690 --- [           main] [495d7fb5-d986-462b-b752-25c9b133c573] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T12:55:31.355-03:00  INFO 278690 --- [           main] [9100650f-6612-4aca-8333-de46d2e914ae] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T12:55:31.406-03:00  INFO 278690 --- [           main] [65f6fc8e-ca95-46f4-83d3-c51b59c023e1] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T12:55:31.420-03:00  INFO 278690 --- [           main] [b619d2d2-fe24-495c-bb27-d5b747b92363] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#allEditReplacesE` - exit 0

```
2026-12-01T12:55:58.339-03:00  WARN 279186 --- [           main] [c5928961-1762-42f0-8a50-dd3d99da405a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:55:58.339-03:00  WARN 279186 --- [           main] [c5928961-1762-42f0-8a50-dd3d99da405a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:55:58.340-03:00  WARN 279186 --- [           main] [c5928961-1762-42f0-8a50-dd3d99da405a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:55:58.522-03:00  INFO 279186 --- [           main] [c5928961-1762-42f0-8a50-dd3d99da405a] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 302ms userId=1 planId=1
2026-12-01T12:55:58.677-03:00  INFO 279186 --- [           main] [29d74800-fe21-4089-928b-26f9b935db6a] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 138ms userId=1 planId=1
2026-12-01T12:55:58.698-03:00  INFO 279186 --- [           main] [c3e552f1-222d-4600-983f-378f975209a2] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T12:55:58.782-03:00  INFO 279186 --- [           main] [5750fbdb-87c9-44bb-9f0b-e0d12d79eb5e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T12:55:58.797-03:00  INFO 279186 --- [           main] [4d9824cc-3b2b-4e69-a8c4-0cb6fce5af0b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
2026-12-01T12:55:58.813-03:00  INFO 279186 --- [           main] [2a401c3b-c246-4b18-ae9e-d6ca29c6ef13] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 13ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#itemsAboveAmount` - exit 0

```
2026-12-01T12:56:21.163-03:00  INFO 279679 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T12:56:21.197-03:00  INFO 279679 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.181 seconds (process running for 10.484)
2026-12-01T12:56:21.781-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:56:21.785-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:56:21.786-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:56:21.786-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:56:21.787-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:56:21.787-03:00  WARN 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:56:21.901-03:00  INFO 279679 --- [           main] [ed874ce8-a6e2-4cee-b5d9-c82865796702] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 422 245ms userId=1 planId=1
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
2026-12-01T12:56:49.073-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:56:49.077-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:56:49.078-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:56:49.078-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:56:49.079-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:56:49.079-03:00  WARN 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:56:49.245-03:00  INFO 280413 --- [           main] [5c8ab2d3-c79e-4987-85e9-1b99d59e02f0] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 291ms userId=1 planId=1
2026-12-01T12:56:49.296-03:00  INFO 280413 --- [           main] [ab8fe2ae-97d5-4266-afcc-5b04cd76da37] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/{id}/confirm 422 36ms userId=1 planId=1
2026-12-01T12:56:49.340-03:00  INFO 280413 --- [           main] [703a4692-09e8-49c7-b7f1-5a7813f3a029] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#breakdownCountsO` - exit 0

```
2026-12-01T12:57:12.765-03:00  WARN 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:57:12.765-03:00  WARN 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:57:12.766-03:00  WARN 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:57:12.766-03:00  WARN 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:57:12.766-03:00  WARN 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:57:12.946-03:00  INFO 280903 --- [           main] [1bdd3247-e442-443c-a7f2-a24c3cf2f7a4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 321ms userId=1 planId=1
2026-12-01T12:57:13.128-03:00  INFO 280903 --- [           main] [1759a087-0781-45f3-918c-e6b8b1024812] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 114ms userId=1 planId=1
2026-12-01T12:57:13.158-03:00  INFO 280903 --- [           main] [d8c83864-5e56-4691-bda5-17879fa08234] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 25ms userId=1 planId=1
2026-12-01T12:57:13.183-03:00  INFO 280903 --- [           main] [b7370def-3545-4d73-9cb4-a75f967f4f0a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/category/spending 200 22ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#amountBelowItems` - exit 0

```
2026-12-01T12:57:36.908-03:00  WARN 281391 --- [           main] [89e370a4-d18f-4b0a-be67-8b78f9efbe89] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:57:36.909-03:00  WARN 281391 --- [           main] [89e370a4-d18f-4b0a-be67-8b78f9efbe89] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:57:37.101-03:00  INFO 281391 --- [           main] [89e370a4-d18f-4b0a-be67-8b78f9efbe89] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 308ms userId=1 planId=1
2026-12-01T12:57:37.195-03:00  INFO 281391 --- [           main] [53b48096-06db-4e6e-9323-9925ea91b28b] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 76ms userId=1 planId=1
2026-12-01T12:57:37.258-03:00  INFO 281391 --- [           main] [9f4ccb1b-f52e-4ccf-a79d-ef926228b513] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 422 29ms userId=1 planId=1
2026-12-01T12:57:37.328-03:00  INFO 281391 --- [           main] [9a91a806-8e17-4588-9044-4c7894a4848a] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 21ms userId=1 planId=1
2026-12-01T12:57:37.356-03:00  INFO 281391 --- [           main] [937b6d59-fb39-421b-96be-bcbead393662] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
2026-12-01T12:57:37.373-03:00  INFO 281391 --- [           main] [3385fe84-89e7-47c3-8301-2ed4f179f9c4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T12:57:37.392-03:00  INFO 281391 --- [           main] [d2ad6922-7ad6-4438-9b0d-ca212c01600e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 16ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#emptyItemsRemove` - exit 0

```
2026-12-01T12:58:01.600-03:00  WARN 281889 --- [           main] [203f302e-4523-4b0b-a66d-fa457e478e52] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:58:01.600-03:00  WARN 281889 --- [           main] [203f302e-4523-4b0b-a66d-fa457e478e52] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:58:01.601-03:00  WARN 281889 --- [           main] [203f302e-4523-4b0b-a66d-fa457e478e52] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:58:01.782-03:00  INFO 281889 --- [           main] [203f302e-4523-4b0b-a66d-fa457e478e52] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 306ms userId=1 planId=1
2026-12-01T12:58:01.884-03:00  INFO 281889 --- [           main] [58ece424-b8bc-4345-a70e-29ad706c8107] c.l.f.shared.web.RequestLogFilter        : PUT /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 85ms userId=1 planId=1
2026-12-01T12:58:01.903-03:00  INFO 281889 --- [           main] [5cb8736c-af98-4938-8151-e6db2f24f548] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 18ms userId=1 planId=1
2026-12-01T12:58:01.978-03:00  INFO 281889 --- [           main] [583bc0e6-331d-4ef8-a26f-5b86deea5719] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T12:58:01.990-03:00  INFO 281889 --- [           main] [c2b05186-3b39-4303-b05d-6e781e5fb2bc] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 10ms userId=1 planId=1
2026-12-01T12:58:02.001-03:00  INFO 281889 --- [           main] [1137c08a-a788-4ae2-84c2-22fc39ca33da] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 8ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#categoryReassign` - exit 0

```
2026-12-01T12:58:25.902-03:00  WARN 282381 --- [           main] [6c2fb222-7b1e-4c66-8bca-3335727136d7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:58:25.902-03:00  WARN 282381 --- [           main] [6c2fb222-7b1e-4c66-8bca-3335727136d7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:58:25.902-03:00  WARN 282381 --- [           main] [6c2fb222-7b1e-4c66-8bca-3335727136d7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:58:25.903-03:00  WARN 282381 --- [           main] [6c2fb222-7b1e-4c66-8bca-3335727136d7] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:58:26.107-03:00  INFO 282381 --- [           main] [6c2fb222-7b1e-4c66-8bca-3335727136d7] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 329ms userId=1 planId=1
2026-12-01T12:58:26.180-03:00  INFO 282381 --- [           main] [175d0e95-e00c-4ef3-a07b-5ae59080c705] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 57ms userId=1 planId=1
2026-12-01T12:58:26.335-03:00  INFO 282381 --- [           main] [abcf2067-a6e6-4908-a4ce-7d7822991eb4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 24ms userId=1 planId=1
2026-12-01T12:58:26.395-03:00  INFO 282381 --- [           main] [25bda86a-908f-41bb-92b1-6ffd63272c33] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/series/{seriesId} 200 54ms userId=1 planId=1
2026-12-01T12:58:26.431-03:00  INFO 282381 --- [           main] [9fdef7d7-017c-4f17-bb60-cb06eb1ad2fd] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/category/{id} 204 34ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#restoredOccurren` - exit 0

```
2026-12-01T12:58:49.794-03:00  WARN 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:58:49.794-03:00  WARN 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:58:49.795-03:00  WARN 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:58:49.795-03:00  WARN 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:58:49.795-03:00  WARN 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:58:49.984-03:00  INFO 282871 --- [           main] [9cd82238-1b60-4253-a71b-97296c48a213] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 313ms userId=1 planId=1
2026-12-01T12:58:50.047-03:00  INFO 282871 --- [           main] [be2a0e10-21c4-4763-b16b-02898e29dbe9] c.l.f.shared.web.RequestLogFilter        : DELETE /api/findraco/plan/{planId}/transaction/{id} 200 51ms userId=1 planId=1
2026-12-01T12:58:50.116-03:00  INFO 282871 --- [           main] [29c03cf2-67b4-4eb0-bb34-b87975672a79] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/trash/{deletionId}/restore 200 66ms userId=1 planId=1
2026-12-01T12:58:50.134-03:00  INFO 282871 --- [           main] [66bc3fc5-3de9-4b26-8269-01d7e0e1f9f4] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#installmentsF` - exit 0

```
2026-12-01T12:59:13.528-03:00  INFO 283348 --- [           main] [4524e38d-899d-46ef-83a7-eb3999961e6c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T12:59:13.662-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:59:13.666-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:59:13.666-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:59:13.667-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:59:13.667-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:59:13.667-03:00  WARN 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:59:13.728-03:00  INFO 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=178
2026-12-01T12:59:13.742-03:00  INFO 283348 --- [           main] [01e764d7-e0bc-46d8-b302-7935ef08d93e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 213ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#recurringOpen` - exit 0

```
2026-12-01T12:59:37.104-03:00  INFO 283836 --- [           main] [65ef151b-9a6a-482a-b4f6-fcc2ff7a190e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 8ms userId=- planId=-
2026-12-01T12:59:37.240-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T12:59:37.243-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T12:59:37.243-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T12:59:37.243-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T12:59:37.244-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:59:37.244-03:00  WARN 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T12:59:37.326-03:00  INFO 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=202
2026-12-01T12:59:37.348-03:00  INFO 283836 --- [           main] [f0b6ac34-5c62-4c41-b4a7-3af95865e190] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 242ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#itemsReachEve` - exit 0

```
2026-12-01T13:00:00.377-03:00  INFO 284308 --- [           main] [8ff58a13-b9e2-4b54-98d8-963804748129] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:00:00.565-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:00:00.568-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:00:00.568-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:00:00.569-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:00:00.569-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:00:00.569-03:00  WARN 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:00:00.641-03:00  INFO 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=238
2026-12-01T13:00:00.658-03:00  INFO 284308 --- [           main] [7774b069-21b2-454d-9478-d62f7e773e37] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 276ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#answerDescrib` - exit 0

```
2026-12-01T13:00:24.420-03:00  INFO 284812 --- [           main] [04965c5e-925f-4e2e-a95d-6845076f6cab] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:00:24.601-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:00:24.604-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:00:24.605-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:00:24.605-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:00:24.605-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:00:24.606-03:00  WARN 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:00:24.664-03:00  INFO 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=ok durationMs=220
2026-12-01T13:00:24.681-03:00  INFO 284812 --- [           main] [715350aa-2a6b-413f-a162-bebbaadfcd3f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 258ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#unknownNamesC` - exit 0

```
2026-12-01T13:00:48.182-03:00  INFO 285302 --- [           main] [1ba6eed5-adad-4745-bc1b-e030e094de9f] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:00:48.203-03:00  INFO 285302 --- [           main] [1ba6eed5-adad-4745-bc1b-e030e094de9f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 147ms userId=- planId=-
2026-12-01T13:00:48.213-03:00  INFO 285302 --- [           main] [46030040-86b6-42c4-a38a-5522fe9d7db7] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:00:48.389-03:00  INFO 285302 --- [           main] [7ceeee58-4593-48fc-8b03-0c65bce4bf32] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=156
2026-12-01T13:00:48.405-03:00  INFO 285302 --- [           main] [7ceeee58-4593-48fc-8b03-0c65bce4bf32] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 190ms userId=- planId=-
2026-12-01T13:00:48.507-03:00  INFO 285302 --- [           main] [cfd96b81-ee48-43f5-a562-69b5580a145f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=41
2026-12-01T13:00:48.508-03:00  INFO 285302 --- [           main] [cfd96b81-ee48-43f5-a562-69b5580a145f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 46ms userId=- planId=-
2026-12-01T13:00:48.533-03:00  INFO 285302 --- [           main] [88c4f800-2785-4182-a2bc-9c2c2c146508] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=19
2026-12-01T13:00:48.534-03:00  INFO 285302 --- [           main] [88c4f800-2785-4182-a2bc-9c2c2c146508] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 24ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#ruleBreakCrea` - exit 0

```
2026-12-01T13:01:11.983-03:00  INFO 285791 --- [           main] [935fcf4b-1ba6-465e-8adc-7f475aa078a8] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 178ms userId=- planId=-
2026-12-01T13:01:12.044-03:00  INFO 285791 --- [           main] [63a4a0e2-5843-4899-bd44-2fb43fe4a5f6] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=12
2026-12-01T13:01:12.045-03:00  INFO 285791 --- [           main] [63a4a0e2-5843-4899-bd44-2fb43fe4a5f6] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 15ms userId=- planId=-
2026-12-01T13:01:12.060-03:00  INFO 285791 --- [           main] [0da6fa85-e27b-495d-aa53-12f03286e9f8] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=12
2026-12-01T13:01:12.061-03:00  INFO 285791 --- [           main] [0da6fa85-e27b-495d-aa53-12f03286e9f8] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 15ms userId=- planId=-
2026-12-01T13:01:12.073-03:00  INFO 285791 --- [           main] [2f054d57-368a-4682-a3d5-cf2629db9784] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=7
2026-12-01T13:01:12.073-03:00  INFO 285791 --- [           main] [2f054d57-368a-4682-a3d5-cf2629db9784] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 11ms userId=- planId=-
2026-12-01T13:01:12.100-03:00  INFO 285791 --- [           main] [52303a44-fd9a-4f41-8695-63ef6c4b4db0] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=1 plan=1 outcome=error durationMs=18
2026-12-01T13:01:12.101-03:00  INFO 285791 --- [           main] [52303a44-fd9a-4f41-8695-63ef6c4b4db0] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 24ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpSeriesToolsIT#viewerIsRefus` - exit 0

```
2026-12-01T13:01:36.274-03:00  INFO 286278 --- [           main] [3b8128bb-e5c8-4f86-a9ac-39f64f651736] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:01:36.412-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:01:36.415-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:01:36.416-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:01:36.416-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:01:36.416-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:01:36.417-03:00  WARN 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:01:36.423-03:00  INFO 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_series user=2 plan=1 outcome=error durationMs=126
2026-12-01T13:01:36.438-03:00  INFO 286278 --- [           main] [8b380045-a3f4-4733-a695-449e15406f2e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 162ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#createStores` - exit 0

```
2026-12-01T13:02:00.475-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#items()
2026-12-01T13:02:00.475-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#participants()
2026-12-01T13:02:00.476-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:02:00.476-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:02:00.476-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:02:00.476-03:00  WARN 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateTransactionRequest#allocations()
2026-12-01T13:02:00.518-03:00  INFO 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=ok durationMs=220
2026-12-01T13:02:00.536-03:00  INFO 286776 --- [           main] [7f0d7ceb-06dc-46e9-9bab-7ed1f09d61da] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 270ms userId=- planId=-
2026-12-01T13:02:00.620-03:00  INFO 286776 --- [           main] [60171444-3e16-409a-bde3-ebb42410e256] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 48ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpCaptureToolsIT#itemsWithNeu` - exit 0

```
2026-12-01T13:02:23.718-03:00  INFO 287357 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:02:23.718-03:00  INFO 287357 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:02:23.719-03:00  INFO 287357 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:02:23.755-03:00  INFO 287357 --- [           main] [] com.lcs.findraco.mcp.McpCaptureToolsIT   : Started McpCaptureToolsIT in 9.183 seconds (process running for 10.559)
2026-12-01T13:02:24.301-03:00  INFO 287357 --- [           main] [7b2c1f3d-3277-419b-a8e3-a37094b5abb6] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:02:24.321-03:00  INFO 287357 --- [           main] [7b2c1f3d-3277-419b-a8e3-a37094b5abb6] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 135ms userId=- planId=-
2026-12-01T13:02:24.332-03:00  INFO 287357 --- [           main] [25201057-6f0e-48c2-aa4f-8dc46f7b3a13] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:02:24.471-03:00  INFO 287357 --- [           main] [749beccd-a8f4-408c-b1d1-2299b3bc37bb] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=create_transaction user=1 plan=1 outcome=error durationMs=116
2026-12-01T13:02:24.484-03:00  INFO 287357 --- [           main] [749beccd-a8f4-408c-b1d1-2299b3bc37bb] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 149ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#itemsReplaceTh` - exit 0

```
2026-12-01T13:02:48.408-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:02:48.408-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:02:48.408-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:02:48.409-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-01T13:02:48.409-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:02:48.409-03:00  WARN 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:02:48.476-03:00  INFO 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=251
2026-12-01T13:02:48.490-03:00  INFO 287887 --- [           main] [f96df44d-5530-4eaa-be17-b76ab911f882] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 283ms userId=- planId=-
2026-12-01T13:02:48.565-03:00  INFO 287887 --- [           main] [85f86120-8537-4724-8d3b-85c2909b26db] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 37ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#removeItemsCle` - exit 0

```
2026-12-01T13:03:12.498-03:00  WARN 288457 --- [           main] [b0d6496c-04dc-45b0-8288-14411c076e00] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:03:12.559-03:00  INFO 288457 --- [           main] [b0d6496c-04dc-45b0-8288-14411c076e00] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=201
2026-12-01T13:03:12.578-03:00  INFO 288457 --- [           main] [b0d6496c-04dc-45b0-8288-14411c076e00] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 235ms userId=- planId=-
2026-12-01T13:03:12.654-03:00  INFO 288457 --- [           main] [e4e29451-d137-4e5a-8c75-902d6e88bf4b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 40ms userId=1 planId=1
2026-12-01T13:03:12.719-03:00  INFO 288457 --- [           main] [230bec34-d9e2-4ec8-8047-2e6c022c466c] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:03:12.720-03:00  INFO 288457 --- [           main] [230bec34-d9e2-4ec8-8047-2e6c022c466c] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 3ms userId=- planId=-
2026-12-01T13:03:12.722-03:00  INFO 288457 --- [           main] [5b0152da-9ce1-477d-baee-b5eff6c7b0a0] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 1ms userId=- planId=-
2026-12-01T13:03:12.738-03:00  INFO 288457 --- [           main] [72eef457-12a9-4c62-9864-fdaf9fb8c6be] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=9
2026-12-01T13:03:12.739-03:00  INFO 288457 --- [           main] [72eef457-12a9-4c62-9864-fdaf9fb8c6be] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 14ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#omittedItemsAr` - exit 0

```
2026-12-01T13:03:36.554-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:03:36.554-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:03:36.554-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: allocations
2026-12-01T13:03:36.555-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:03:36.555-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#allocations()
2026-12-01T13:03:36.555-03:00  WARN 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:03:36.618-03:00  INFO 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=193
2026-12-01T13:03:36.636-03:00  INFO 288934 --- [           main] [d9559150-d3c3-418a-aaba-514163de0a0e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 227ms userId=- planId=-
2026-12-01T13:03:36.716-03:00  INFO 288934 --- [           main] [f751b6fa-a5d1-4973-a954-b89c6354a732] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 43ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#occurrenceWith` - exit 0

```
2026-12-01T13:04:00.619-03:00  WARN 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:04:00.619-03:00  WARN 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#com.lcs.findraco.transaction.request.UpdateTransactionRequest(Long, TransactionType, BigDecimal, String, Integer, LocalDate, LocalDate, SplitMode, List, List, TransactionKind, Long, List, Long)
2026-12-01T13:04:00.619-03:00  WARN 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#participants()
2026-12-01T13:04:00.620-03:00  WARN 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: UpdateTransactionRequest#items()
2026-12-01T13:04:00.663-03:00  INFO 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=102
2026-12-01T13:04:00.679-03:00  INFO 289409 --- [           main] [8acd1ee1-9aa3-4ab6-8f55-21200052281a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 136ms userId=- planId=-
2026-12-01T13:04:00.696-03:00  INFO 289409 --- [           main] [b9717e34-6331-41fa-b8b4-ca2f4d8baade] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:04:00.752-03:00  INFO 289409 --- [           main] [7a5db4b4-5da3-44c8-be39-14759a54f3fa] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:04:00.766-03:00  INFO 289409 --- [           main] [de3b2892-94cd-460f-b997-5b7146d6fd78] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 12ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#thisAndFollowi` - exit 0

```
2026-12-01T13:04:24.916-03:00  INFO 289896 --- [           main] [942362f3-d04c-42c7-adb9-c80ca6507486] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:04:24.937-03:00  INFO 289896 --- [           main] [942362f3-d04c-42c7-adb9-c80ca6507486] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 56ms userId=- planId=-
2026-12-01T13:04:24.946-03:00  INFO 289896 --- [           main] [f895564a-5346-4b97-8148-bdc6e30e2357] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 8ms userId=- planId=-
2026-12-01T13:04:25.130-03:00  INFO 289896 --- [           main] [4b671461-f381-46e9-a091-6071ba6a3a1a] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=166
2026-12-01T13:04:25.145-03:00  INFO 289896 --- [           main] [4b671461-f381-46e9-a091-6071ba6a3a1a] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 197ms userId=- planId=-
2026-12-01T13:04:25.214-03:00  INFO 289896 --- [           main] [740f1998-84bf-4f11-a86c-e446b8516cca] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 15ms userId=1 planId=1
2026-12-01T13:04:25.227-03:00  INFO 289896 --- [           main] [0420c335-be77-41d3-acd4-b42766598f04] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T13:04:25.237-03:00  INFO 289896 --- [           main] [5a1ba324-7b27-4dcf-af42-ee0a6c6a440e] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:04:25.248-03:00  INFO 289896 --- [           main] [fa28e698-f528-4e32-8706-ad5d8014d553] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#allChangesEver` - exit 0

```
2026-12-01T13:04:49.100-03:00  INFO 290389 --- [           main] [2317948e-a9db-427f-bf76-ace314350b90] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 290ms userId=1 planId=1
2026-12-01T13:04:49.168-03:00  INFO 290389 --- [           main] [7f9b3c79-7a81-4a66-b7c1-083a26ac45cd] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:04:49.188-03:00  INFO 290389 --- [           main] [7f9b3c79-7a81-4a66-b7c1-083a26ac45cd] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 54ms userId=- planId=-
2026-12-01T13:04:49.198-03:00  INFO 290389 --- [           main] [bcdf9363-164a-4076-bf70-39468abdd70b] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:04:49.431-03:00  INFO 290389 --- [           main] [e390cb77-c890-45bf-a881-14691ff896b8] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=ok durationMs=212
2026-12-01T13:04:49.446-03:00  INFO 290389 --- [           main] [e390cb77-c890-45bf-a881-14691ff896b8] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 246ms userId=- planId=-
2026-12-01T13:04:49.469-03:00  INFO 290389 --- [           main] [bd7ef2b8-1a88-4da6-8564-f3b81170f67d] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 21ms userId=1 planId=1
2026-12-01T13:04:49.549-03:00  INFO 290389 --- [           main] [30d4c41d-b7a7-4616-a139-d3dd6a0e8c53] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 14ms userId=1 planId=1
2026-12-01T13:04:49.562-03:00  INFO 290389 --- [           main] [8a192459-1f98-46c5-91ab-61c4f7288309] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#scopedRuleBrea` - exit 0

```
2026-12-01T13:05:14.027-03:00  INFO 290878 --- [           main] [497d5185-229d-4a4b-8586-b8a3ef57ded6] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:05:14.053-03:00  INFO 290878 --- [           main] [497d5185-229d-4a4b-8586-b8a3ef57ded6] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 56ms userId=- planId=-
2026-12-01T13:05:14.062-03:00  INFO 290878 --- [           main] [f9a0b8a7-2546-426d-941e-82951fa657fe] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:05:14.185-03:00  INFO 290878 --- [           main] [c01c6591-43a8-4500-87dd-20ab6de480e2] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=update_transaction user=1 plan=1 outcome=error durationMs=107
2026-12-01T13:05:14.199-03:00  INFO 290878 --- [           main] [c01c6591-43a8-4500-87dd-20ab6de480e2] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 136ms userId=- planId=-
2026-12-01T13:05:14.258-03:00  INFO 290878 --- [           main] [71cecccf-f686-4dea-9126-7fa57f375272] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 17ms userId=1 planId=1
2026-12-01T13:05:14.274-03:00  INFO 290878 --- [           main] [91e69de5-7e55-40d7-a1e5-e4c3f84a9e3b] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
2026-12-01T13:05:14.285-03:00  INFO 290878 --- [           main] [ac99dfdd-6285-45f9-b1db-9823304ac99f] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 9ms userId=1 planId=1
2026-12-01T13:05:14.298-03:00  INFO 290878 --- [           main] [bc87fc08-575e-4b76-bb55-3b12f7368150] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction/{id} 200 11ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpReadToolsIT#rowsListItems' ` - exit 0

```
2026-12-01T13:05:36.764-03:00  INFO 291351 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:05:36.764-03:00  INFO 291351 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:05:36.766-03:00  INFO 291351 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:05:36.798-03:00  INFO 291351 --- [           main] [] com.lcs.findraco.mcp.McpReadToolsIT      : Started McpReadToolsIT in 9.224 seconds (process running for 10.512)
2026-12-01T13:05:37.385-03:00  INFO 291351 --- [           main] [4ff09677-7e1a-4e62-bfe2-5b9314320789] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:05:37.405-03:00  INFO 291351 --- [           main] [4ff09677-7e1a-4e62-bfe2-5b9314320789] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 162ms userId=- planId=-
2026-12-01T13:05:37.416-03:00  INFO 291351 --- [           main] [d4c25e76-01c1-4c97-aaca-4f31de31724e] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 7ms userId=- planId=-
2026-12-01T13:05:37.615-03:00  INFO 291351 --- [           main] [02fcad92-3a29-4cc3-8481-ecc36676a73f] c.l.findraco.mcp.service.McpToolRunner   : MCP tool=list_transactions user=1 plan=1 outcome=ok durationMs=184
2026-12-01T13:05:37.632-03:00  INFO 291351 --- [           main] [02fcad92-3a29-4cc3-8481-ecc36676a73f] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 215ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='McpUpdateToolIT#descriptionAsk` - exit 0

```
2026-12-01T13:06:00.829-03:00  INFO 291828 --- [           main] [] o.s.a.m.s.c.a.McpServerAutoConfiguration : Enable completions capabilities
2026-12-01T13:06:00.954-03:00  INFO 291828 --- [           main] [] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-01T13:06:00.954-03:00  INFO 291828 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-01T13:06:00.956-03:00  INFO 291828 --- [           main] [] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-01T13:06:00.988-03:00  INFO 291828 --- [           main] [] com.lcs.findraco.mcp.McpUpdateToolIT     : Started McpUpdateToolIT in 9.421 seconds (process running for 10.784)
2026-12-01T13:06:01.535-03:00  INFO 291828 --- [           main] [b8848f98-e57f-4ffd-a90b-b31e184c6a76] i.m.server.McpAsyncServer                : Client initialize request - Protocol: 2025-06-18, Capabilities: ClientCapabilities[experimental=null, roots=null, sampling=null, elicitation=null, extensions=null], Info: Implementation[name=test, title=null, version=1, description=null, icons=null, websiteUrl=null]
2026-12-01T13:06:01.555-03:00  INFO 291828 --- [           main] [b8848f98-e57f-4ffd-a90b-b31e184c6a76] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 137ms userId=- planId=-
2026-12-01T13:06:01.568-03:00  INFO 291828 --- [           main] [5eebe37f-d3bf-492a-b732-b1d37b511854] c.l.f.shared.web.RequestLogFilter        : POST /mcp 202 9ms userId=- planId=-
2026-12-01T13:06:01.595-03:00  INFO 291828 --- [           main] [2f1a5758-ac4f-4dbc-8655-234fb53d3e66] c.l.f.shared.web.RequestLogFilter        : POST /mcp 200 25ms userId=- planId=-
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`cd backend && JAVA_HOME=$HOME/.jdks/jdk-25.0.5+8 ./mvnw -B -q verify -Dit.test='SeriesItemsIT#occurrencesKeepT` - exit 0

```
2026-12-01T13:06:24.373-03:00  INFO 292307 --- [           main] [] c.l.findraco.transaction.SeriesItemsIT   : Started SeriesItemsIT in 9.286 seconds (process running for 10.551)
2026-12-01T13:06:24.978-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: participants
2026-12-01T13:06:24.981-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#participants()
2026-12-01T13:06:24.982-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:06:24.982-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#com.lcs.findraco.transaction.request.CreateSeriesRequest(TransactionType, BigDecimal, String, Long, RecurrenceMode, LocalDate, Integer, Integer, RecurrenceInterval, LocalDate, SplitMode, List, List, Boolean)
2026-12-01T13:06:24.983-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: items
2026-12-01T13:06:24.983-03:00  WARN 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] o.h.v.i.m.a.CascadingMetaDataBuilder     : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CreateSeriesRequest#items()
2026-12-01T13:06:25.191-03:00  INFO 292307 --- [           main] [eacef39c-6e33-445b-8bab-405560dfe0b4] c.l.f.shared.web.RequestLogFilter        : POST /api/findraco/plan/{planId}/transaction/series 201 325ms userId=1 planId=1
2026-12-01T13:06:25.323-03:00  INFO 292307 --- [           main] [b40d4279-631e-4761-9b8c-e6fb593575e9] c.l.f.shared.web.RequestLogFilter        : GET /api/findraco/plan/{planId}/transaction 200 126ms userId=1 planId=1
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/lcs/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```
