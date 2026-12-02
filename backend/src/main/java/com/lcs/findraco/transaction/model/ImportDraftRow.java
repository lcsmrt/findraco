package com.lcs.findraco.transaction.model;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * One bank row of a review with the choices made for it. The bank's values never change; the action, description,
 * category, people and kind are the member's, proposed first by the import.
 */
@Entity
@Table(name = "import_draft_rows")
public class ImportDraftRow {
    private static final int DESCRIPTION_LENGTH = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "draft_id")
    private ImportDraft draft;

    private int position;
    private LocalDate date;

    /** Signed: negative is money out, positive money in. */
    private BigDecimal amount;

    private String sourceText;
    private String sourceRef;

    @Enumerated(EnumType.STRING)
    private ImportAction action;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    @Enumerated(EnumType.STRING)
    private TransactionKind kind;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "link_transaction_id")
    private Transaction linkTransaction;

    private boolean categorySuggested;
    private boolean peopleSuggested;
    private boolean touched;

    @OneToMany(mappedBy = "row", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ImportDraftRowPerson> people = new ArrayList<>();

    protected ImportDraftRow() {}

    /** A row as the parser read it: to import, or already imported, described by the bank's text. */
    ImportDraftRow(
            ImportDraft draft,
            int position,
            LocalDate date,
            BigDecimal amount,
            String sourceText,
            @Nullable String sourceRef,
            boolean alreadyImported,
            List<Share> importer) {
        this.draft = draft;
        this.position = position;
        this.date = date;
        this.amount = amount;
        this.sourceText = sourceText;
        this.sourceRef = sourceRef;
        this.action = alreadyImported ? ImportAction.ALREADY_IMPORTED : ImportAction.IMPORT;
        this.description = sourceText.substring(0, Math.min(sourceText.length(), DESCRIPTION_LENGTH));
        replacePeople(importer);
    }

    /** The import found the transaction this row already is. Only a row to import can be linked. */
    public void proposeLink(Transaction target) {
        if (action != ImportAction.IMPORT) {
            throw new IllegalStateException("Only a row to import can be proposed for a link.");
        }
        action = ImportAction.LINK;
        linkTransaction = target;
    }

    /** The import remembers a category and people for this bank text; both are marked as suggested. */
    public void suggest(@Nullable Category suggestedCategory, @Nullable List<Share> suggestedPeople) {
        if (suggestedCategory != null) {
            category = suggestedCategory;
            categorySuggested = true;
        }
        if (suggestedPeople != null && !suggestedPeople.isEmpty()) {
            replacePeople(suggestedPeople);
            peopleSuggested = true;
        }
    }

    /** The import recognised the text as a neutral movement: the kind is proposed and the category dropped. */
    public void proposeKind(TransactionKind proposed) {
        kind = proposed;
        category = null;
        categorySuggested = false;
    }

    /**
     * Applies the member's choices. An already imported row is fixed and cannot be chosen; a LINK needs a target; a
     * neutral kind takes no category. A field the member changes loses its suggested mark.
     */
    public void change(ImportRowChange change) {
        if (action == ImportAction.ALREADY_IMPORTED) {
            throw new TransactionExceptions.ImportRowInvalidException("An already imported row cannot be changed.");
        }
        if (change.action() == ImportAction.ALREADY_IMPORTED) {
            throw new TransactionExceptions.ImportRowInvalidException("A row cannot be set as already imported.");
        }
        if (change.action() == ImportAction.LINK && change.linkTarget() == null) {
            throw new TransactionExceptions.ImportRowInvalidException("A link needs the transaction it confirms.");
        }
        if (change.description().isBlank()) {
            throw new TransactionExceptions.ImportRowInvalidException("The description cannot be blank.");
        }
        Category newCategory = change.kind() != null && change.kind().isNeutral() ? null : change.category();
        if (!sameCategory(newCategory, category)) {
            categorySuggested = false;
        }
        if (!partiesOf(change.people()).equals(partiesOf(currentPeople()))) {
            peopleSuggested = false;
            replacePeople(change.people());
        }
        action = change.action();
        linkTransaction = change.action() == ImportAction.LINK ? change.linkTarget() : null;
        description = change.description();
        category = newCategory;
        kind = change.kind();
        touched = true;
    }

    /** A row the member looked at and changed counts in "continue review". */
    public boolean isTouched() {
        return touched;
    }

    public TransactionType type() {
        return amount.signum() > 0 ? TransactionType.CREDIT : TransactionType.DEBIT;
    }

    private void replacePeople(List<Share> shares) {
        people.clear();
        shares.forEach(share -> people.add(new ImportDraftRowPerson(this, share)));
    }

    public List<Share> currentPeople() {
        return people.stream().map(ImportDraftRowPerson::toShare).toList();
    }

    private static List<String> partiesOf(List<Share> shares) {
        return shares.stream().map(Share::key).sorted().toList();
    }

    private static boolean sameCategory(@Nullable Category first, @Nullable Category second) {
        return Objects.equals(first, second)
                || (first != null
                        && second != null
                        && first.getId() != null
                        && first.getId().equals(second.getId()));
    }

    public Long getId() {
        return id;
    }

    public ImportDraft getDraft() {
        return draft;
    }

    public int getPosition() {
        return position;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSourceText() {
        return sourceText;
    }

    public @Nullable String getSourceRef() {
        return sourceRef;
    }

    public ImportAction getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }

    public @Nullable Category getCategory() {
        return category;
    }

    public @Nullable TransactionKind getKind() {
        return kind;
    }

    public @Nullable Transaction getLinkTransaction() {
        return linkTransaction;
    }

    public boolean isCategorySuggested() {
        return categorySuggested;
    }

    public boolean isPeopleSuggested() {
        return peopleSuggested;
    }

    public List<ImportDraftRowPerson> getPeople() {
        return Collections.unmodifiableList(people);
    }
}
