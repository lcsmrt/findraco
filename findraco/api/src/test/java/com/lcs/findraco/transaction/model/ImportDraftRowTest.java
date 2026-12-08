package com.lcs.findraco.transaction.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ImportDraftRowTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 5);

    private final Plan plan = new Plan();
    private final User importer = new User();
    private final ImportDraft draft =
            ImportDraft.open(plan, importer, "nubank.csv", Instant.parse("2026-11-05T10:00:00Z"));

    @Test
    void actionRules() {
        ImportDraftRow known = row("nu-1", true);
        ImportDraftRow fresh = row("nu-2", false);
        Transaction target = target();

        assertThat(known.getAction()).isEqualTo(ImportAction.ALREADY_IMPORTED);
        assertThatThrownBy(() -> known.change(change(ImportAction.IMPORT, null, null)))
                .isInstanceOf(TransactionExceptions.ImportRowInvalidException.class);
        assertThatThrownBy(() -> known.change(change(ImportAction.IGNORE, null, null)))
                .isInstanceOf(TransactionExceptions.ImportRowInvalidException.class);
        assertThat(known.getAction()).isEqualTo(ImportAction.ALREADY_IMPORTED);

        assertThatThrownBy(() -> fresh.change(change(ImportAction.ALREADY_IMPORTED, null, null)))
                .isInstanceOf(TransactionExceptions.ImportRowInvalidException.class);
        assertThatThrownBy(() -> fresh.change(change(ImportAction.LINK, null, null)))
                .isInstanceOf(TransactionExceptions.ImportRowInvalidException.class);
        assertThat(fresh.getAction()).isEqualTo(ImportAction.IMPORT);
        assertThat(fresh.isTouched()).isFalse();

        fresh.change(change(ImportAction.LINK, null, target));
        assertThat(fresh.getAction()).isEqualTo(ImportAction.LINK);
        assertThat(fresh.getLinkTransaction()).isSameAs(target);

        fresh.change(change(ImportAction.IGNORE, null, null));
        assertThat(fresh.getAction()).isEqualTo(ImportAction.IGNORE);
        assertThat(fresh.getLinkTransaction()).isNull();
        assertThat(fresh.isTouched()).isTrue();
    }

    @Test
    void neutralKindClearsCategory() {
        ImportDraftRow row = row("nu-3", false);
        Category groceries = Category.create(plan, TransactionType.DEBIT, "Groceries", null);
        row.suggest(groceries, null);
        assertThat(row.getCategory()).isSameAs(groceries);

        row.change(change(ImportAction.IMPORT, groceries, null, TransactionKind.CARD_BILL_PAYMENT));

        assertThat(row.getKind()).isEqualTo(TransactionKind.CARD_BILL_PAYMENT);
        assertThat(row.getCategory()).isNull();
        assertThat(row.isCategorySuggested()).isFalse();
    }

    private ImportDraftRow row(String ref, boolean alreadyImported) {
        return draft.addRow(DATE, new BigDecimal("-120.00"), "Pix - ENEL", ref, alreadyImported);
    }

    private ImportRowChange change(ImportAction action, Category category, Transaction target) {
        return change(action, category, target, null);
    }

    private ImportRowChange change(ImportAction action, Category category, Transaction target, TransactionKind kind) {
        return new ImportRowChange(action, "Electricity", category, kind, List.of(new Share(importer, null)), target);
    }

    private Transaction target() {
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal("120.00"), "Electricity", DATE, null, null);
        return Transaction.create(new TransactionDraft(
                plan, importer, details, SplitMode.EQUAL, List.of(new Share(importer, null)), List.of(), null, null));
    }
}
