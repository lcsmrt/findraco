package com.lcs.findraco.transaction.model;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.Contact;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    /** What the row is besides income or expense; null for a normal one (see {@link TransactionKind}). */
    @Enumerated(EnumType.STRING)
    private TransactionKind kind;

    /** The contact a repayment came from; null on every other row. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repayment_contact_id")
    private Contact repaymentContact;

    private BigDecimal amount;
    private String description;
    private String sourceRef;

    private String sourceText;

    @Column(name = "series_id")
    private String seriesId;

    private Integer parcelsNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurrence_definition_id")
    private RecurrenceDefinition recurrenceDefinition;

    private LocalDate startDate;
    private LocalDate endDate;

    /**
     * The series slot this occurrence fills; it stays when a confirmation or an edit moves the date, and moves only
     * with the series ({@link #moveWithSeries}). Null on a one-off.
     */
    private LocalDate scheduledDate;

    @Enumerated(EnumType.STRING)
    private Confirmation confirmation = Confirmation.BY_DATE;

    /** The import that created this transaction; null for one typed by hand or created before import batches. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_batch_id")
    private ImportBatch importBatch;

    /** The deletion that moved this transaction to the trash; null while it is active. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deletion_id")
    private TransactionDeletion deletion;

    @Enumerated(EnumType.STRING)
    @Column(name = "split_mode")
    private SplitMode splitMode = SplitMode.EQUAL;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionParticipant> participants = new ArrayList<>();

    // Listed in the order they were entered; a series copies its items in that order too.
    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<TransactionItem> items = new ArrayList<>();

    protected Transaction() {}

    private static final SplitResolver SPLIT_RESOLVER = new SplitResolver();

    /** A new transaction; it is valid from the start, whichever path creates it. */
    public static Transaction create(TransactionDraft draft) {
        Transaction transaction = new Transaction();
        transaction.plan = draft.plan();
        transaction.createdBy = draft.createdBy();
        transaction.sourceRef = draft.sourceRef();
        transaction.sourceText = draft.sourceText();
        if (draft.series() != null) {
            transaction.recurrenceDefinition = draft.series();
            transaction.seriesId = draft.series().getSeriesId();
            transaction.confirmation =
                    draft.series().isRequiresConfirmation() ? Confirmation.REQUIRED : Confirmation.BY_DATE;
            transaction.scheduledDate = draft.details().startDate();
        }
        transaction.edit(draft.details(), draft.splitMode(), draft.participants(), draft.items());
        return transaction;
    }

    /** Replaces everything a member edits: the details, the split and the items. */
    public void edit(TransactionDetails details, SplitMode mode, List<Share> shares, List<ItemDraft> newItems) {
        requireKindFits(details, shares, newItems);
        requireValid(details);
        List<Share> split = SPLIT_RESOLVER.split(details.amount(), mode, shares);
        requireItemsFit(newItems, details.type(), details.amount());

        apply(details);
        applySplit(mode, split);
        items.clear();
        newItems.forEach(item -> items.add(new TransactionItem(this, item)));
    }

    /** Changes the details and the split, keeping the items, which must still fit. */
    public void edit(TransactionDetails details, SplitMode mode, List<Share> shares) {
        requireKindFits(details, shares, currentItems());
        requireValid(details);
        List<Share> split = SPLIT_RESOLVER.split(details.amount(), mode, shares);
        requireItemsFit(currentItems(), details.type(), details.amount());

        apply(details);
        applySplit(mode, split);
    }

    /**
     * Marks the row with {@code newKind}. A neutral kind takes what it cannot carry off the row: the category, the
     * items, and a split among several, which collapses to one payer (the only participant, otherwise the creator).
     * A refund must fit the row as it is, with its other values untouched. A row split with a contact takes no kind:
     * its share is money to receive, so the split is edited first.
     */
    public void assignKind(TransactionKind newKind) {
        if (newKind == TransactionKind.REPAYMENT || kind == TransactionKind.REPAYMENT) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    "A REPAYMENT names the contact it came from and is recorded or edited as such, never marked.");
        }
        if (participants.stream().anyMatch(share -> share.getContact() != null)) {
            // Marking would collapse the split to one payer and drop the contact's share and what settled it.
            throw new TransactionExceptions.ContactShareNotAllowedException();
        }
        if (newKind.isNeutral()) {
            User payer = participants.size() == 1 && participants.getFirst().getMember() != null
                    ? participants.getFirst().getMember()
                    : createdBy;
            category = null;
            items.clear();
            replaceSplit(SplitMode.EQUAL, List.of(new Share(payer, null)));
        } else {
            TransactionDetails marked = new TransactionDetails(
                    category, type, amount, description, startDate, endDate, parcelsNumber, newKind);
            requireKindFits(marked, currentShares(), currentItems());
        }
        kind = newKind;
    }

    private List<Share> currentShares() {
        return participants.stream().map(TransactionParticipant::toShare).toList();
    }

    /** Moves the transaction to the trash under {@code trashedBy}; every finder that serves a screen then skips it. */
    public void trash(TransactionDeletion trashedBy) {
        deletion = trashedBy;
    }

    public boolean isTrashed() {
        return deletion != null;
    }

    /** Records the import that created this transaction, so undoing the import can find it. */
    public void joinImportBatch(ImportBatch batch) {
        importBatch = batch;
    }

    /**
     * Takes a bank row as its own: stores the bank's reference and text, dates it by the bank and makes it actual. The
     * caller keeps the state it had before ({@link #getConfirmation}, {@link #getStartDate}) to give it back on undo.
     */
    public void linkToBank(@Nullable String bankRef, String bankText, LocalDate bankDate) {
        if (sourceRef != null || sourceText != null) {
            throw new IllegalStateException("A transaction that carries a bank row cannot be linked again.");
        }
        sourceRef = bankRef;
        sourceText = bankText;
        startDate = bankDate;
        confirmation = Confirmation.CONFIRMED;
    }

    /** Undoes {@link #linkToBank}: the bank's reference and text go, the status and date return. Nothing else changes. */
    public void unlinkFromBank(Confirmation previousConfirmation, LocalDate previousStartDate) {
        sourceRef = null;
        sourceText = null;
        confirmation = previousConfirmation;
        startDate = previousStartDate;
    }

    /** Takes the transaction out of the trash with every value it had. */
    public void restore() {
        deletion = null;
    }

    /** Splits the amount anew among {@code shares}. */
    public void replaceSplit(SplitMode mode, List<Share> shares) {
        applySplit(mode, SPLIT_RESOLVER.split(amount, mode, shares));
    }

    /** Replaces the breakdown; the items together never exceed the amount. */
    public void replaceItems(List<ItemDraft> newItems) {
        requireItemsFit(newItems, type, amount);
        items.clear();
        newItems.forEach(item -> items.add(new TransactionItem(this, item)));
    }

    /** Actual from its date, unless it waits for a confirmation; a confirmed one is actual whatever its date. */
    public TransactionStatus status(LocalDate today) {
        return switch (confirmation) {
            case CONFIRMED -> TransactionStatus.ACTUAL;
            case BY_DATE -> startDate.isAfter(today) ? TransactionStatus.FORECAST : TransactionStatus.ACTUAL;
            case REQUIRED -> startDate.isBefore(today) ? TransactionStatus.PENDING : TransactionStatus.FORECAST;
        };
    }

    /**
     * Records what was really charged: the amount and the date, and the transaction becomes actual. The
     * split follows the new amount, and the items must still fit it.
     */
    public void confirm(BigDecimal confirmedAmount, LocalDate confirmedDate) {
        if (confirmation != Confirmation.REQUIRED) {
            throw new TransactionExceptions.TransactionNotAwaitingConfirmationException();
        }
        requireItemsFit(currentItems(), type, confirmedAmount);
        if (confirmedAmount.compareTo(amount) != 0) {
            applySplit(splitMode, SPLIT_RESOLVER.split(confirmedAmount, splitMode, rescaledShares(confirmedAmount)));
        }
        amount = confirmedAmount;
        startDate = confirmedDate;
        confirmation = Confirmation.CONFIRMED;
    }

    /**
     * Takes {@code date} as both its date and its series slot, for a series that moved to another day or month. The
     * one way a slot changes; an edit or a confirmation moves the date alone.
     */
    public void moveWithSeries(LocalDate date) {
        if (scheduledDate == null) {
            throw new IllegalStateException("A transaction outside a series has no slot to move.");
        }
        if (endDate != null && date.isAfter(endDate)) {
            throw new TransactionExceptions.PeriodStartAfterEndException();
        }
        startDate = date;
        scheduledDate = date;
    }

    /** The Status control of the edit form: confirmed or forecast again. A transaction due by date has no status to set. */
    public void markConfirmed(boolean confirmed) {
        if (confirmation != Confirmation.BY_DATE) {
            confirmation = confirmed ? Confirmation.CONFIRMED : Confirmation.REQUIRED;
        }
    }

    /** Applies the series flag to this occurrence when it is still forecast; see {@link RecurrenceDefinition}. */
    void followSeriesFlag(boolean required, LocalDate today) {
        if (required && confirmation == Confirmation.BY_DATE && startDate.isAfter(today)) {
            confirmation = Confirmation.REQUIRED;
        } else if (!required && confirmation == Confirmation.REQUIRED) {
            confirmation = Confirmation.BY_DATE;
        }
    }

    /**
     * The current shares for a new amount: an EQUAL split is recomputed from the members alone, an EXACT
     * one keeps each member's proportion, the cents left over going to the first members.
     */
    private List<Share> rescaledShares(BigDecimal newAmount) {
        if (splitMode == SplitMode.EQUAL) {
            return participants.stream()
                    .map(participant -> participant.toShare().withAmount(null))
                    .toList();
        }
        BigDecimal oldTotal = amount;
        List<BigDecimal> scaled = participants.stream()
                .map(participant ->
                        participant.getShareAmount().multiply(newAmount).divide(oldTotal, 2, RoundingMode.DOWN))
                .toList();
        long leftCents = newAmount
                .subtract(scaled.stream().reduce(BigDecimal.ZERO, BigDecimal::add))
                .movePointRight(2)
                .longValueExact();
        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < scaled.size(); i++) {
            BigDecimal extra = i < leftCents ? new BigDecimal("0.01") : BigDecimal.ZERO;
            shares.add(participants.get(i).toShare().withAmount(scaled.get(i).add(extra)));
        }
        return shares;
    }

    private static void requireValid(TransactionDetails details) {
        if (details.endDate() != null && details.startDate().isAfter(details.endDate())) {
            throw new TransactionExceptions.PeriodStartAfterEndException();
        }
        boolean refund = details.kind() == TransactionKind.REFUND;
        if (!refund && details.category() != null && details.category().getType() != details.type()) {
            throw new TransactionExceptions.CategoryTypeMismatchException();
        }
    }

    /**
     * A neutral kind moves money without earning or spending it, so it has no category, no items and one payer: a
     * single participant, any member. A refund pays back a purchase: a credit with the expense category it lowers.
     */
    private void requireKindFits(TransactionDetails details, List<Share> shares, List<ItemDraft> candidateItems) {
        requireContactSharesFit(details, shares);
        TransactionKind candidate = details.kind();
        if (candidate != TransactionKind.REPAYMENT && details.repaymentContact() != null) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    "Only a REPAYMENT names the contact it came from.");
        }
        if (candidate == null) {
            return;
        }
        if (candidate == TransactionKind.REPAYMENT) {
            requireRepaymentFits(details, shares, candidateItems);
            return;
        }
        if (!candidate.isNeutral()) {
            if (details.type() != TransactionType.CREDIT) {
                throw new TransactionExceptions.NeutralKindInvalidException("A REFUND must be a CREDIT.");
            }
            if (details.category() == null || details.category().getType() != TransactionType.DEBIT) {
                throw new TransactionExceptions.NeutralKindInvalidException(
                        "A REFUND needs the expense category it pays back.");
            }
            if (!candidateItems.isEmpty()) {
                throw new TransactionExceptions.NeutralKindInvalidException("A REFUND cannot have items.");
            }
            return;
        }
        if (details.category() != null) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    candidate + " is a neutral kind and takes no category.");
        }
        if (!candidateItems.isEmpty()) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    candidate + " is a neutral kind and takes no items.");
        }
        if (shares.size() != 1) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    candidate + " is a neutral kind and takes exactly one participant.");
        }
    }

    /**
     * A repayment is a credit from one contact, received by one member: no category, no items, not part of a series
     * (a series regenerates its rows, which would drop what the repayment allocates).
     */
    private void requireRepaymentFits(TransactionDetails details, List<Share> shares, List<ItemDraft> candidateItems) {
        if (details.type() != TransactionType.CREDIT) {
            throw new TransactionExceptions.NeutralKindInvalidException("A REPAYMENT must be a CREDIT.");
        }
        if (details.repaymentContact() == null) {
            throw new TransactionExceptions.NeutralKindInvalidException("A REPAYMENT needs the contact it came from.");
        }
        if (details.category() != null) {
            throw new TransactionExceptions.NeutralKindInvalidException("A REPAYMENT takes no category.");
        }
        if (!candidateItems.isEmpty()) {
            throw new TransactionExceptions.NeutralKindInvalidException("A REPAYMENT takes no items.");
        }
        if (shares.size() != 1) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    "A REPAYMENT takes exactly one participant, the member who received it.");
        }
        if (recurrenceDefinition != null) {
            throw new TransactionExceptions.NeutralKindInvalidException(
                    "An occurrence of a series cannot be a REPAYMENT.");
        }
    }

    /**
     * A contact's share is money the plan lends out, so it exists only on a plain expense: an income, a neutral kind,
     * a refund or a repayment has no share to give away.
     */
    private static void requireContactSharesFit(TransactionDetails details, List<Share> shares) {
        boolean hasContact = shares.stream().anyMatch(Share::isContact);
        if (hasContact && (details.type() != TransactionType.DEBIT || details.kind() != null)) {
            throw new TransactionExceptions.ContactShareNotAllowedException();
        }
    }

    /** Each item is described, positive and of the row's type, and together they never exceed the amount. */
    static void requireItemsFit(List<ItemDraft> candidates, TransactionType type, BigDecimal amount) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemDraft item : candidates) {
            if (item.description() == null || item.description().isBlank()) {
                throw new TransactionExceptions.InvalidItemException("Item description cannot be blank.");
            }
            if (item.amount() == null || item.amount().signum() <= 0) {
                throw new TransactionExceptions.InvalidItemException("Item amount must be positive.");
            }
            if (item.category() != null && item.category().getType() != type) {
                throw new TransactionExceptions.ItemCategoryTypeMismatchException();
            }
            total = total.add(item.amount());
        }
        if (total.compareTo(amount) > 0) {
            throw new TransactionExceptions.ItemsTotalExceedsAmountException();
        }
    }

    private List<ItemDraft> currentItems() {
        return items.stream()
                .map(item ->
                        new ItemDraft(item.getDescription(), item.getAmount(), item.getQuantity(), item.getCategory()))
                .toList();
    }

    private void apply(TransactionDetails details) {
        category = details.category();
        type = details.type();
        kind = details.kind();
        repaymentContact = details.repaymentContact();
        amount = details.amount();
        description = details.description();
        startDate = details.startDate();
        endDate = details.endDate();
        parcelsNumber = details.parcelsNumber();
    }

    /**
     * Updates kept participants in place, so the (transaction, member) and (transaction, contact) unique keys hold
     * within one flush and whatever hangs from a participant row keeps hanging from it.
     */
    private void applySplit(SplitMode mode, List<Share> split) {
        splitMode = mode;
        Map<String, TransactionParticipant> existingByParty = new HashMap<>();
        participants.forEach(participant -> existingByParty.put(participant.key(), participant));

        Set<String> keptParties = new HashSet<>();
        for (Share share : split) {
            keptParties.add(share.key());
            TransactionParticipant existing = existingByParty.get(share.key());
            if (existing != null) {
                existing.changeShare(share.amount());
            } else {
                participants.add(new TransactionParticipant(this, share));
            }
        }
        participants.removeIf(participant -> !keptParties.contains(participant.key()));
    }

    public Long getId() {
        return id;
    }

    public long getVersion() {
        return version;
    }

    public Plan getPlan() {
        return plan;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public Category getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionKind getKind() {
        return kind;
    }

    public Contact getRepaymentContact() {
        return repaymentContact;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    /** The bank's text of an imported row; null for a row that did not come from a bank file. */
    public String getSourceText() {
        return sourceText;
    }

    public ImportBatch getImportBatch() {
        return importBatch;
    }

    public String getSeriesId() {
        return seriesId;
    }

    public Integer getParcelsNumber() {
        return parcelsNumber;
    }

    public RecurrenceDefinition getRecurrenceDefinition() {
        return recurrenceDefinition;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public Confirmation getConfirmation() {
        return confirmation;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public SplitMode getSplitMode() {
        return splitMode;
    }

    public List<TransactionParticipant> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public List<TransactionItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
