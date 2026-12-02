package com.lcs.findraco.transaction.response;

import com.lcs.findraco.category.response.CategoryResponse;
import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionKind;
import com.lcs.findraco.transaction.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One row of a review. {@code amount} is signed as the bank wrote it; {@code candidates} are the transactions the row
 * could be linked to now, closest date first, and {@code linkTransactionId} the one chosen.
 */
public record ImportDraftRowResponse(
        Long id,
        int position,
        LocalDate date,
        BigDecimal amount,
        TransactionType type,
        String sourceText,
        ImportAction action,
        String description,
        @Nullable CategoryResponse category,
        @Nullable TransactionKind kind,
        List<ImportPersonResponse> people,
        @Nullable Long linkTransactionId,
        List<ImportLinkCandidateResponse> candidates,
        boolean categorySuggested,
        boolean peopleSuggested,
        boolean touched) {

    public static ImportDraftRowResponse from(ImportDraftRow row, List<Transaction> candidates) {
        return new ImportDraftRowResponse(
                row.getId(),
                row.getPosition(),
                row.getDate(),
                row.getAmount(),
                row.type(),
                row.getSourceText(),
                row.getAction(),
                row.getDescription(),
                row.getCategory() != null ? CategoryResponse.from(row.getCategory()) : null,
                row.getKind(),
                row.getPeople().stream().map(ImportPersonResponse::from).toList(),
                row.getLinkTransaction() != null ? row.getLinkTransaction().getId() : null,
                candidates.stream().map(ImportLinkCandidateResponse::from).toList(),
                row.isCategorySuggested(),
                row.isPeopleSuggested(),
                row.isTouched());
    }
}
