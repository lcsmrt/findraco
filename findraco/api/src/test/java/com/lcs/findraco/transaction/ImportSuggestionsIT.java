package com.lcs.findraco.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Contact;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.plan.repository.ContactRepository;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.transaction.controller.TransactionRoutes;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.user.model.User;
import com.lcs.findraco.user.repository.UserRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves what the review suggests for a row: the category and people the plan used for the same bank text, nothing
 * for a text it never saw, nothing that can no longer apply, and the kind of a card bill payment or a Pix between
 * members.
 */
class ImportSuggestionsIT extends AbstractIntegrationTest {

    private static final LocalDate EARLIER = LocalDate.of(2026, 6, 10);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void knownTextSuggestsCategoryAndPeople() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User livia = fixtures.aUser();
        fixtures.addMember(plan, livia, PlanRole.EDITOR);
        Category old = fixtures.aCategory(plan, TransactionType.DEBIT, "Old guess");
        Category household = fixtures.aCategory(plan, TransactionType.DEBIT, "Contas de casa");
        remembered(plan, owner, "PIX ENEL", old, owner);
        remembered(plan, owner, "PIX ENEL", household, livia);
        // The newest one is in the trash, so the plan no longer remembers it.
        Transaction trashed = remembered(plan, owner, "PIX ENEL", old, owner);
        mockMvc.perform(delete(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), trashed.getId())
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk());

        JsonNode row = upload(plan, owner, "15/07/2026,-120.00,nu-1,  pix  ENEL\n")
                .get("rows")
                .get(0);

        assertThat(row.get("category").get("description").asString()).isEqualTo("Contas de casa");
        assertThat(row.get("categorySuggested").asBoolean()).isTrue();
        assertThat(row.get("people")).hasSize(1);
        assertThat(row.get("people").get(0).get("memberId").asLong()).isEqualTo(livia.getId());
        assertThat(row.get("peopleSuggested").asBoolean()).isTrue();
    }

    @Test
    void unknownTextHasNoSuggestion() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        remembered(plan, owner, "PIX ENEL", fixtures.aCategory(plan, TransactionType.DEBIT, "Bills"), owner);

        JsonNode row = upload(plan, owner, "15/07/2026,-35.00,nu-1,Compra no débito - Padaria\n")
                .get("rows")
                .get(0);

        assertThat(row.get("category").isNull()).isTrue();
        assertThat(row.get("categorySuggested").asBoolean()).isFalse();
        assertThat(row.get("people")).hasSize(1);
        assertThat(row.get("people").get(0).get("memberId").asLong()).isEqualTo(owner.getId());
        assertThat(row.get("peopleSuggested").asBoolean()).isFalse();
    }

    @Test
    void goneCategoryOrPersonIsNotSuggested() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User former = fixtures.aUser();
        fixtures.addMember(plan, former, PlanRole.EDITOR);
        Contact archived = fixtures.aContact(plan, "Archived friend");
        Category expense = fixtures.aCategory(plan, TransactionType.DEBIT, "Expense");
        remembered(plan, owner, "FORMER MEMBER", null, former);
        remembered(plan, owner, "ARCHIVED CONTACT", null, archived);
        remembered(plan, owner, "WAS AN EXPENSE", expense, owner);
        archived.archive(fixtures.now());
        contactRepository.save(archived);
        jdbc.update("DELETE FROM plan_memberships WHERE plan_id = ? AND user_id = ?", plan.getId(), former.getId());

        JsonNode rows = upload(plan, owner, """
                15/07/2026,-10.00,nu-1,FORMER MEMBER
                15/07/2026,-20.00,nu-2,ARCHIVED CONTACT
                15/07/2026,30.00,nu-3,WAS AN EXPENSE
                """).get("rows");

        for (int i : new int[] {0, 1}) {
            assertThat(rows.get(i).get("people")).hasSize(1);
            assertThat(rows.get(i).get("people").get(0).get("memberId").asLong())
                    .isEqualTo(owner.getId());
            assertThat(rows.get(i).get("peopleSuggested").asBoolean()).isFalse();
        }
        // A credit takes no category of expenses.
        assertThat(rows.get(2).get("category").isNull()).isTrue();
        assertThat(rows.get(2).get("categorySuggested").asBoolean()).isFalse();
    }

    @Test
    void neutralRowsProposeKind() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User marina = fixtures.aUser();
        marina.setName("Marina Souza Lima");
        userRepository.save(marina);
        fixtures.addMember(plan, marina, PlanRole.EDITOR);
        remembered(plan, owner, "Pagamento de fatura", fixtures.aCategory(plan, TransactionType.DEBIT, "Cards"), owner);

        JsonNode rows = upload(plan, owner, """
                15/07/2026,-1500.00,nu-1,Pagamento de fatura
                16/07/2026,-500.00,nu-2,Transferência enviada pelo Pix - MARINA SOUZA LIMA - ••.123.456-•• - NU PAGAMENTOS
                17/07/2026,-200.00,nu-3,Compra no débito - Mercado Central
                """).get("rows");

        assertThat(rows.get(0).get("kind").asString()).isEqualTo("CARD_BILL_PAYMENT");
        assertThat(rows.get(0).get("category").isNull()).isTrue();
        assertThat(rows.get(1).get("kind").asString()).isEqualTo("TRANSFER");
        assertThat(rows.get(1).get("category").isNull()).isTrue();
        assertThat(rows.get(2).get("kind").isNull()).isTrue();
    }

    private Transaction remembered(Plan plan, User creator, String bankText, Category category, User person) {
        return remembered(plan, creator, bankText, category, new Share(person, null));
    }

    private Transaction remembered(Plan plan, User creator, String bankText, Category category, Contact person) {
        return remembered(plan, creator, bankText, category, Share.ofContact(person, null));
    }

    private Transaction remembered(Plan plan, User creator, String bankText, Category category, Share person) {
        TransactionDetails details = new TransactionDetails(
                category, TransactionType.DEBIT, new BigDecimal("10.00"), bankText, EARLIER, null, null);
        return fixtures.aTransaction(new TransactionDraft(
                plan,
                creator,
                details,
                SplitMode.EQUAL,
                List.of(person),
                List.of(),
                "ref-" + System.nanoTime(),
                bankText,
                null));
    }

    private JsonNode upload(Plan plan, User caller, String lines) throws Exception {
        String csv = "date,amount,id,description\n" + lines;
        return objectMapper.readTree(mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(caller)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }
}
