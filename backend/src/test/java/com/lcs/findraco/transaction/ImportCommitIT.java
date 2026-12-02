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
import com.lcs.findraco.transaction.model.ItemDraft;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.model.TransactionKind;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves the commit of a draft: the chosen rows become transactions of one batch, a link confirms the existing
 * transaction instead of adding one, what changed since the review is settled, a failed commit stores nothing, and two
 * members committing the same file store each bank row once.
 */
class ImportCommitIT extends AbstractIntegrationTest {

    private static final LocalDate BANK_DAY = LocalDate.of(2026, 7, 15);

    private static final String STATEMENT = """
            date,amount,id,description
            15/07/2026,-50.00,nu-1,Uber trip
            16/07/2026,-1500.00,nu-2,Pagamento de fatura
            17/07/2026,-20.00,nu-3,Coffee
            """;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void commitCreatesChosenRows() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category transport = fixtures.aCategory(plan, TransactionType.DEBIT, "Transport");
        JsonNode draft = open(plan, owner, STATEMENT);
        change(plan, owner, rowId(draft, 0), "IMPORT", "Uber to work", transport.getId(), owner, livia);
        change(plan, owner, rowId(draft, 2), "IGNORE", "Coffee", null, owner);

        commit(plan, owner).andExpect(status().isOk());

        List<Transaction> stored = transactionRepository.findAllByPlan(plan);
        assertThat(stored).hasSize(2);
        Transaction uber = bySourceRef(stored, "nu-1");
        assertThat(uber.getDescription()).isEqualTo("Uber to work");
        assertThat(uber.getCategory().getId()).isEqualTo(transport.getId());
        assertThat(uber.getType()).isEqualTo(TransactionType.DEBIT);
        assertThat(uber.getAmount()).isEqualByComparingTo("50.00");
        assertThat(uber.getStartDate()).isEqualTo(BANK_DAY);
        assertThat(uber.getSourceText()).isEqualTo("Uber trip");
        assertThat(uber.getCreatedBy().getId()).isEqualTo(owner.getId());
        assertThat(jdbc.queryForList(
                        "SELECT member_user_id FROM transaction_participants WHERE transaction_id = ? ORDER BY 1",
                        Long.class,
                        uber.getId()))
                .containsExactlyInAnyOrder(owner.getId(), livia.getId());
        Transaction bill = bySourceRef(stored, "nu-2");
        assertThat(bill.getKind()).isEqualTo(TransactionKind.CARD_BILL_PAYMENT);
        assertThat(bill.getCategory()).isNull();

