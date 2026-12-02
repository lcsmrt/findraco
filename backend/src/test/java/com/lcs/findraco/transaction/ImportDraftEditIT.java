package com.lcs.findraco.transaction;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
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
 * Proves the edits of a draft: a row change is stored before the answer, a changed suggestion loses its mark, a
 * row the review cannot take is refused with nothing changed, discarding deletes the draft, and a draft is its
 * owner's alone.
 */
class ImportDraftEditIT extends AbstractIntegrationTest {

    private static final String STATEMENT = """
            date,amount,id,description
            15/07/2026,-50.00,nu-1,Uber trip
            16/07/2026,-20.00,nu-2,Coffee
            """;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void rowChangesAreStored() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category transport = fixtures.aCategory(plan, TransactionType.DEBIT, "Transport");
        long first = rowId(open(plan, owner, STATEMENT), 0);
        long second = rowId(fetch(plan, owner), 1);

        JsonNode answered =
                body(sendChange(plan, owner, first, change("IMPORT", "Uber to work", transport.getId(), livia)));
        body(sendChange(plan, owner, second, change("IGNORE", "Coffee", null, owner)));

        assertThat(answered.get("category").get("description").asString()).isEqualTo("Transport");
        JsonNode rows = fetch(plan, owner).get("rows");
        assertThat(rows.get(0).get("description").asString()).isEqualTo("Uber to work");
        assertThat(rows.get(0).get("category").get("id").asLong()).isEqualTo(transport.getId());
        assertThat(rows.get(0).get("people")).hasSize(1);
        assertThat(rows.get(0).get("people").get(0).get("memberId").asLong()).isEqualTo(livia.getId());
        assertThat(rows.get(0).get("touched").asBoolean()).isTrue();
        assertThat(rows.get(1).get("action").asString()).isEqualTo("IGNORE");
        assertThat(fetch(plan, owner).get("touchedCount").asLong()).isEqualTo(2);
    }

    @Test
    void changedSuggestionLosesMark() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category household = fixtures.aCategory(plan, TransactionType.DEBIT, "Household");
        Category transport = fixtures.aCategory(plan, TransactionType.DEBIT, "Transport");
        TransactionDetails details = new TransactionDetails(
                household,
                TransactionType.DEBIT,
                new BigDecimal("50.00"),
                "Uber",
                LocalDate.of(2026, 6, 1),
                null,
                null);
        fixtures.aTransaction(new TransactionDraft(
                plan,
                owner,
                details,
                SplitMode.EQUAL,
                List.of(new Share(livia, null)),
                List.of(),
                "old-1",
                "Uber trip",
                null));
        JsonNode opened = open(plan, owner, STATEMENT);
        long first = rowId(opened, 0);
        JsonNode row = opened.get("rows").get(0);
        assertThat(row.get("categorySuggested").asBoolean()).isTrue();
        assertThat(row.get("peopleSuggested").asBoolean()).isTrue();

        // Editing only the description keeps both marks.
        JsonNode described = body(sendChange(plan, owner, first, change("IMPORT", "Ride", household.getId(), livia)));
        assertThat(described.get("categorySuggested").asBoolean()).isTrue();
        assertThat(described.get("peopleSuggested").asBoolean()).isTrue();

        JsonNode recategorised =
                body(sendChange(plan, owner, first, change("IMPORT", "Ride", transport.getId(), livia)));
        assertThat(recategorised.get("categorySuggested").asBoolean()).isFalse();
        assertThat(recategorised.get("peopleSuggested").asBoolean()).isTrue();

        JsonNode reattributed =
                body(sendChange(plan, owner, first, change("IMPORT", "Ride", transport.getId(), owner)));
        assertThat(reattributed.get("peopleSuggested").asBoolean()).isFalse();
        JsonNode stored = fetch(plan, owner).get("rows").get(0);
        assertThat(stored.get("categorySuggested").asBoolean()).isFalse();
        assertThat(stored.get("peopleSuggested").asBoolean()).isFalse();
    }

    @Test
    void invalidRowChangeIsRefusedAndChangesNothing() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal("50.00"), "Uber", LocalDate.of(2026, 7, 15), null, null);
        fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), "nu-1", null));
        Transaction unrelated = fixtures.aTransaction(plan, owner, new BigDecimal("999.00"), TransactionType.DEBIT);
        JsonNode opened = open(plan, owner, STATEMENT);
        long alreadyImported = rowId(opened, 0);
        long fresh = rowId(opened, 1);
        assertThat(opened.get("rows").get(0).get("action").asString()).isEqualTo("ALREADY_IMPORTED");

        sendChange(plan, owner, alreadyImported, change("IMPORT", "Uber again", null, owner))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "import-row-invalid"));
        Map<String, Object> noTarget = change("LINK", "Coffee", null, owner);
        sendChange(plan, owner, fresh, noTarget)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "import-row-invalid"));
        Map<String, Object> notACandidate = change("LINK", "Coffee", null, owner);
        notACandidate.put("linkTransactionId", unrelated.getId());
        sendChange(plan, owner, fresh, notACandidate)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "import-row-invalid"));

        JsonNode rows = fetch(plan, owner).get("rows");
        assertThat(rows.get(0).get("action").asString()).isEqualTo("ALREADY_IMPORTED");
        assertThat(rows.get(0).get("description").asString()).isEqualTo("Uber trip");
        assertThat(rows.get(1).get("action").asString()).isEqualTo("IMPORT");
        assertThat(rows.get(1).get("touched").asBoolean()).isFalse();
    }

    @Test
    void linkTargetOfAnotherRowIsRefused() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        TransactionDetails details = new TransactionDetails(
                null,
                TransactionType.DEBIT,
                new BigDecimal("50.00"),
                "Electricity",
                LocalDate.of(2026, 7, 16),
                null,
                null);
        Transaction forecast = fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), null, null));
        JsonNode opened = open(plan, owner, """
                date,amount,id,description
                15/07/2026,-50.00,nu-1,Pix ENEL
                15/07/2026,-50.00,nu-2,Pix ENEL
                """);
        assertThat(opened.get("rows").get(0).get("linkTransactionId").asLong()).isEqualTo(forecast.getId());
        assertThat(opened.get("rows").get(1).get("candidates")).isEmpty();
        long second = rowId(opened, 1);
        Map<String, Object> sameTarget = change("LINK", "Pix ENEL", null, owner);
        sameTarget.put("linkTransactionId", forecast.getId());

        sendChange(plan, owner, second, sameTarget)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "import-row-invalid"));

        JsonNode rows = fetch(plan, owner).get("rows");
        assertThat(rows.get(0).get("action").asString()).isEqualTo("LINK");
        assertThat(rows.get(1).get("action").asString()).isEqualTo("IMPORT");
        assertThat(rows.get(1).get("candidates")).isEmpty();
    }

    @Test
    void discardDeletesDraft() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        open(plan, owner, STATEMENT);

        mockMvc.perform(delete(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(problem(HttpStatus.NOT_FOUND, "import-draft-not-found"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_drafts", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_draft_rows", Long.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_draft_row_people", Long.class))
                .isZero();
        open(plan, owner, STATEMENT);
    }

    @Test
    void draftIsOwnersOnly() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User editor = fixtures.aUser();
        fixtures.addMember(plan, editor, PlanRole.EDITOR);
        long ownersRow = rowId(open(plan, owner, STATEMENT), 0);

        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(editor)))
                .andExpect(problem(HttpStatus.NOT_FOUND, "import-draft-not-found"));
        sendChange(plan, editor, ownersRow, change("IGNORE", "Hijacked", null, editor))
                .andExpect(problem(HttpStatus.NOT_FOUND, "import-draft-not-found"));
        // Once the editor has a draft of their own, the owner's row is still not theirs.
        open(plan, editor, STATEMENT);
        sendChange(plan, editor, ownersRow, change("IGNORE", "Hijacked", null, editor))
                .andExpect(problem(HttpStatus.NOT_FOUND, "import-draft-not-found"));
        mockMvc.perform(delete(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(editor)))
                .andExpect(status().isNoContent());

        JsonNode rows = fetch(plan, owner).get("rows");
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).get("description").asString()).isEqualTo("Uber trip");
        assertThat(rows.get(0).get("action").asString()).isEqualTo("IMPORT");
    }

    private static Map<String, Object> change(String action, String description, Long categoryId, User person) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("action", action);
        body.put("description", description);
        body.put("categoryId", categoryId);
        body.put("people", List.of(Map.of("memberId", person.getId())));
        return body;
    }

    private ResultActions sendChange(Plan plan, User caller, long rowId, Map<String, Object> body) throws Exception {
        return mockMvc.perform(patch(ImportRoutes.DRAFT + "/rows/{rowId}", plan.getId(), rowId)
                .with(testAuthHelper.asUser(caller))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private JsonNode body(ResultActions actions) throws Exception {
        return objectMapper.readTree(
                actions.andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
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
