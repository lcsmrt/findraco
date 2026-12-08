package com.lcs.findraco.transaction.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.user.model.User;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ImportBatchTest {

    private static final Instant IMPORTED_AT = Instant.parse("2026-11-05T10:00:00Z");

    @Test
    void undoOnce() {
        User importer = new User();
        User undoer = new User();
        ImportBatch batch = ImportBatch.record(new Plan(), importer, "nubank.csv", IMPORTED_AT, 3, 1, 2);
        assertThat(batch.isUndone()).isFalse();

        batch.undo(undoer, IMPORTED_AT.plusSeconds(60));

        assertThat(batch.isUndone()).isTrue();
        assertThat(batch.getUndoneAt()).isEqualTo(IMPORTED_AT.plusSeconds(60));
        assertThat(batch.getUndoneBy()).isSameAs(undoer);
        assertThatThrownBy(() -> batch.undo(importer, IMPORTED_AT.plusSeconds(120)))
                .isInstanceOf(TransactionExceptions.ImportBatchAlreadyUndoneException.class);
        assertThat(batch.getUndoneAt()).isEqualTo(IMPORTED_AT.plusSeconds(60));
        assertThat(batch.getUndoneBy()).isSameAs(undoer);
    }
}
