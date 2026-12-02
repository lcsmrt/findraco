package com.lcs.findraco.transaction.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** A transaction an import linked to a bank row, with the status and date it had before, for the undo. */
@Entity
@Table(name = "import_batch_links")
public class ImportBatchLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id")
    private ImportBatch batch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;

    @Enumerated(EnumType.STRING)
    private Confirmation previousConfirmation;

    private LocalDate previousStartDate;

    protected ImportBatchLink() {}

    ImportBatchLink(
            ImportBatch batch,
            Transaction transaction,
            Confirmation previousConfirmation,
            LocalDate previousStartDate) {
        this.batch = batch;
        this.transaction = transaction;
        this.previousConfirmation = previousConfirmation;
        this.previousStartDate = previousStartDate;
    }

    public ImportBatch getBatch() {
        return batch;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public Confirmation getPreviousConfirmation() {
        return previousConfirmation;
    }

    public LocalDate getPreviousStartDate() {
        return previousStartDate;
    }
}
