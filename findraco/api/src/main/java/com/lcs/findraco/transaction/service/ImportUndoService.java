package com.lcs.findraco.transaction.service;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.model.PlanRole;
import com.lcs.findraco.plan.service.PlanAuthorization;
import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.transaction.model.ImportBatch;
import com.lcs.findraco.transaction.model.ImportBatchLink;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionDeletion;
import com.lcs.findraco.transaction.repository.ImportBatchRepository;
import com.lcs.findraco.transaction.repository.TransactionDeletionRepository;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.transaction.request.ImportBatchFilter;
import com.lcs.findraco.transaction.response.ImportBatchResponse;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The plan's past imports and the undo of one: the rows it created go to the trash as one entry, restorable like any
 * deletion, and each transaction it linked gives back the bank row. A contributor sees and undoes their own imports
 * only, as they do in the trash.
 */
@Service
public class ImportUndoService {

    private final ImportBatchRepository batchRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionDeletionRepository deletionRepository;
    private final PlanAuthorization planAuthorization;
    private final EntityManager entityManager;
    private final Clock clock;

    public ImportUndoService(
            ImportBatchRepository batchRepository,
            TransactionRepository transactionRepository,
            TransactionDeletionRepository deletionRepository,
            PlanAuthorization planAuthorization,
            EntityManager entityManager,
            Clock clock) {
        this.batchRepository = batchRepository;
        this.transactionRepository = transactionRepository;
        this.deletionRepository = deletionRepository;
        this.planAuthorization = planAuthorization;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<ImportBatchResponse> list(ImportBatchFilter filter, PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        Plan plan = entityManager.getReference(Plan.class, ctx.planId());
        return batchRepository
                .findNewestFirst(plan, onlyImportedBy(ctx), PageRequest.of(filter.page(), filter.size()))
                .map(ImportBatchResponse::from);
    }

    /** Reverts the import, or refuses it with nothing changed; a batch is undone once. */
    @Transactional
    public ImportBatchResponse undo(Long batchId, PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        Plan plan = entityManager.getReference(Plan.class, ctx.planId());
        User undoer = entityManager.getReference(User.class, ctx.userId());
        ImportBatch batch = batchRepository
                .findByIdAndPlanForUpdate(batchId, plan)
                .filter(found -> ctx.role() != PlanRole.CONTRIBUTOR
                        || (found.getImportedBy() != null
                                && found.getImportedBy().getId().equals(ctx.userId())))
                .orElseThrow(() -> new TransactionExceptions.ImportBatchNotFoundException(batchId));
        Instant now = clock.instant();
        batch.undo(undoer, now);

        List<Transaction> created = transactionRepository.findAllByImportBatchAndDeletionIsNull(batch);
        if (!created.isEmpty()) {
            TransactionDeletion deletion = deletionRepository.save(TransactionDeletion.ofImport(plan, undoer, now));
            created.forEach(transaction -> transaction.trash(deletion));
        }
        for (ImportBatchLink link : batch.getLinks()) {
            link.getTransaction().unlinkFromBank(link.getPreviousConfirmation(), link.getPreviousStartDate());
        }
        return ImportBatchResponse.from(batch);
    }

    private static Long onlyImportedBy(PlanContext ctx) {
        return ctx.role() == PlanRole.CONTRIBUTOR ? ctx.userId() : null;
    }
}
