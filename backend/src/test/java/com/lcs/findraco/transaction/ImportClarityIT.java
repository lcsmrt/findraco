package com.lcs.findraco.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.transaction.controller.TransactionRoutes;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves what the review tells before confirming: a row answers the transaction it links apart from the bank text, a
 * new row lists the recorded transactions of the same amount 4 to 30 days away without ever linking one itself, the
 * member can choose one, and a statement with no movements is refused.
 */
class ImportClarityIT extends AbstractIntegrationTest {

    private static final LocalDate BANK_DAY = LocalDate.of(2026, 11, 14);
    private static final String HEADER = "date,amount,id,description\n";
    private static final String ROW = "14/11/2026,-6.66,nu-1,Pix Michael\n";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void linkedRowCarriesTheRecordedTransaction() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category bills = fixtures.aCategory(plan, TransactionType.DEBIT, "Bills");
        Transaction recorded = existing(plan, owner, "Electricity", "6.66", BANK_DAY.plusDays(1), bills, owner, livia);

        JsonNode row = open(plan, owner, HEADER + ROW).get("rows").get(0);

        assertThat(row.get("action").asString()).isEqualTo("LINK");
        assertThat(row.get("sourceText").asString()).isEqualTo("Pix Michael");
        JsonNode linked = row.get("linked");
        assertThat(linked.get("id").asLong()).isEqualTo(recorded.getId());
        assertThat(linked.get("description").asString()).isEqualTo("Electricity");
        assertThat(linked.get("date").asString()).isEqualTo("2026-11-15");
        assertThat(linked.get("category").get("description").asString()).isEqualTo("Bills");
        assertThat(linked.get("status").asString()).isEqualTo("ACTUAL");
        assertThat(names(linked.get("people"))).containsExactlyInAnyOrder(owner.getName(), livia.getName());

