package com.lcs.findraco.transaction;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves the past imports and their undo: the list says who imported what, an undo trashes what the batch created as
 * one entry and gives each linked transaction back, keeps what a member edited since, happens once, and the trash
 * entry restores as any other.
 */
class ImportUndoIT extends AbstractIntegrationTest {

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
    void pastImportsAreListed() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User editor = fixtures.aUser();
        editor.setName("Lívia");
        fixtures.addMember(plan, editor, PlanRole.EDITOR);
        importFile(plan, owner, "first.csv", "date,amount,id,description\n15/07/2026,-50.00,nu-1,Uber trip\n");
        importFile(plan, editor, "second.csv", STATEMENT.replace("nu-1", "nu-9"));

        JsonNode list =
                body(mockMvc.perform(get(ImportRoutes.IMPORTS, plan.getId()).with(testAuthHelper.asUser(owner))));

        JsonNode content = list.get("content");
        assertThat(content).hasSize(2);
        assertThat(content.get(0).get("fileName").asString()).isEqualTo("second.csv");
        assertThat(content.get(0).get("importedBy").get("id").asLong()).isEqualTo(editor.getId());
        assertThat(content.get(0).get("created").asInt()).isEqualTo(3);
        assertThat(content.get(0).get("linked").asInt()).isZero();
        assertThat(content.get(0).get("ignored").asInt()).isZero();
        assertThat(content.get(0).get("importedAt").asString()).isNotBlank();
        assertThat(content.get(0).get("undoneAt").isNull()).isTrue();
        assertThat(content.get(1).get("fileName").asString()).isEqualTo("first.csv");
        assertThat(content.get(1).get("importedBy").get("id").asLong()).isEqualTo(owner.getId());
        assertThat(content.get(1).get("created").asInt()).isEqualTo(1);
    }

    @Test
    void undoTrashesCreatedRows() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);
        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(3);

        undo(plan, owner, batchId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(batchId))
                .andExpect(jsonPath("$.undoneAt").isNotEmpty());

        assertThat(jdbc.queryForList(
                        "SELECT DISTINCT deletion_id FROM transactions WHERE plan_id = ?", Long.class, plan.getId()))
                .hasSize(1)
                .doesNotContainNull();
        assertThat(jdbc.queryForList("SELECT kind FROM transaction_deletions", String.class))
                .containsExactly("IMPORT");
        mockMvc.perform(get(TransactionRoutes.TRANSACTION, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get(TransactionRoutes.TRASH, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].kind").value("IMPORT"))
                .andExpect(jsonPath("$.content[0].count").value(3));
    }

    @Test
    void undoRevertsLinks() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        // A new series waits for a member's confirmation: its first occurrence is pending until the bank row links it.
        JsonNode occurrence = objectMapper
                .readTree(mockMvc.perform(post(TransactionRoutes.TRANSACTION + "/series", plan.getId())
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
                        .getContentAsString())
                .get("occurrences")
                .get(0);
        long id = occurrence.get("id").asLong();
        String amount = occurrence.get("amount").decimalValue().toPlainString();
        long batchId = importFile(
                plan, owner, "nubank.csv", "date,amount,id,description\n15/07/2026,-" + amount + ",nu-1,Pix ENEL\n");
        mockMvc.perform(get(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), id)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(jsonPath("$.status").value("ACTUAL"));

        undo(plan, owner, batchId).andExpect(status().isOk());

        mockMvc.perform(get(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), id)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.startDate").value("2026-07-17"));
        Transaction reverted = transactionRepository.findById(id).orElseThrow();
        assertThat(reverted.getSourceRef()).isNull();
        assertThat(reverted.getSourceText()).isNull();
    }

    @Test
    void undoKeepsLaterEdits() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal("50.00"), "Electricity", BANK_DAY.plusDays(2), null, null);
        Transaction forecast = fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), null, null));
        long batchId =
                importFile(plan, owner, "nubank.csv", "date,amount,id,description\n15/07/2026,-50.00,nu-1,Pix ENEL\n");
        mockMvc.perform(put(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), forecast.getId())
                        .with(testAuthHelper.asUser(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "DEBIT",
                                "amount", "55.00",
                                "description", "Electricity (July)",
                                "startDate", "2026-07-15",
                                "items", List.of(),
                                "version", fixtures.transactionVersion(forecast.getId())))))
                .andExpect(status().isOk());

        undo(plan, owner, batchId).andExpect(status().isOk());

        Transaction after = transactionRepository.findById(forecast.getId()).orElseThrow();
        assertThat(after.getAmount()).isEqualByComparingTo("55.00");
        assertThat(after.getDescription()).isEqualTo("Electricity (July)");
        assertThat(after.getSourceRef()).isNull();
        assertThat(after.getSourceText()).isNull();
        assertThat(after.getStartDate()).isEqualTo(BANK_DAY.plusDays(2));
    }

    @Test
    void secondUndoIsRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);
        undo(plan, owner, batchId).andExpect(status().isOk());

        undo(plan, owner, batchId).andExpect(problem(HttpStatus.CONFLICT, "import-batch-already-undone"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM transaction_deletions", Long.class))
                .isEqualTo(1);
        JsonNode list =
                body(mockMvc.perform(get(ImportRoutes.IMPORTS, plan.getId()).with(testAuthHelper.asUser(owner))));
        assertThat(list.get("content").get(0).get("undoneAt").isNull()).isFalse();
    }

    @Test
    void restoredRowsAreNormal() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);
        undo(plan, owner, batchId).andExpect(status().isOk());
        long deletionId = jdbc.queryForObject("SELECT id FROM transaction_deletions", Long.class);

        mockMvc.perform(post(TransactionRoutes.TRASH + "/{id}/restore", plan.getId(), deletionId)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restored").value(3));

        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transactions WHERE plan_id = ? AND deletion_id IS NULL",
                        Long.class,
                        plan.getId()))
                .isEqualTo(3);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM transaction_deletions", Long.class))
                .isZero();
        Transaction restored = transactionRepository.findAllByPlan(plan).getFirst();
        mockMvc.perform(put(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), restored.getId())
                        .with(testAuthHelper.asUser(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", restored.getType().name(),
                                "amount", restored.getAmount(),
                                "description", "Edited after the restore",
                                "startDate", restored.getStartDate().toString(),
                                "items", List.of(),
                                "version", fixtures.transactionVersion(restored.getId())))))
                .andExpect(status().isOk());
        undo(plan, owner, batchId).andExpect(problem(HttpStatus.CONFLICT, "import-batch-already-undone"));
    }

    @Test
    void undoneRowsCanBeImportedAgain() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);
        undo(plan, owner, batchId).andExpect(status().isOk());

        JsonNode draft = objectMapper.readTree(mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", STATEMENT.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString());
        draft.get("rows")
                .forEach(row -> assertThat(row.get("action").asString()).isNotEqualTo("ALREADY_IMPORTED"));
        mockMvc.perform(post(ImportRoutes.DRAFT + "/commit", plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(3));

        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transactions WHERE plan_id = ? AND deletion_id IS NULL",
                        Long.class,
                        plan.getId()))
                .isEqualTo(3);
    }

    @Test
    void restoreIsRefusedWhenItsBankRowWasImportedAgain() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);
        undo(plan, owner, batchId).andExpect(status().isOk());
        long deletionId = jdbc.queryForObject("SELECT max(id) FROM transaction_deletions", Long.class);
        importFile(plan, owner, "nubank.csv", STATEMENT);

        mockMvc.perform(post(TransactionRoutes.TRANSACTION + "/trash/{id}/restore", plan.getId(), deletionId)
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(problem(HttpStatus.CONFLICT, "restore-source-ref-taken"));

        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transactions WHERE deletion_id = ?", Long.class, deletionId))
                .isEqualTo(3);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM transaction_deletions", Long.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM transactions WHERE plan_id = ? AND deletion_id IS NULL",
                        Long.class,
                        plan.getId()))
                .isEqualTo(3);
    }

    @Test
    void viewerIsRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User viewer = fixtures.aUser();
        fixtures.addMember(plan, viewer, PlanRole.VIEWER);
        long batchId = importFile(plan, owner, "nubank.csv", STATEMENT);

        undo(plan, viewer, batchId).andExpect(problem(HttpStatus.FORBIDDEN, "insufficient-role"));
        mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", STATEMENT.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(viewer)))
                .andExpect(problem(HttpStatus.FORBIDDEN, "insufficient-role"));
        mockMvc.perform(post(ImportRoutes.DRAFT + "/commit", plan.getId()).with(testAuthHelper.asUser(viewer)))
                .andExpect(problem(HttpStatus.FORBIDDEN, "insufficient-role"));

        assertThat(jdbc.queryForObject("SELECT undone_at FROM import_batches WHERE id = ?", Object.class, batchId))
                .isNull();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_drafts", Long.class))
                .isZero();
    }

    /** Opens and commits a draft of {@code csv}; answers the id of the batch it recorded. */
    private long importFile(Plan plan, User caller, String fileName, String csv) throws Exception {
        mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile("file", fileName, "text/csv", csv.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(caller)))
                .andExpect(status().isCreated());
        mockMvc.perform(post(ImportRoutes.DRAFT + "/commit", plan.getId()).with(testAuthHelper.asUser(caller)))
                .andExpect(status().isOk());
        return jdbc.queryForObject("SELECT max(id) FROM import_batches WHERE plan_id = ?", Long.class, plan.getId());
    }

    private ResultActions undo(Plan plan, User caller, long batchId) throws Exception {
        return mockMvc.perform(post(ImportRoutes.IMPORTS + "/{batchId}/undo", plan.getId(), batchId)
                .with(testAuthHelper.asUser(caller)));
    }

    private JsonNode body(ResultActions actions) throws Exception {
        return objectMapper.readTree(
                actions.andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }
}
