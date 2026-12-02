package com.lcs.findraco.transaction.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.user.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransactionLinkTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 5);

    private final Plan plan = new Plan();
    private final User owner = new User();

    @Test
    void linkAndUnlink() {
        Transaction forecast = awaitingConfirmation(TODAY.plusDays(10));

        forecast.linkToBank("nu-1", "Pix - ENEL", TODAY.minusDays(2));

        assertThat(forecast.getSourceRef()).isEqualTo("nu-1");
        assertThat(forecast.getSourceText()).isEqualTo("Pix - ENEL");
        assertThat(forecast.getStartDate()).isEqualTo(TODAY.minusDays(2));
        assertThat(forecast.getConfirmation()).isEqualTo(Confirmation.CONFIRMED);
        assertThat(forecast.status(TODAY)).isEqualTo(TransactionStatus.ACTUAL);
        assertThat(forecast.getDescription()).isEqualTo("Electricity");
        assertThat(forecast.getAmount()).isEqualByComparingTo("200.00");

        forecast.unlinkFromBank(Confirmation.REQUIRED, TODAY.plusDays(10));

        assertThat(forecast.getSourceRef()).isNull();
        assertThat(forecast.getSourceText()).isNull();
        assertThat(forecast.getStartDate()).isEqualTo(TODAY.plusDays(10));
        assertThat(forecast.getConfirmation()).isEqualTo(Confirmation.REQUIRED);
        assertThat(forecast.status(TODAY)).isEqualTo(TransactionStatus.FORECAST);
    }

    private Transaction awaitingConfirmation(LocalDate date) {
        RecurrenceDefinition definition = RecurrenceDefinition.create(new SeriesDraft(
                plan,
                owner,
                null,
                TransactionType.DEBIT,
                new BigDecimal("200.00"),
                "Electricity",
                RecurrenceMode.RECURRING,
                RecurrenceInterval.MONTHLY,
                null,
                null,
                date,
                null,
                SplitMode.EQUAL,
                List.of(new Share(owner, null)),
                true));
        TransactionDetails details = new TransactionDetails(
                null, TransactionType.DEBIT, new BigDecimal("200.00"), "Electricity", date, null, null);
        return Transaction.create(new TransactionDraft(
                plan, owner, details, SplitMode.EQUAL, List.of(new Share(owner, null)), List.of(), null, definition));
    }
}
