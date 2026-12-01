package com.lcs.findraco.transaction;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.category.controller.CategoryRoutes;
import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.TransactionRoutes;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.service.OpenEndedSeriesTopUpService;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** A series carries line items that every occurrence copies, through creation, top-up, confirmation and trash. */
class SeriesItemsIT extends AbstractIntegrationTest {

    private static final String TX = TransactionRoutes.TRANSACTION;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private OpenEndedSeriesTopUpService topUpService;

    @Test
    void createdSeriesCopiesItemsToEveryOccurrence() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Category leisure = fixtures.aCategory(plan, TransactionType.DEBIT, "Leisure");
        Map<String, Object> body = installments("Sofa", "100.00", today(), 4);
        body.put("items", homeAndLeisure(home, leisure));

        JsonNode created = json(createSeries(plan, owner, body).andExpect(status().isCreated()));

        assertThat(created.get("occurrences")).hasSize(4);
        for (JsonNode occurrence : created.get("occurrences")) {
            assertHomeAndLeisure(fetch(plan, owner, occurrence.get("id").asLong()), home, leisure);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM transaction_items", Long.class))
                .isEqualTo(8);
    }

    @Test
    void topUpCopiesTemplateItems() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Category leisure = fixtures.aCategory(plan, TransactionType.DEBIT, "Leisure");
        Map<String, Object> body = openEnded("Subscription", "100.00", today());
        body.put("items", homeAndLeisure(home, leisure));
        String seriesId = json(createSeries(plan, owner, body).andExpect(status().isCreated()))
                .get("seriesId")
                .asString();
        long before = occurrenceCount(seriesId);

        topUpService.topUp(plan.getId(), today().plusMonths(3));

