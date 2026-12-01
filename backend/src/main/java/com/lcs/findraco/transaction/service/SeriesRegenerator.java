package com.lcs.findraco.transaction.service;

import com.lcs.findraco.transaction.config.SeriesProperties;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.transaction.model.Confirmation;
import com.lcs.findraco.transaction.model.RecurrenceDefinition;
import com.lcs.findraco.transaction.model.RecurrenceMode;
import com.lcs.findraco.transaction.model.SeriesEditScope;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Pure, dependency-free (besides a {@link Clock}) reconciliation of a series' occurrences against
 * its (already updated) {@link RecurrenceDefinition} template. Given the definition's post-edit
 * field values, the series' existing occurrence rows, resolved participant shares, an edit scope
 * and a pivot date, computes which occurrences must be updated in place, created, or deleted —
 * with position-derived installment {@code k/N} relabeling.
 *
 * <p>Contains zero Spring/JPA dependencies (only a {@link Clock}, plain JDK) so it can be exercised
 * with plain JUnit, no DB, no context.
 */
@Component
public class SeriesRegenerator {

    private static final int MAX_OCCURRENCES = 120;

    private final Clock clock;
    private final SeriesProperties series;

    public SeriesRegenerator(Clock clock, SeriesProperties series) {
        this.clock = clock;
        this.series = series;
    }

    /** {@code skipped}: the occurrences in the edit's reach that kept their values because they are frozen. */
    public record SeriesEditResult(
            List<Transaction> toUpdate,
            List<Transaction> toCreate,
            List<Transaction> toDelete,
            List<Transaction> skipped) {}

    /** A single target slot computed from the (post-edit) recurrence definition template. */
    private record TargetOccurrence(YearMonth month, LocalDate date, String description, Integer parcelsNumber) {}

    /**
     * Occurrences are matched to targets by the month of their series slot ({@link Transaction#getScheduledDate()}),
     * never by their current date, which a confirmation or a date edit may have moved, nor by the slot's day, which
     * a day change moves. A series is monthly, so a month holds one slot. {@code pivotSlot} is the pivot's slot.
     */
    public SeriesEditResult reconcile(
            RecurrenceDefinition def,
            List<Transaction> existing,
            List<Share> shares,
            SeriesEditScope scope,
            LocalDate pivotSlot) {
        List<TargetOccurrence> fullTargets = buildFullTargetList(def);
        ensureWithinCap(fullTargets.size());

        boolean filterByPivot = scope != SeriesEditScope.ALL;
        YearMonth pivotMonth = filterByPivot ? YearMonth.from(pivotSlot) : null;

        // A confirmed occurrence is a record of what happened, and one marked with a kind was set apart by hand
        // (a savings move among the rent), so an edit leaves both alone: neither updated nor deleted, and the
        // slot is not refilled. Only the pivot takes the form's values.
        List<Transaction> frozen = existing.stream()
                .filter(tx -> tx.getConfirmation() == Confirmation.CONFIRMED || tx.getKind() != null)
                .filter(tx -> !(filterByPivot && slotMonth(tx).equals(pivotMonth)))
                .toList();
        Set<YearMonth> frozenMonths =
                frozen.stream().map(SeriesRegenerator::slotMonth).collect(Collectors.toSet());

        List<TargetOccurrence> inScopeTargets = fullTargets.stream()
                .filter(t -> !filterByPivot || !t.month().isBefore(pivotMonth))
                .filter(t -> !def.skips(t.month()))
                .filter(t -> !frozenMonths.contains(t.month()))
                .toList();

        // Matched by slot, never by position: a slot the member deleted stays a gap instead of being
        // refilled by the next occurrence shifting into it.
        Map<YearMonth, Transaction> existingByMonth = new LinkedHashMap<>();
        List<Transaction> toUpdate = new ArrayList<>();
        List<Transaction> toCreate = new ArrayList<>();
        List<Transaction> toDelete = new ArrayList<>();

        existing.stream()
                .filter(tx -> !frozen.contains(tx))
                .filter(tx -> !filterByPivot || !slotMonth(tx).isBefore(pivotMonth))
                .sorted(Comparator.comparing(Transaction::getScheduledDate))
                .forEach(tx -> {
                    if (existingByMonth.putIfAbsent(slotMonth(tx), tx) != null) {
                        toDelete.add(tx);
                    }
                });

        for (TargetOccurrence target : inScopeTargets) {
            Transaction tx = existingByMonth.remove(target.month());
            if (tx != null) {
                stampOccurrence(tx, target, def, shares);
                toUpdate.add(tx);
            } else {
                toCreate.add(buildNewOccurrence(target, def, shares));
            }
        }
        toDelete.addAll(existingByMonth.values());

        List<Transaction> skipped = frozen.stream()
                .filter(tx -> !filterByPivot || !slotMonth(tx).isBefore(pivotMonth))
                .sorted(Comparator.comparing(Transaction::getScheduledDate))
                .toList();
        return new SeriesEditResult(toUpdate, toCreate, toDelete, skipped);
    }

