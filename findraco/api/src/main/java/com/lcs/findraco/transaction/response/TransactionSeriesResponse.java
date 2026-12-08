package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * The occurrences a series create or edit wrote; {@code skippedIds} are those an edit reached but left as they were,
 * because they are confirmed or marked with a kind.
 */
public record TransactionSeriesResponse(
        String seriesId, int count, List<TransactionResponse> occurrences, List<Long> skippedIds) {

    public static TransactionSeriesResponse from(
            List<Transaction> transactions,
            Function<Transaction, TransactionPermissionsResponse> permissions,
            LocalDate today) {
        return from(transactions, List.of(), permissions, today);
    }

    public static TransactionSeriesResponse from(
            List<Transaction> transactions,
            List<Transaction> skipped,
            Function<Transaction, TransactionPermissionsResponse> permissions,
            LocalDate today) {
        return new TransactionSeriesResponse(
                transactions.isEmpty() ? null : transactions.get(0).getSeriesId(),
                transactions.size(),
                transactions.stream()
                        .map(transaction ->
                                TransactionResponse.from(transaction, permissions.apply(transaction), today))
                        .toList(),
                skipped.stream().map(Transaction::getId).toList());
    }
}
