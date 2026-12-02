package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.ImportDraft;
import com.lcs.findraco.transaction.model.Transaction;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** A member's review in progress; {@code touchedCount} is how many rows they already changed. */
public record ImportDraftResponse(
        String fileName, Instant createdAt, Instant updatedAt, long touchedCount, List<ImportDraftRowResponse> rows) {

    /** {@code candidates} holds each row's link candidates by row id; a row with none has no entry. */
    public static ImportDraftResponse from(ImportDraft draft, Map<Long, List<Transaction>> candidates) {
        return new ImportDraftResponse(
                draft.getFileName(),
                draft.getCreatedAt(),
                draft.getUpdatedAt(),
                draft.touchedCount(),
                draft.getRows().stream()
                        .map(row -> ImportDraftRowResponse.from(row, candidates.getOrDefault(row.getId(), List.of())))
                        .toList());
    }
}
