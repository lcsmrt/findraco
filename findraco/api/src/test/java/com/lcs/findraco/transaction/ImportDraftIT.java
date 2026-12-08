package com.lcs.findraco.transaction;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.repository.ImportDraftRepository;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves the upload of the import review: a valid file opens a draft and creates no transaction, every row gets one
 * proposed action, a row stored or repeated is already imported, an invalid file opens no draft, and a member holds
 * one draft per plan.
 */
class ImportDraftIT extends AbstractIntegrationTest {

    private static final String STATEMENT = """
            date,amount,id,description
            15/07/2026,-50.00,nu-1,Uber trip
            16/07/2026,1200.00,nu-2,Salary payment
            17/07/2026,-89.90,nu-3,"Restaurant, dinner with friends"
            18/07/2026,-15.00,nu-4,Pharmacy
            19/07/2026,-300.00,nu-5,Rent
            """;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ImportDraftRepository draftRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void uploadOpensDraftWithoutTransactions() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        upload(plan, owner, STATEMENT)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("nubank.csv"))
                .andExpect(jsonPath("$.rows.length()").value(5))
                .andExpect(jsonPath("$.rows[0].date").value("2026-07-15"))
                .andExpect(jsonPath("$.rows[0].sourceText").value("Uber trip"))
                .andExpect(jsonPath("$.rows[0].amount").value(-50.00))
                .andExpect(jsonPath("$.rows[0].type").value("DEBIT"))
                .andExpect(jsonPath("$.rows[0].action").value("IMPORT"))
                .andExpect(jsonPath("$.rows[1].amount").value(1200.00))
                .andExpect(jsonPath("$.rows[1].type").value("CREDIT"))
                .andExpect(jsonPath("$.rows[2].sourceText").value("Restaurant, dinner with friends"));

        assertThat(transactionRepository.findAllByPlan(plan)).isEmpty();
        assertThat(draftRepository.count()).isEqualTo(1);
    }

    @Test
    void newRowIsProposedForImport() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        ResultActions opened = upload(plan, owner, STATEMENT).andExpect(status().isCreated());

        assertThat(actionsOf(opened)).containsExactly("IMPORT", "IMPORT", "IMPORT", "IMPORT", "IMPORT");
        opened.andExpect(jsonPath("$.rows[0].description").value("Uber trip"))
                .andExpect(jsonPath("$.rows[0].category").doesNotExist())
                .andExpect(jsonPath("$.rows[0].linkTransactionId").doesNotExist())
                .andExpect(jsonPath("$.rows[0].people.length()").value(1))
                .andExpect(jsonPath("$.rows[0].people[0].memberId").value(owner.getId()));
    }

    @Test
    void storedOrRepeatedReferenceIsAlreadyImported() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal("50.00"), "Uber", LocalDate.of(2026, 7, 15), null, null);
        fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), "nu-1", null));
        String csv = """
                date,amount,id,description
                15/07/2026,-50.00,nu-1,Uber trip
                16/07/2026,-20.00,nu-2,Coffee
                17/07/2026,-20.00,nu-2,Coffee again
                """;

        ResultActions opened = upload(plan, owner, csv).andExpect(status().isCreated());

        assertThat(actionsOf(opened)).containsExactly("ALREADY_IMPORTED", "IMPORT", "ALREADY_IMPORTED");

        assertThat(transactionRepository.findAllByPlan(plan)).hasSize(1);
    }

    @Test
    void invalidFileOpensNoDraft() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);

        upload(plan, owner, STATEMENT + "99/99/2026,-1.00,nu-6,Broken\n")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "import-line-invalid"))
                .andExpect(jsonPath("$.errors.length()").value(1));

        assertThat(draftRepository.count()).isZero();
        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(problem(HttpStatus.NOT_FOUND, "import-draft-not-found"));
    }

    @Test
    void secondUploadIsRefusedWhileDraftExists() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        upload(plan, owner, STATEMENT).andExpect(status().isCreated());

        String other = "date,amount,id,description\n20/07/2026,-9.00,nu-9,Snack\n";
        upload(plan, owner, other, "second.csv").andExpect(problem(HttpStatus.CONFLICT, "import-draft-exists"));

        mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("nubank.csv"))
                .andExpect(jsonPath("$.rows.length()").value(5));
        assertThat(draftRepository.count()).isEqualTo(1);
    }

    private List<String> actionsOf(ResultActions opened) throws Exception {
        JsonNode body = objectMapper.readTree(opened.andReturn().getResponse().getContentAsString());
        List<String> actions = new ArrayList<>();
        body.get("rows").forEach(row -> actions.add(row.get("action").asString()));
        return actions;
    }

    private ResultActions upload(Plan plan, User caller, String csv) throws Exception {
        return upload(plan, caller, csv, "nubank.csv");
    }

    private ResultActions upload(Plan plan, User caller, String csv, String fileName) throws Exception {
        return mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                .file(new MockMultipartFile("file", fileName, "text/csv", csv.getBytes(StandardCharsets.UTF_8)))
                .with(testAuthHelper.asUser(caller)));
    }
}
