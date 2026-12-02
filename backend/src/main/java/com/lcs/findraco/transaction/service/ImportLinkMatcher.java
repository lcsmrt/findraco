package com.lcs.findraco.transaction.service;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Finds the transactions a bank row may be linked to: same plan and type, same amount to the cent, a date within
 * {@value #WINDOW_DAYS} days either way, no bank reference yet and not in the trash. Closest date first, then the
 * earliest created.
 */
@Component
public class ImportLinkMatcher {

    private static final int WINDOW_DAYS = 3;

    private final TransactionRepository transactionRepository;

    public ImportLinkMatcher(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /** The candidates of each row that can still be linked, by row id; a row with none has no entry. */
    public Map<Long, List<Transaction>> candidates(Plan plan, List<ImportDraftRow> rows) {
        List<ImportDraftRow> linkable = rows.stream()
                .filter(row -> row.getAction() != ImportAction.ALREADY_IMPORTED)
                .toList();
        if (linkable.isEmpty()) {
            return Map.of();
        }
        LocalDate from = linkable.stream()
                .map(ImportDraftRow::getDate)
                .min(Comparator.naturalOrder())
                .orElseThrow()
                .minusDays(WINDOW_DAYS);
        LocalDate to = linkable.stream()
                .map(ImportDraftRow::getDate)
                .max(Comparator.naturalOrder())
                .orElseThrow()
                .plusDays(WINDOW_DAYS);
        Set<BigDecimal> amounts = new HashSet<>();
        linkable.forEach(row -> amounts.add(row.getAmount().abs()));
        List<Transaction> nearby = transactionRepository.findLinkCandidates(plan, from, to, amounts);

        Map<Long, List<Transaction>> candidates = new HashMap<>();
        for (ImportDraftRow row : linkable) {
            List<Transaction> matching = nearby.stream()
                    .filter(transaction -> transaction.getType() == row.type()
                            && transaction.getAmount().compareTo(row.getAmount().abs()) == 0
                            && distance(transaction, row) <= WINDOW_DAYS)
                    .sorted(Comparator.comparingLong((Transaction transaction) -> distance(transaction, row))
                            .thenComparing(Transaction::getId))
                    .toList();
            if (!matching.isEmpty()) {
                candidates.put(row.getId(), matching);
            }
        }
        return candidates;
    }

    /**
     * Proposes the closest free candidate to each row to import, in file order, so one transaction is the proposal of
     * a single row of the review.
     */
    public void propose(List<ImportDraftRow> rows, Map<Long, List<Transaction>> candidates) {
        Set<Long> taken = new HashSet<>();
        for (ImportDraftRow row : rows) {
            if (row.getAction() != ImportAction.IMPORT) {
                continue;
            }
            candidates.getOrDefault(row.getId(), List.of()).stream()
                    .filter(transaction -> !taken.contains(transaction.getId()))
                    .findFirst()
                    .ifPresent(transaction -> {
                        taken.add(transaction.getId());
                        row.proposeLink(transaction);
                    });
        }
    }

    private static long distance(Transaction transaction, ImportDraftRow row) {
        return Math.abs(ChronoUnit.DAYS.between(transaction.getStartDate(), row.getDate()));
    }
}
