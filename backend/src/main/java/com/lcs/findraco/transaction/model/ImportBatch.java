package com.lcs.findraco.transaction.model;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One committed import: who, when, which file, how many rows it created, linked and left out, and for each link the
 * state the linked transaction had before. Undoing it reverts all of that once.
 */
@Entity
@Table(name = "import_batches")
public class ImportBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User importedBy;

    private String fileName;
    private Instant importedAt;
    private int createdCount;
    private int linkedCount;
    private int ignoredCount;
    private Instant undoneAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "undone_by")
    private User undoneBy;

    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ImportBatchLink> links = new ArrayList<>();

    protected ImportBatch() {}

    public static ImportBatch record(
            Plan plan, User importedBy, String fileName, Instant now, int created, int linked, int ignored) {
        ImportBatch batch = new ImportBatch();
        batch.plan = plan;
        batch.importedBy = importedBy;
        batch.fileName = fileName;
        batch.importedAt = now;
        batch.createdCount = created;
        batch.linkedCount = linked;
        batch.ignoredCount = ignored;
        return batch;
    }

    /** Keeps what {@code target} was before this import linked it, to give it back on undo. */
    public void recordLink(Transaction target, Confirmation previousConfirmation, LocalDate previousStartDate) {
        links.add(new ImportBatchLink(this, target, previousConfirmation, previousStartDate));
    }

    /** Marks the batch undone; a batch is undone once. */
    public void undo(User by, Instant now) {
        if (undoneAt != null) {
            throw new TransactionExceptions.ImportBatchAlreadyUndoneException();
        }
        undoneAt = now;
        undoneBy = by;
    }

    public boolean isUndone() {
        return undoneAt != null;
    }

    public Long getId() {
        return id;
    }

    public Plan getPlan() {
        return plan;
    }

    public @Nullable User getImportedBy() {
        return importedBy;
    }

    public String getFileName() {
        return fileName;
    }

    public Instant getImportedAt() {
        return importedAt;
    }

    public int getCreatedCount() {
        return createdCount;
    }

    public int getLinkedCount() {
        return linkedCount;
    }

    public int getIgnoredCount() {
        return ignoredCount;
    }

    public @Nullable Instant getUndoneAt() {
        return undoneAt;
    }

    public @Nullable User getUndoneBy() {
        return undoneBy;
    }

    public List<ImportBatchLink> getLinks() {
        return Collections.unmodifiableList(links);
    }
}
