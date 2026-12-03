package com.lcs.findraco.transaction.response;

import com.lcs.findraco.category.response.CategoryResponse;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionStatus;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A recorded transaction a review row is, or could be, linked to; {@code status} is how it stands today. */
public record ImportLinkCandidateResponse(
        Long id,
        String description,
        LocalDate date,
        @Nullable CategoryResponse category,
        TransactionStatus status,
        List<ImportPersonResponse> people) {

    public static ImportLinkCandidateResponse from(Transaction transaction, LocalDate today) {
        return new ImportLinkCandidateResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getStartDate(),
                transaction.getCategory() != null ? CategoryResponse.from(transaction.getCategory()) : null,
                transaction.status(today),
                transaction.getParticipants().stream()
                        .map(ImportPersonResponse::from)
                        .toList());
    }
}
