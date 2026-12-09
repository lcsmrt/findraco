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
    private static final int NEAR_FROM_DAYS = 4;
    private static final int NEAR_TO_DAYS = 30;
    private static final int NEAR_LIMIT = 3;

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
     * The transactions a row could be offered when none is within the window: same type and amount, {@value
     * #NEAR_FROM_DAYS} to {@value #NEAR_TO_DAYS} days away, no bank data, not in the trash. Closest first, at most
     * {@value #NEAR_LIMIT} after dropping the ones in {@code takenByRow} (the targets of other rows); a row with none
     * has no entry. Never proposed as a link: round, repeated amounts would link
     * the wrong transaction.
     */
    public Map<Long, List<Transaction>> nearMatches(
            Plan plan, List<ImportDraftRow> rows, Map<Long, Set<Long>> takenByRow) {
        // SPEC_DEVIATION: computed for LINK rows too, not only IMPORT rows.
        // Reason: the sheet of a matched row lists near matches (P5 AC2) and a LINK row may be re-pointed to one (T2).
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
                .minusDays(NEAR_TO_DAYS);
        LocalDate to = linkable.stream()
                .map(ImportDraftRow::getDate)
                .max(Comparator.naturalOrder())
                .orElseThrow()
                .plusDays(NEAR_TO_DAYS);
        Set<BigDecimal> amounts = new HashSet<>();
        linkable.forEach(row -> amounts.add(row.getAmount().abs()));
        List<Transaction> nearby = transactionRepository.findLinkCandidates(plan, from, to, amounts);

        Map<Long, List<Transaction>> near = new HashMap<>();
        for (ImportDraftRow row : linkable) {
            Set<Long> taken = takenByRow.getOrDefault(row.getId(), Set.of());
            List<Transaction> matching = nearby.stream()
                    .filter(transaction -> !taken.contains(transaction.getId()))
                    .filter(transaction -> transaction.getType() == row.type()
                            && transaction.getAmount().compareTo(row.getAmount().abs()) == 0
                            && distance(transaction, row) >= NEAR_FROM_DAYS
                            && distance(transaction, row) <= NEAR_TO_DAYS)
                    .sorted(Comparator.comparingLong((Transaction transaction) -> distance(transaction, row))
                            .thenComparing(Transaction::getId))
                    .limit(NEAR_LIMIT)
                    .toList();
            if (!matching.isEmpty()) {
                near.put(row.getId(), matching);
            }
        }
        return near;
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
