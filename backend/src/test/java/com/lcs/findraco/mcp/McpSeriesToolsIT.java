package com.lcs.findraco.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.support.AbstractMcpIntegrationTest;
import com.lcs.findraco.support.McpClient;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** {@code create_series}, through {@code /mcp}, checked against what the database holds afterwards. */
class McpSeriesToolsIT extends AbstractMcpIntegrationTest {

    private long transactions() {
        return jdbc.queryForObject("SELECT count(*) FROM transactions", Long.class);
    }

    private long definitions() {
        return jdbc.queryForObject("SELECT count(*) FROM recurrence_definitions", Long.class);
    }

    private static Map<String, Object> installments(String description, int parcels) {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("type", "DEBIT");
        arguments.put("amount", 30);
        arguments.put("description", description);
        arguments.put("mode", "INSTALLMENT");
        arguments.put("parcels", parcels);
        return arguments;
    }

    @Test
    void installmentsFromCurrentParcel() throws Exception {
        User user = userIn("UTC");
        plan(user, "Home", true);
        LocalDate start = today().plusDays(2);
        Map<String, Object> arguments = installments("Phone", 10);
        arguments.put("currentParcel", 4);
        arguments.put("startDate", start.toString());

        clientOf(user).callJson("create_series", arguments);

        List<String> descriptions =
                jdbc.queryForList("SELECT description FROM transactions ORDER BY start_date, id", String.class);
        assertThat(descriptions)
                .containsExactly(
                        "Phone (4/10)",
                        "Phone (5/10)",
                        "Phone (6/10)",
                        "Phone (7/10)",
                        "Phone (8/10)",
                        "Phone (9/10)",
                        "Phone (10/10)");
        assertThat(jdbc.queryForList("SELECT start_date FROM transactions ORDER BY start_date", LocalDate.class))
                .first()
                .isEqualTo(start);
        assertThat(jdbc.queryForObject("SELECT DISTINCT amount FROM transactions", BigDecimal.class))
                .isEqualByComparingTo("30.00");
        assertThat(definitions()).isEqualTo(1);
    }

    @Test
    void recurringOpenEnded() throws Exception {
        User user = userIn("UTC");
        plan(user, "Home", true);

        JsonNode created = clientOf(user)
                .callJson(
                        "create_series",
                        Map.of("type", "DEBIT", "amount", 40, "description", "Streaming", "mode", "RECURRING"));

        assertThat(created.path("mode").asString()).isEqualTo("RECURRING");
        assertThat(created.path("lastDate").isNull()).isTrue();
        assertThat(jdbc.queryForObject("SELECT mode FROM recurrence_definitions", String.class))
                .isEqualTo("RECURRING");
        assertThat(jdbc.queryForObject("SELECT end_date FROM recurrence_definitions", LocalDate.class))
                .isNull();
        assertThat(transactions()).isGreaterThan(1);
        assertThat(created.path("count").asLong()).isEqualTo(transactions());
        assertThat(jdbc.queryForList("SELECT DISTINCT description FROM transactions", String.class))
                .containsExactly("Streaming");
    }

