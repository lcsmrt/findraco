package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.ImportBatch;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/** A past import: who made it, when, from which file, what it did, and when it was undone, if it was. */
public record ImportBatchResponse(
        Long id,
        String fileName,
        Instant importedAt,
        @Nullable TransactionCreatorResponse importedBy,
        int created,
        int linked,
        int ignored,
        @Nullable Instant undoneAt) {

    public static ImportBatchResponse from(ImportBatch batch) {
        return new ImportBatchResponse(
                batch.getId(),
                batch.getFileName(),
                batch.getImportedAt(),
                batch.getImportedBy() != null ? TransactionCreatorResponse.from(batch.getImportedBy()) : null,
                batch.getCreatedCount(),
                batch.getLinkedCount(),
                batch.getIgnoredCount(),
                batch.getUndoneAt());
    }
}