    private static YearMonth slotMonth(Transaction tx) {
        return YearMonth.from(tx.getScheduledDate());
    }

    private List<TargetOccurrence> buildFullTargetList(RecurrenceDefinition def) {
        return def.getMode() == RecurrenceMode.INSTALLMENT ? buildInstallmentTargets(def) : buildRecurringTargets(def);
    }

    private List<TargetOccurrence> buildInstallmentTargets(RecurrenceDefinition def) {
        int total = def.getParcelsNumber();
        int first = def.getFirstParcel();
        List<TargetOccurrence> targets = new ArrayList<>(Math.max(0, total - first + 1));
        for (int parcel = first; parcel <= total; parcel++) {
            LocalDate date = def.occurrenceDate(parcel - first);
            String description = def.getDescription() + " (" + parcel + "/" + total + ")";
            targets.add(new TargetOccurrence(YearMonth.from(date), date, description, total));
        }
        return targets;
    }

    private List<TargetOccurrence> buildRecurringTargets(RecurrenceDefinition def) {
        // A null endDate means the (re-)opened series is open-ended (P3, full-replace semantics):
        // regenerate out to the rolling horizon, exactly as create-time generation would.
        LocalDate effectiveEnd = def.getEndDate() != null ? def.getEndDate() : series.horizonFrom(LocalDate.now(clock));

        List<TargetOccurrence> targets = new ArrayList<>();
        // Each date is counted from the start, so a day clamped in a short month does not carry over.
        for (int month = 0; !def.occurrenceDate(month).isAfter(effectiveEnd); month++) {
            LocalDate date = def.occurrenceDate(month);
            targets.add(new TargetOccurrence(YearMonth.from(date), date, def.getDescription(), null));
        }
        return targets;
    }

    /**
     * An edit leaves every date alone: a date moves only by a date edit, a confirmation or the series' own day or
     * month change, none of which this is.
     */
    private void stampOccurrence(Transaction tx, TargetOccurrence slot, RecurrenceDefinition def, List<Share> shares) {
        tx.edit(
                new TransactionDetails(
                        def.getCategory(),
                        tx.getType(),
                        def.getAmount(),
                        slot.description(),
                        tx.getStartDate(),
                        tx.getEndDate(),
                        slot.parcelsNumber(),
                        tx.getKind()),
                def.getSplitMode(),
                shares,
                def.itemDrafts());
    }

    private Transaction buildNewOccurrence(TargetOccurrence slot, RecurrenceDefinition def, List<Share> shares) {
        TransactionDetails details = new TransactionDetails(
                def.getCategory(),
                def.getType(),
                def.getAmount(),
                slot.description(),
                slot.date(),
                null,
                slot.parcelsNumber());
        return Transaction.create(new TransactionDraft(
                def.getPlan(), def.getCreatedBy(), details, def.getSplitMode(), shares, def.itemDrafts(), null, def));
    }

    private void ensureWithinCap(int count) {
        if (count > MAX_OCCURRENCES) {
            throw new TransactionExceptions.SeriesTooManyOccurrencesException(MAX_OCCURRENCES);
        }
    }
}
