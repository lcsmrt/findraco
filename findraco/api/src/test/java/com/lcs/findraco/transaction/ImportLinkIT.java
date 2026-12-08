package com.lcs.findraco.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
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
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Proves the link proposals of the review: a transaction of the same type and amount within 3 days is proposed with
 * what it shows, the closest date wins and every candidate is listed, and one transaction is proposed to one row.
 */
class ImportLinkIT extends AbstractIntegrationTest {

    private static final LocalDate BANK_DAY = LocalDate.of(2026, 7, 15);

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void matchingTransactionIsProposed() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Category bills = fixtures.aCategory(plan, TransactionType.DEBIT, "Bills");
        Transaction forecast = existing(
                plan, owner, "Electricity", "120.00", TransactionType.DEBIT, BANK_DAY.plusDays(2), bills, null);

        JsonNode draft = upload(plan, owner, "15/07/2026,-120.00,nu-1,Pix ENEL\n");

        JsonNode row = draft.get("rows").get(0);
        assertThat(row.get("action").asString()).isEqualTo("LINK");
        assertThat(row.get("linkTransactionId").asLong()).isEqualTo(forecast.getId());
        assertThat(row.get("candidates")).hasSize(1);
        JsonNode candidate = row.get("candidates").get(0);
        assertThat(candidate.get("id").asLong()).isEqualTo(forecast.getId());
        assertThat(candidate.get("description").asString()).isEqualTo("Electricity");
        assertThat(candidate.get("date").asString()).isEqualTo("2026-07-17");
        assertThat(candidate.get("category").get("description").asString()).isEqualTo("Bills");

        JsonNode fetched = fetchDraft(plan, owner).get("rows").get(0);
        assertThat(fetched.get("action").asString()).isEqualTo("LINK");
        assertThat(fetched.get("linkTransactionId").asLong()).isEqualTo(forecast.getId());
    }

    @Test
    void closestCandidateIsProposed() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction threeDaysBefore =
                existing(plan, owner, "A", "120.00", TransactionType.DEBIT, BANK_DAY.minusDays(3), null, null);
        Transaction oneDayAfter =
                existing(plan, owner, "B", "120.00", TransactionType.DEBIT, BANK_DAY.plusDays(1), null, null);
        Transaction oneDayBefore =
                existing(plan, owner, "C", "120.00", TransactionType.DEBIT, BANK_DAY.minusDays(1), null, null);
        existing(plan, owner, "four days away", "120.00", TransactionType.DEBIT, BANK_DAY.plusDays(4), null, null);
        existing(plan, owner, "other amount", "120.01", TransactionType.DEBIT, BANK_DAY, null, null);
        existing(plan, owner, "other type", "120.00", TransactionType.CREDIT, BANK_DAY, null, null);
        existing(plan, owner, "has a bank reference", "120.00", TransactionType.DEBIT, BANK_DAY, null, "nu-other");
        Transaction trashed = existing(plan, owner, "trashed", "120.00", TransactionType.DEBIT, BANK_DAY, null, null);
        mockMvc.perform(delete(TransactionRoutes.TRANSACTION + "/{id}", plan.getId(), trashed.getId())
                        .with(testAuthHelper.asUser(owner)))
                .andExpect(status().isOk());

        JsonNode row = upload(plan, owner, "15/07/2026,-120.00,nu-1,Pix ENEL\n")
                .get("rows")
                .get(0);

        assertThat(row.get("action").asString()).isEqualTo("LINK");
        assertThat(row.get("linkTransactionId").asLong()).isEqualTo(oneDayAfter.getId());
        // Closest first; the two a day away tie and the earlier created comes first.
        assertThat(ids(row.get("candidates")))
                .containsExactly(oneDayAfter.getId(), oneDayBefore.getId(), threeDaysBefore.getId());
    }

    @Test
    void oneTargetPerReview() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        Transaction forecast =
                existing(plan, owner, "Electricity", "120.00", TransactionType.DEBIT, BANK_DAY, null, null);

        JsonNode rows = upload(plan, owner, "15/07/2026,-120.00,nu-1,Pix ENEL\n15/07/2026,-120.00,nu-2,Pix ENEL\n")
                .get("rows");

        assertThat(rows.get(0).get("action").asString()).isEqualTo("LINK");
        assertThat(rows.get(0).get("linkTransactionId").asLong()).isEqualTo(forecast.getId());
        assertThat(rows.get(1).get("action").asString()).isEqualTo("IMPORT");
        assertThat(rows.get(1).get("linkTransactionId").isNull()).isTrue();
    }

    private Transaction existing(
            Plan plan,
            User owner,
            String description,
            String amount,
            TransactionType type,
            LocalDate date,
            Category category,
            String sourceRef) {
        TransactionDetails details =
                new TransactionDetails(category, type, new BigDecimal(amount), description, date, null, null);
        return fixtures.aTransaction(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), sourceRef, null));
    }

    private static List<Long> ids(JsonNode candidates) {
        List<Long> ids = new ArrayList<>();
        candidates.forEach(candidate -> ids.add(candidate.get("id").asLong()));
        return ids;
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

    private JsonNode fetchDraft(Plan plan, User caller) throws Exception {
        return objectMapper.readTree(
                mockMvc.perform(get(ImportRoutes.DRAFT, plan.getId()).with(testAuthHelper.asUser(caller)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
    }
}