        JsonNode fetched = fetch(plan, owner).get("rows").get(0);
        assertThat(fetched.get("linked").get("id").asLong()).isEqualTo(recorded.getId());
    }

    @Test
    void distantSameAmountIsANearMatch() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction fifteenDays = existing(plan, owner, "Pagamento de Michael", "6.66", BANK_DAY.plusDays(15));
        Transaction fourDays = existing(plan, owner, "four days", "6.66", BANK_DAY.minusDays(4));
        existing(plan, owner, "three days", "6.66", BANK_DAY.plusDays(3));
        existing(plan, owner, "thirty one days", "6.66", BANK_DAY.plusDays(31));
        existing(plan, owner, "other amount", "6.67", BANK_DAY.plusDays(15));
        existing(plan, owner, "other type", "6.66", BANK_DAY.plusDays(15), TransactionType.CREDIT);
        existing(plan, owner, "has a bank reference", "6.66", BANK_DAY.plusDays(15), "nu-other");
        Transaction trashed = existing(plan, owner, "trashed", "6.66", BANK_DAY.plusDays(15));
        mockMvc.perform(delete(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), trashed.getId())
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk());

        JsonNode row = open(plan, owner, HEADER + ROW).get("rows").get(0);

        assertThat(row.get("action").asString()).isEqualTo("LINK");
        assertThat(ids(row.get("nearMatches"))).containsExactly(fourDays.getId(), fifteenDays.getId());
        assertThat(row.get("nearMatches").get(1).get("description").asString()).isEqualTo("Pagamento de Michael");
        assertThat(row.get("nearMatches").get(1).get("date").asString()).isEqualTo("2026-11-29");
    }

    @Test
    void nearMatchIsNeverLinkedAlone() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        existing(plan, owner, "Pagamento de Michael", "6.66", BANK_DAY.plusDays(15));

        JsonNode row = open(plan, owner, HEADER + ROW).get("rows").get(0);

        assertThat(row.get("action").asString()).isEqualTo("IMPORT");
        assertThat(row.get("linkTransactionId").isNull()).isTrue();
        assertThat(row.get("linked").isNull()).isTrue();
        assertThat(row.get("nearMatches")).hasSize(1);
        JsonNode fetched = fetch(plan, owner).get("rows").get(0);
        assertThat(fetched.get("action").asString()).isEqualTo("IMPORT");
        assertThat(fetched.get("linkTransactionId").isNull()).isTrue();
    }

    @Test
    void nearMatchesAreTheThreeClosest() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction twenty = existing(plan, owner, "d20", "6.66", BANK_DAY.plusDays(20));
        Transaction ten = existing(plan, owner, "d10", "6.66", BANK_DAY.plusDays(10));
        Transaction thirty = existing(plan, owner, "d30", "6.66", BANK_DAY.plusDays(30));
        Transaction five = existing(plan, owner, "d5", "6.66", BANK_DAY.minusDays(5));

        JsonNode row = open(plan, owner, HEADER + ROW).get("rows").get(0);

        assertThat(ids(row.get("nearMatches"))).containsExactly(five.getId(), ten.getId(), twenty.getId());
        assertThat(ids(row.get("nearMatches"))).doesNotContain(thirty.getId());
    }

    @Test
    void nearMatchesSkipTheTargetOfAnotherRow() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction five = existing(plan, owner, "d5", "6.66", BANK_DAY.plusDays(5));
        Transaction ten = existing(plan, owner, "d10", "6.66", BANK_DAY.plusDays(10));
        Transaction twenty = existing(plan, owner, "d20", "6.66", BANK_DAY.plusDays(20));
        Transaction twentyFive = existing(plan, owner, "d25", "6.66", BANK_DAY.plusDays(25));

        JsonNode draft = open(plan, owner, HEADER + ROW + "19/11/2026,-6.66,nu-2,Pix Outro\n");

        JsonNode first = draft.get("rows").get(0);
        assertThat(draft.get("rows").get(1).get("linked").get("id").asLong()).isEqualTo(five.getId());
        assertThat(ids(first.get("nearMatches"))).containsExactly(ten.getId(), twenty.getId(), twentyFive.getId());
    }

    @Test
    void nearMatchLinkedElsewhereImportsAsNew() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction near = existing(plan, owner, "Pagamento de Michael", "6.66", BANK_DAY.plusDays(15));
        JsonNode draft = open(plan, owner, HEADER + ROW);
        change(plan, owner, rowId(draft, 0), "LINK", near.getId()).andExpect(status().isOk());
        jdbc.update("UPDATE transactions SET source_ref = 'nu-elsewhere' WHERE id = ?", near.getId());

        postTo(plan, owner, ImportRoutes.DRAFT + "/commit")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.linked").value(0));
    }

    @Test
    void nearMatchIsOfferedAgain() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction near = existing(plan, owner, "Pagamento de Michael", "6.66", BANK_DAY.plusDays(15));
        JsonNode draft = open(plan, owner, HEADER + ROW);
        change(plan, owner, rowId(draft, 0), "LINK", near.getId()).andExpect(status().isOk());

        JsonNode back = objectMapper.readTree(change(plan, owner, rowId(draft, 0), "IMPORT", null)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());

        assertThat(back.get("action").asString()).isEqualTo("IMPORT");
        assertThat(back.get("linked").isNull()).isTrue();
        assertThat(ids(back.get("nearMatches"))).containsExactly(near.getId());
    }

    @Test
    void chosenNearMatchIsLinked() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction near = existing(plan, owner, "Pagamento de Michael", "6.66", BANK_DAY.plusDays(15));
        existing(plan, owner, "Unrelated far one", "6.66", BANK_DAY.plusDays(40));
        JsonNode draft = open(plan, owner, HEADER + ROW);

        JsonNode chosen = objectMapper.readTree(change(plan, owner, rowId(draft, 0), "LINK", near.getId())
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
        assertThat(chosen.get("action").asString()).isEqualTo("LINK");
        assertThat(chosen.get("linked").get("id").asLong()).isEqualTo(near.getId());

        postTo(plan, owner, ImportRoutes.DRAFT + "/commit")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(0))
                .andExpect(jsonPath("$.linked").value(1));
        Transaction stored = transactionRepository.findById(near.getId()).orElseThrow();
        assertThat(stored.getStartDate()).isEqualTo(BANK_DAY);
        assertThat(stored.getSourceRef()).isEqualTo("nu-1");
    }

    @Test
    void emptyStatementIsRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", HEADER.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("urn:findraco:problem:import-file-empty"));

        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isNotFound());
    }

    private Transaction existing(
            Plan plan,
            User owner,
            String description,
            String amount,
            LocalDate date,
            Category category,
            User... people) {
        return record(plan, owner, description, amount, TransactionType.DEBIT, date, category, null, people);
    }

    private Transaction existing(Plan plan, User owner, String description, String amount, LocalDate date) {
        return record(plan, owner, description, amount, TransactionType.DEBIT, date, null, null, owner);
    }

    private Transaction existing(
            Plan plan, User owner, String description, String amount, LocalDate date, TransactionType type) {
        return record(plan, owner, description, amount, type, date, null, null, owner);
    }

    private Transaction existing(
            Plan plan, User owner, String description, String amount, LocalDate date, String sourceRef) {
        return record(plan, owner, description, amount, TransactionType.DEBIT, date, null, sourceRef, owner);
    }

    private Transaction record(
            Plan plan,
            User owner,
            String description,
            String amount,
            TransactionType type,
            LocalDate date,
            Category category,
            String sourceRef,
            User... people) {
        TransactionDetails details =
                new TransactionDetails(category, type, new BigDecimal(amount), description, date, null, null);
        List<Share> shares = new ArrayList<>();
        for (User person : people) {
            shares.add(new Share(person, null));
        }
        return fixtures.aTransaction(
                new TransactionDraft(plan, owner, details, SplitMode.EQUAL, shares, List.of(), sourceRef, null));
    }

    private static List<Long> ids(JsonNode candidates) {
        List<Long> ids = new ArrayList<>();
        candidates.forEach(candidate -> ids.add(candidate.get("id").asLong()));
        return ids;
    }

    private static List<String> names(JsonNode people) {
        List<String> names = new ArrayList<>();
        people.forEach(person -> names.add(person.get("name").asString()));
        return names;
    }

    private ResultActions change(Plan plan, User caller, long rowId, String action, Long linkId) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("action", action);
        body.put("description", "Pix Michael");
        body.put("people", List.of(Map.of("memberId", caller.getId())));
        body.put("linkTransactionId", linkId);
        return mockMvc.perform(patch(ImportRoutes.DRAFT + "/rows/{rowId}", plan.getId(), rowId)
                .with(testAuthHelper.asUser(caller))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private ResultActions postTo(Plan plan, User caller, String route) throws Exception {
        return mockMvc.perform(post(route, plan.getId()).with(testAuthHelper.asUser(caller)));
    }

    private JsonNode open(Plan plan, User caller, String csv) throws Exception {
        return objectMapper.readTree(mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(caller)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    private JsonNode fetch(Plan plan, User caller) throws Exception {
        return objectMapper.readTree(
                mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(caller)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
    }

    private static long rowId(JsonNode draft, int index) {
        return draft.get("rows").get(index).get("id").asLong();
    }
}