    @Test
    void itemsReachEveryOccurrence() throws Exception {
        User user = userIn("UTC");
        Plan plan = plan(user, "Home", true);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Map<String, Object> arguments = installments("Internet", 3);
        arguments.put(
                "items",
                List.of(
                        Map.of("description", "Link", "amount", 20, "category", "home"),
                        Map.of("description", "Router", "amount", 5, "quantity", 2)));

        clientOf(user).callJson("create_series", arguments);

        assertThat(transactions()).isEqualTo(3);
        List<Long> counts =
                jdbc.queryForList("SELECT count(*) FROM transaction_items GROUP BY transaction_id", Long.class);
        assertThat(counts).containsExactly(2L, 2L, 2L);
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transaction_items WHERE category_id = ?", Long.class, home.getId()))
                .isEqualTo(3);
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transaction_items WHERE quantity = 2 AND description = 'Router'",
                        Long.class))
                .isEqualTo(3);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recurrence_definition_items", Long.class))
                .isEqualTo(2);
    }

    @Test
    void answerDescribesTheSeries() throws Exception {
        User user = userIn("UTC");
        Plan plan = plan(user, "Home", true);
        fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        LocalDate start = today().plusDays(1);
        Map<String, Object> arguments = installments("Internet", 4);
        arguments.put("startDate", start.toString());
        arguments.put("items", List.of(Map.of("description", "Link", "amount", 20, "category", "Home")));

        JsonNode created = clientOf(user).callJson("create_series", arguments);

        assertThat(created.path("plan").asString()).isEqualTo("Home");
        assertThat(created.path("description").asString()).isEqualTo("Internet");
        assertThat(created.path("amount").decimalValue()).isEqualByComparingTo("30.00");
        assertThat(created.path("mode").asString()).isEqualTo("INSTALLMENT");
        assertThat(created.path("firstDate").asString()).isEqualTo(start.toString());
        assertThat(created.path("lastDate").asString())
                .isEqualTo(start.plusMonths(3).toString());
        assertThat(created.path("count").asInt()).isEqualTo(4);
        assertThat(created.path("items")).hasSize(1);
        assertThat(created.path("items").get(0).path("description").asString()).isEqualTo("Link");
        assertThat(created.path("items").get(0).path("amount").decimalValue()).isEqualByComparingTo("20.00");
        assertThat(created.path("items").get(0).path("category").asString()).isEqualTo("Home");
    }

    @Test
    void unknownNamesCreateNothing() throws Exception {
        User user = userIn("UTC");
        Plan plan = plan(user, "Home", true);
        fixtures.aCategory(plan, TransactionType.DEBIT, "Food");
        McpClient client = clientOf(user);

        Map<String, Object> category = installments("Phone", 3);
        category.put("category", "Leisure");
        assertThat(errorText(client.callTool("create_series", category))).contains("No category", "Food");

        Map<String, Object> member = installments("Phone", 3);
        member.put("attributedTo", List.of("Nobody"));
        assertThat(errorText(client.callTool("create_series", member))).contains("No member or contact", "Nobody");

        Map<String, Object> itemCategory = installments("Phone", 3);
        itemCategory.put("items", List.of(Map.of("description", "Case", "amount", 5, "category", "Leisure")));
        assertThat(errorText(client.callTool("create_series", itemCategory))).contains("No category", "Food");

        assertThat(transactions()).isZero();
        assertThat(definitions()).isZero();
    }

    @Test
    void ruleBreakCreatesNothing() throws Exception {
        User user = userIn("UTC");
        plan(user, "Home", true);
        McpClient client = clientOf(user);

        Map<String, Object> tooFew = installments("Phone", 1);
        assertThat(errorText(client.callTool("create_series", tooFew))).contains("Parcels number must be at least 2");

        Map<String, Object> tooMany = installments("Phone", 121);
        assertThat(errorText(client.callTool("create_series", tooMany))).contains("cannot exceed 120");

        Map<String, Object> pastTheEnd = installments("Phone", 5);
        pastTheEnd.put("currentParcel", 6);
        assertThat(errorText(client.callTool("create_series", pastTheEnd))).contains("Current parcel must be between");

        Map<String, Object> endBeforeStart = new HashMap<>();
        endBeforeStart.put("type", "DEBIT");
        endBeforeStart.put("amount", 40);
        endBeforeStart.put("description", "Streaming");
        endBeforeStart.put("mode", "RECURRING");
        endBeforeStart.put("startDate", "2026-06-10");
        endBeforeStart.put("endDate", "2026-05-10");
        assertThat(errorText(client.callTool("create_series", endBeforeStart)))
                .contains("Start date cannot be after end date");

        Map<String, Object> itemsAbove = installments("Phone", 3);
        itemsAbove.put("items", List.of(Map.of("description", "Case", "amount", 31)));
        assertThat(errorText(client.callTool("create_series", itemsAbove)))
                .contains("Items total cannot exceed the transaction amount");

        assertThat(transactions()).isZero();
        assertThat(definitions()).isZero();
    }

    @Test
    void viewerIsRefused() throws Exception {
        User owner = userIn("UTC");
        User viewer = fixtures.aUser();
        Plan plan = plan(owner, "Home", true);
        fixtures.addMember(plan, viewer, PlanRole.VIEWER);
        plan(viewer, "Mine", true);
        Map<String, Object> arguments = installments("Phone", 3);
        arguments.put("plan", plan.getId().toString());

        String error = errorText(clientOf(viewer).callTool("create_series", arguments));

        assertThat(error).contains("Viewers cannot create");
        assertThat(transactions()).isZero();
        assertThat(definitions()).isZero();
    }
}
