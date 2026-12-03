package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.ImportDraft;
import com.lcs.findraco.transaction.model.Transaction;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** A member's review in progress; {@code touchedCount} is how many rows they already changed. */
public record ImportDraftResponse(
        String fileName, Instant createdAt, Instant updatedAt, long touchedCount, List<ImportDraftRowResponse> rows) {

    /** {@code candidates} and {@code nearMatches} hold each row's transactions by row id; a row with none has no entry. */
    public static ImportDraftResponse from(
            ImportDraft draft,
            Map<Long, List<Transaction>> candidates,
            Map<Long, List<Transaction>> nearMatches,
            LocalDate today) {
        return new ImportDraftResponse(
                draft.getFileName(),
                draft.getCreatedAt(),
                draft.getUpdatedAt(),
                draft.touchedCount(),
                draft.getRows().stream()
                        .map(row -> ImportDraftRowResponse.from(
                                row,
                                candidates.getOrDefault(row.getId(), List.of()),
                                nearMatches.getOrDefault(row.getId(), List.of()),
                                today))
                        .toList());
    }
}
