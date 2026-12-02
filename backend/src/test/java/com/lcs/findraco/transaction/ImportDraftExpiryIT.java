package com.lcs.findraco.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.transaction.config.ImportProperties;
import com.lcs.findraco.transaction.controller.ImportRoutes;
import com.lcs.findraco.transaction.service.ImportDraftExpiryJob;
import com.lcs.findraco.transaction.service.ImportDraftService;
import com.lcs.findraco.user.model.User;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;

/** The daily job deletes a review untouched for 30 days with its rows, and keeps one touched a day sooner. */
class ImportDraftExpiryIT extends AbstractIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-11-18T10:00:00Z");

    @Autowired
    private ImportDraftService draftService;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void oldDraftsExpire() throws Exception {
        User owner = fixtures.aUser();
        Plan plan = fixtures.aPlan(owner);
        User editor = fixtures.aUser();
        fixtures.addMember(plan, editor, PlanRole.EDITOR);
        User contributor = fixtures.aUser();
        fixtures.addMember(plan, contributor, PlanRole.CONTRIBUTOR);
        open(plan, owner);
        open(plan, editor);
        open(plan, contributor);
        touchedAt(owner, NOW.minus(Duration.ofDays(30)));
        touchedAt(editor, NOW.minus(Duration.ofDays(29)).minus(Duration.ofHours(23)));
        touchedAt(contributor, NOW.minus(Duration.ofDays(45)));

        new ImportDraftExpiryJob(draftService, new ImportProperties(1, 1, 1, "-"), Clock.fixed(NOW, ZoneOffset.UTC))
                .run();

        assertThat(jdbc.queryForList("SELECT user_id FROM import_drafts", Long.class))
                .containsExactly(editor.getId());
        assertThat(jdbc.queryForObject("SELECT count(DISTINCT draft_id) FROM import_draft_rows", Long.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_draft_rows", Long.class))
                .isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM import_draft_row_people", Long.class))
                .isEqualTo(2);
    }

    private void open(Plan plan, User caller) throws Exception {
        String csv = "date,amount,id,description\n15/07/2026,-50.00,a,Uber\n16/07/2026,-20.00,b,Coffee\n";
        mockMvc.perform(multipart(ImportRoutes.DRAFT, plan.getId())
                        .file(new MockMultipartFile(
                                "file", "nubank.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)))
                        .with(testAuthHelper.asUser(caller)))
                .andExpect(status().isCreated());
    }

    private void touchedAt(User user, Instant updatedAt) {
        jdbc.update(
                "UPDATE import_drafts SET updated_at = ? WHERE user_id = ?", Timestamp.from(updatedAt), user.getId());
    }
}
