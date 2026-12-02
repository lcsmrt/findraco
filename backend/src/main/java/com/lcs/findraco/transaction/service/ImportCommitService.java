package com.lcs.findraco.transaction.service;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.service.PlanAuthorization;
import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.ImportBatch;
import com.lcs.findraco.transaction.model.ImportDraft;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.repository.ImportBatchRepository;
import com.lcs.findraco.transaction.repository.ImportDraftRepository;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.transaction.response.ImportCommitResponse;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Turns a member's draft into transactions and links, as one batch, or into nothing. Commits of one plan run one after
 * the other: the second sees the bank rows the first stored and leaves them out, so a file reviewed by two members is
 * stored once. What changed since the review is settled here: a row whose bank reference is stored is left out, and a
 * link whose transaction is gone, taken or no longer the same amount imports as a new transaction.
 */
@Service
public class ImportCommitService {

    /** Keeps the import lock keys apart from any other advisory lock keyed by a plan id. */
    private static final long IMPORT_LOCK_NAMESPACE = 1L << 40;

    private final ImportDraftService draftService;
    private final ImportDraftRepository draftRepository;
    private final ImportBatchRepository batchRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;
    private final PlanAuthorization planAuthorization;
    private final EntityManager entityManager;
    private final Clock clock;

    public ImportCommitService(
            ImportDraftService draftService,
            ImportDraftRepository draftRepository,
            ImportBatchRepository batchRepository,
            TransactionRepository transactionRepository,
            TransactionService transactionService,
            PlanAuthorization planAuthorization,
            EntityManager entityManager,
            Clock clock) {
        this.draftService = draftService;
        this.draftRepository = draftRepository;
        this.batchRepository = batchRepository;
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
        this.planAuthorization = planAuthorization;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional
    public ImportCommitResponse commit(PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        entityManager
                .createNativeQuery("SELECT 1 FROM (SELECT pg_advisory_xact_lock(?1)) AS locked")
                .setParameter(1, IMPORT_LOCK_NAMESPACE + ctx.planId())
                .getSingleResult();

        ImportDraft draft = draftService.find(ctx);
        Plan plan = entityManager.getReference(Plan.class, ctx.planId());
        User importer = entityManager.getReference(User.class, ctx.userId());

        Set<String> stored = transactionRepository.findExistingSourceRefs(
                plan,
                draft.getRows().stream()
                        .map(ImportDraftRow::getSourceRef)
                        .filter(Objects::nonNull)
                        .toList());
        Map<Long, Transaction> targets = lockedTargets(draft, plan);

        List<ImportDraftRow> toCreate = new ArrayList<>();
        Map<ImportDraftRow, Transaction> toLink = new HashMap<>();
        Set<Long> claimed = new HashSet<>();
        int ignored = 0;
        for (ImportDraftRow row : draft.getRows()) {
            boolean left = row.getAction() == ImportAction.IGNORE
                    || row.getAction() == ImportAction.ALREADY_IMPORTED
                    || (row.getSourceRef() != null && stored.contains(row.getSourceRef()));
            if (left) {
                ignored++;
            } else if (row.getAction() == ImportAction.LINK && linkable(row, targets, claimed)) {
                toLink.put(row, targets.get(row.getLinkTransaction().getId()));
                claimed.add(row.getLinkTransaction().getId());
            } else {
                toCreate.add(row);
            }
        }

        ImportBatch batch = batchRepository.save(ImportBatch.record(
                plan, importer, draft.getFileName(), clock.instant(), toCreate.size(), toLink.size(), ignored));
        toLink.forEach((row, target) -> {
            batch.recordLink(target, target.getConfirmation(), target.getStartDate());
            target.linkToBank(row.getSourceRef(), row.getSourceText(), row.getDate());
        });
        List<Transaction> created = new ArrayList<>();
        for (ImportDraftRow row : toCreate) {
            List<Share> people = transactionService
                    .requestedSplit(
                            ImportRowTransactions.requestsOf(row),
                            SplitMode.EQUAL,
                            TransactionService.KeptParties.NONE,
                            ctx)
                    .shares();
            Transaction transaction = Transaction.create(ImportRowTransactions.draftOf(row, plan, importer, people));
            transaction.joinImportBatch(batch);
            created.add(transaction);
        }
        transactionRepository.saveAll(created);
        draftRepository.delete(draft);
        return new ImportCommitResponse(toCreate.size(), toLink.size(), ignored);
    }

    /** The link targets still active in the plan, locked in id order so two commits never wait on each other. */
    private Map<Long, Transaction> lockedTargets(ImportDraft draft, Plan plan) {
        List<Long> ids = draft.getRows().stream()
                .filter(row -> row.getAction() == ImportAction.LINK && row.getLinkTransaction() != null)
                .map(row -> row.getLinkTransaction().getId())
                .distinct()
                .toList();
        Map<Long, Transaction> targets = new HashMap<>();
        if (!ids.isEmpty()) {
            transactionRepository
                    .findActiveByIdInForUpdate(ids, plan)
                    .forEach(target -> targets.put(target.getId(), target));
        }
        return targets;
    }

    /** The target is still active, still no bank row, not taken by an earlier row, and still the row's type and amount. */
    private static boolean linkable(ImportDraftRow row, Map<Long, Transaction> targets, Set<Long> claimed) {
        if (row.getLinkTransaction() == null) {
            return false;
        }
        Transaction target = targets.get(row.getLinkTransaction().getId());
        return target != null
                && !claimed.contains(target.getId())
                && target.getSourceRef() == null
                && target.getSourceText() == null
                && target.getType() == row.type()
                && target.getAmount().compareTo(row.getAmount().abs()) == 0;
    }
}