        Map<String, Object> batch = jdbc.queryForMap("SELECT * FROM import_batches");
        assertThat(batch.get("file_name")).isEqualTo("nubank.csv");
        assertThat(batch.get("user_id")).isEqualTo(owner.getId());
        assertThat(batch.get("created_count")).isEqualTo(2);
        assertThat(batch.get("linked_count")).isEqualTo(0);
        assertThat(batch.get("ignored_count")).isEqualTo(1);
        assertThat(jdbc.queryForList(
                        "SELECT import_batch_id FROM transactions WHERE plan_id = ?", Long.class, plan.getId()))
                .containsOnly(((Number) batch.get("id")).longValue());
    }

    @Test
    void commitAnswersCounts() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction forecast = existing(plan, owner, "Electricity", "50.00", BANK_DAY.plusDays(1));
        JsonNode draft = open(plan, owner, STATEMENT + "18/07/2026,-9.00,nu-1,Repeated reference\n");
        change(plan, owner, rowId(draft, 2), "IGNORE", "Coffee", null, owner);

        commit(plan, owner)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.linked").value(1))
                .andExpect(jsonPath("$.ignored").value(2));

        mockMvc.perform(get(TransactionRoutes.TRANSACTION, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
        assertThat(transactionRepository
                        .findById(forecast.getId())
                        .orElseThrow()
                        .getSourceRef())
                .isEqualTo("nu-1");
    }

    @Test
    void linkKeepsTransactionAndStoresBankReference() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category bills = fixtures.aCategory(plan, TransactionType.DEBIT, "Bills");
        TransactionDetails details = new TransactionDetails(
                bills, TransactionType.DEBIT, new BigDecimal("50.00"), "Electricity", BANK_DAY.plusDays(2), null, null);
        Transaction forecast = fixtures.aTransaction(new TransactionDraft(
                plan,
                owner,
                details,
                SplitMode.EQUAL,
                List.of(new Share(owner, null), new Share(livia, null)),
                List.of(new ItemDraft("Base fee", new BigDecimal("20.00"), 1, bills)),
                null,
                null));
        open(plan, owner, "date,amount,id,description\n15/07/2026,-50.00,nu-1,Pix ENEL\n");

        commit(plan, owner).andExpect(jsonPath("$.linked").value(1));

        JsonNode linked = objectMapper.readTree(
                mockMvc.perform(get(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), forecast.getId())
                                .with(testAuthHelper.asUser(owner)))
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
        assertThat(linked.get("description").asString()).isEqualTo("Electricity");
        assertThat(linked.get("category").get("id").asLong()).isEqualTo(bills.getId());
        assertThat(linked.get("amount").decimalValue()).isEqualByComparingTo("50.00");
        assertThat(linked.get("items")).hasSize(1);
        assertThat(linked.get("items").get(0).get("description").asString()).isEqualTo("Base fee");
        assertThat(linked.get("participants")).hasSize(2);
        Transaction stored = transactionRepository.findById(forecast.getId()).orElseThrow();
        assertThat(stored.getSourceRef()).isEqualTo("nu-1");
        assertThat(stored.getSourceText()).isEqualTo("Pix ENEL");
        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(1);
    }

    @Test
    void linkConfirmsForecastWithBankDate() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        // A new series waits for a member's confirmation: its first occurrence is pending, not actual.
        JsonNode series =
                objectMapper.readTree(mockMvc.perform(post(TransactionRoutes.TRANSACTION + "/series", plan.getId())
                                .with(testAuthHelper.asUser(owner))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(Map.of(
                                        "type", "DEBIT",
                                        "amount", "120.00",
                                        "description", "Electricity",
                                        "mode", "INSTALLMENT",
                                        "startDate", "2026-07-17",
                                        "parcelsNumber", 2,
                                        "splitMode", "EQUAL"))))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
        JsonNode occurrence = series.get("occurrences").get(0);
        long id = occurrence.get("id").asLong();
        assertThat(occurrence.get("status").asString()).isEqualTo("PENDING");
        String amount = occurrence.get("amount").decimalValue().toPlainString();
        open(plan, owner, "date,amount,id,description\n15/07/2026,-" + amount + ",nu-1,Pix ENEL\n");

        commit(plan, owner).andExpect(jsonPath("$.linked").value(1));

        mockMvc.perform(get(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), id)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(jsonPath("$.status").value("ACTUAL"))
                .andExpect(jsonPath("$.startDate").value("2026-07-15"));
    }

    @Test
    void switchedLinkImportsAsNew() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction forecast = existing(plan, owner, "Electricity", "50.00", BANK_DAY.plusDays(2));
        JsonNode draft = open(plan, owner, "date,amount,id,description\n15/07/2026,-50.00,nu-1,Pix ENEL\n");
        assertThat(draft.get("rows").get(0).get("action").asString()).isEqualTo("LINK");
        change(plan, owner, rowId(draft, 0), "IMPORT", "Pix ENEL", null, owner);

        commit(plan, owner)
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.linked").value(0));

        List<Transaction> stored = transactionRepository.findAllByPlan(plan);
        assertThat(stored).hasSize(2);
        assertThat(bySourceRef(stored, "nu-1").getId()).isNotEqualTo(forecast.getId());
        Transaction untouched = transactionRepository.findById(forecast.getId()).orElseThrow();
        assertThat(untouched.getSourceRef()).isNull();
        assertThat(untouched.getStartDate()).isEqualTo(BANK_DAY.plusDays(2));
        assertThat(untouched.getVersion()).isEqualTo(forecast.getVersion());
    }

    @Test
    void goneTargetImportsAsNew() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction forecast = existing(plan, owner, "Electricity", "50.00", BANK_DAY.plusDays(2));
        JsonNode draft = open(plan, owner, "date,amount,id,description\n15/07/2026,-50.00,nu-1,Pix ENEL\n");
        assertThat(draft.get("rows").get(0).get("linkTransactionId").asLong()).isEqualTo(forecast.getId());
        mockMvc.perform(delete(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), forecast.getId())
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk());

        commit(plan, owner)
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.linked").value(0));

        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(2);
        assertThat(transactionRepository
                        .findById(forecast.getId())
                        .orElseThrow()
                        .getSourceRef())
                .isNull();
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transactions WHERE source_ref = 'nu-1' AND deletion_id IS NULL",
                        Long.class))
                .isEqualTo(1);
    }

    @Test
    void targetLinkedByAnotherCommitImportsAsNew() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User editor = fixtures.aUser();
        fixtures.addMember(plan, editor, PlanRole.EDITOR);
        Transaction forecast = existing(plan, owner, "Electricity", "50.00", BANK_DAY.plusDays(2));
        JsonNode ownerDraft = open(plan, owner, "date,amount,id,description\n15/07/2026,-50.00,nu-1,Pix ENEL\n");
        JsonNode editorDraft = open(plan, editor, "date,amount,id,description\n15/07/2026,-50.00,nu-2,Pix ENEL\n");
        assertThat(ownerDraft.get("rows").get(0).get("linkTransactionId").asLong())
                .isEqualTo(forecast.getId());
        assertThat(editorDraft.get("rows").get(0).get("linkTransactionId").asLong())
                .isEqualTo(forecast.getId());

        commit(plan, owner).andExpect(jsonPath("$.linked").value(1));
        commit(plan, editor)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.linked").value(0));

        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(2);
        assertThat(transactionRepository
                        .findById(forecast.getId())
                        .orElseThrow()
                        .getSourceRef())
                .isEqualTo("nu-1");
    }

    @Test
    void commitDeletesDraft() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        open(plan, owner, STATEMENT);

        commit(plan, owner).andExpect(status().isOk());

        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_drafts", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_draft_rows", Long.class))
                .isZero();
    }

    @Test
    void failedCommitKeepsDraft() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User leaver = fixtures.aUser();
        fixtures.addMember(plan, leaver, PlanRole.EDITOR);
        Transaction forecast = existing(plan, owner, "Electricity", "50.00", BANK_DAY.plusDays(2));
        JsonNode draft = open(plan, owner, """
                date,amount,id,description
                15/07/2026,-50.00,nu-1,Pix ENEL
                16/07/2026,-20.00,nu-2,Coffee
                """);
        assertThat(draft.get("rows").get(0).get("action").asString()).isEqualTo("LINK");
        change(plan, owner, rowId(draft, 1), "IMPORT", "Coffee", null, leaver);
        jdbc.update("DELETE FROM plan_memberships WHERE plan_id = ? AND user_id = ?", plan.getId(), leaver.getId());

        commit(plan, owner).andExpect(status().isUnprocessableContent());

        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(1);
        assertThat(transactionRepository
                        .findById(forecast.getId())
                        .orElseThrow()
                        .getSourceRef())
                .isNull();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_batches", Long.class))
                .isZero();
        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows.length()").value(2));
    }

    @Test
    void concurrentCommitsStoreEachRowOnce() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User editor = fixtures.aUser();
        fixtures.addMember(plan, editor, PlanRole.EDITOR);
        StringBuilder csv = new StringBuilder("date,amount,id,description\n");
        for (int i = 1; i <= 30; i++) {
            csv.append("15/07/2026,-%d.00,nu-%d,Row %d\n".formatted(i, i, i));
        }
        open(plan, owner, csv.toString());
        open(plan, editor, csv.toString());
        CountDownLatch go = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> first = pool.submit(() -> committedBy(plan, owner, go));
            Future<Integer> second = pool.submit(() -> committedBy(plan, editor, go));
            go.countDown();

            assertThat(first.get(30, TimeUnit.SECONDS) + second.get(30, TimeUnit.SECONDS))
                    .as("rows created by the two commits together")
                    .isEqualTo(30);
        } finally {
            pool.shutdownNow();
        }

        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(30);
    }

    @Test
    void formerMemberCannotCommit() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User leaver = fixtures.aUser();
        fixtures.addMember(plan, leaver, PlanRole.EDITOR);
        open(plan, leaver, STATEMENT);
        jdbc.update("DELETE FROM plan_memberships WHERE plan_id = ? AND user_id = ?", plan.getId(), leaver.getId());

        commit(plan, leaver).andExpect(status().isNotFound());

        assertThat(transactionRepository.findAllByPlan(plan)).isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_batches", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_drafts", Long.class))
                .isEqualTo(1);
    }

    private int committedBy(Plan plan, User caller, CountDownLatch go) throws Exception {
        go.await();
        return objectMapper
                .readTree(commit(plan, caller)
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .get("created")
                .asInt();
    }

    private static Transaction bySourceRef(List<Transaction> rows, String sourceRef) {
        return rows.stream()
                .filter(row -> sourceRef.equals(row.getSourceRef()))
                .findFirst()
                .orElseThrow();
    }

    private Transaction existing(Plan plan, User owner, String description, String amount, LocalDate date) {
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal(amount), description, date, null, null);
        return fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), null, null));
    }

    private ResultActions commit(Plan plan, User caller) throws Exception {
        return mockMvc.perform(
                post(ImportRoutes.DRAFT + "/commit", plan.getId()).with(testAuthHelper.asUser(caller)));
    }

    private void change(
            Plan plan, User caller, long rowId, String action, String description, Long categoryId, User... people)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("action", action);
        body.put("description", description);
        body.put("categoryId", categoryId);
        body.put(
                "people",
                Arrays.stream(people)
                        .map(person -> Map.of("memberId", person.getId()))
                        .toList());
        mockMvc.perform(patch(ImportRoutes.DRAFT + "/rows/{rowId}", plan.getId(), rowId)
                        .with(testAuthHelper.asUser(caller))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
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

    private static long rowId(JsonNode draft, int index) {
        return draft.get("rows").get(index).get("id").asLong();
    }
}
