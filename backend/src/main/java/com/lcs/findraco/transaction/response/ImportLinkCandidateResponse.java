package com.lcs.findraco.transaction.response;

import com.lcs.findraco.category.response.CategoryResponse;
import com.lcs.findraco.transaction.model.Transaction;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** A transaction a review row could be linked to. */
public record ImportLinkCandidateResponse(
        Long id,
        String description,
        LocalDate date,
        @Nullable CategoryResponse category) {

    public static ImportLinkCandidateResponse from(Transaction transaction) {
        return new ImportLinkCandidateResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getStartDate(),
                transaction.getCategory() != null ? CategoryResponse.from(transaction.getCategory()) : null);
    }
}