        List<Long> added = jdbc.queryForList(
                "SELECT id FROM transactions WHERE series_id = ? ORDER BY start_date OFFSET ?",
                Long.class,
                seriesId,
                before);
        assertThat(added).hasSize(3);
        for (long id : added) {
            assertHomeAndLeisure(fetch(plan, owner, id), home, leisure);
        }
    }

    @Test
    void itemsAboveAmountAreRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Map<String, Object> body = installments("Sofa", "100.00", today(), 4);
        // Items fit the purchase as a whole but not one parcel.
        body.put("items", List.of(item("Fabric", "70.00", null), item("Legs", "40.00", null)));

        createSeries(plan, owner, body).andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "items-exceed-amount"));

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM recurrence_definitions", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM transactions", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM recurrence_definition_items", Long.class))
                .isZero();
    }

    @Test
    void confirmBelowItemsIsRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Category leisure = fixtures.aCategory(plan, TransactionType.DEBIT, "Leisure");
        Map<String, Object> body = installments("Bill", "100.00", today(), 3);
        body.put("items", homeAndLeisure(home, leisure));
        JsonNode occurrence = json(createSeries(plan, owner, body).andExpect(status().isCreated()))
                .get("occurrences")
                .get(0);
        long id = occurrence.get("id").asLong();

        Map<String, Object> confirmation = new LinkedHashMap<>();
        confirmation.put("amount", new BigDecimal("90.00"));
        confirmation.put("startDate", occurrence.get("startDate").asString());
        confirmation.put("version", fixtures.transactionVersion(id));
        mockMvc.perform(post(TX + "/{id}/confirm", plan.getId(), id)
                        .with(testAuthHelper.asUser(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(confirmation)))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "items-exceed-amount"));

        JsonNode after = fetch(plan, owner, id);
        assertThat(after.get("amount").decimalValue()).isEqualByComparingTo("100.00");
        assertThat(jdbc.queryForObject("SELECT confirmation FROM transactions WHERE id = ?", String.class, id))
                .isNotEqualTo("CONFIRMED");
        assertHomeAndLeisure(after, home, leisure);
    }

    @Test
    void breakdownCountsOccurrenceItems() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Category leisure = fixtures.aCategory(plan, TransactionType.DEBIT, "Leisure");
        LocalDate start = today().minusMonths(2);
        Map<String, Object> body = bounded("Subscription", "100.00", start, start.plusMonths(2));
        body.put("requiresConfirmation", false);
        body.put("items", homeAndLeisure(home, leisure));
        JsonNode occurrences = json(createSeries(plan, owner, body).andExpect(status().isCreated()))
                .get("occurrences");

        assertThat(occurrences).hasSize(3);
        for (JsonNode occurrence : occurrences) {
            LocalDate date = LocalDate.parse(occurrence.get("startDate").asString());
            JsonNode spending = json(mockMvc.perform(get(CategoryRoutes.CATEGORY + "/spending", plan.getId())
                            .with(testAuthHelper.asUser(owner))
                            .param("startDate", date.minusDays(1).toString())
                            .param("endDate", date.plusDays(1).toString()))
                    .andExpect(status().isOk()));
            assertThat(spent(spending, home.getId())).isEqualByComparingTo("70.00");
            assertThat(spent(spending, leisure.getId())).isEqualByComparingTo("30.00");
        }
    }

    @Test
    void restoredOccurrenceKeepsItems() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category home = fixtures.aCategory(plan, TransactionType.DEBIT, "Home");
        Category leisure = fixtures.aCategory(plan, TransactionType.DEBIT, "Leisure");
        Map<String, Object> body = bounded("Subscription", "100.00", today(), today().plusMonths(3));
        body.put("items", homeAndLeisure(home, leisure));
        long id = json(createSeries(plan, owner, body).andExpect(status().isCreated()))
                .get("occurrences")
                .get(1)
                .get("id")
                .asLong();
        long deletionId = json(mockMvc.perform(
                                delete(TX + "/{id}", plan.getId(), id).with(testAuthHelper.asUser(owner)))
                        .andExpect(status().isOk()))
                .get("deletionId")
                .asLong();

        mockMvc.perform(post(TX + "/trash/{id}/restore", plan.getId(), deletionId)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk());

        assertHomeAndLeisure(fetch(plan, owner, id), home, leisure);
    }

    private static void assertHomeAndLeisure(JsonNode transaction, Category home, Category leisure) {
        JsonNode items = transaction.get("items");
        assertThat(items).hasSize(2);
        assertThat(items.get(0).get("description").asString()).isEqualTo("Internet");
        assertThat(items.get(0).get("amount").decimalValue()).isEqualByComparingTo("70.00");
        assertThat(items.get(0).get("quantity").asInt()).isEqualTo(1);
        assertThat(items.get(0).get("category").get("id").asLong()).isEqualTo(home.getId());
        assertThat(items.get(1).get("description").asString()).isEqualTo("Streaming");
        assertThat(items.get(1).get("amount").decimalValue()).isEqualByComparingTo("30.00");
        assertThat(items.get(1).get("quantity").asInt()).isEqualTo(2);
        assertThat(items.get(1).get("category").get("id").asLong()).isEqualTo(leisure.getId());
    }

    private static List<Map<String, Object>> homeAndLeisure(Category home, Category leisure) {
        Map<String, Object> streaming = item("Streaming", "30.00", leisure);
        streaming.put("quantity", 2);
        return List.of(item("Internet", "70.00", home), streaming);
    }

    private static Map<String, Object> item(String description, String amount, Category category) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("description", description);
        item.put("amount", new BigDecimal(amount));
        if (category != null) {
            item.put("categoryId", category.getId());
        }
        return item;
    }

    private static Map<String, Object> installments(String description, String amount, LocalDate start, int parcels) {
        Map<String, Object> body = base(description, amount, start);
        body.put("mode", "INSTALLMENT");
        body.put("parcelsNumber", parcels);
        return body;
    }

    private static Map<String, Object> bounded(String description, String amount, LocalDate start, LocalDate end) {
        Map<String, Object> body = openEnded(description, amount, start);
        body.put("endDate", end.toString());
        return body;
    }

    private static Map<String, Object> openEnded(String description, String amount, LocalDate start) {
        Map<String, Object> body = base(description, amount, start);
        body.put("mode", "RECURRING");
        body.put("interval", "MONTHLY");
        return body;
    }

    private static Map<String, Object> base(String description, String amount, LocalDate start) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", "DEBIT");
        body.put("amount", new BigDecimal(amount));
        body.put("description", description);
        body.put("startDate", start.toString());
        body.put("splitMode", "EQUAL");
        return body;
    }

    private ResultActions createSeries(Plan plan, User owner, Map<String, Object> body) throws Exception {
        return mockMvc.perform(post(TX + "/series", plan.getId())
                .with(testAuthHelper.asUser(owner))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private JsonNode fetch(Plan plan, User owner, long id) throws Exception {
        return json(mockMvc.perform(get(TX + "/{id}", plan.getId(), id).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk()));
    }

    private long occurrenceCount(String seriesId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM transactions WHERE series_id = ?", Long.class, seriesId);
    }

    private JsonNode json(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private static BigDecimal spent(JsonNode trees, long categoryId) {
        for (JsonNode node : trees) {
            if (node.get("categoryId").asLong() == categoryId) {
                return node.get("spent").decimalValue();
            }
        }
        throw new AssertionError("No spending row for category " + categoryId);
    }
}
