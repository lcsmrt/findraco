package com.lcs.findraco.transaction.service;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.plan.model.PlanMembership;
import com.lcs.findraco.plan.service.PlanAuthorization;
import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.plan.service.PlanService;
import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionParticipant;
import com.lcs.findraco.transaction.model.TransactionType;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * What the plan remembers about a bank text: the category and the people of the most recently created active
 * transaction with the same normalised text. A suggestion drops what can no longer apply: a category that is gone or
 * of the other type, a member who left, a contact archived since, and any person the caller could not attribute to.
 */
@Component
public class ImportMemory {

    private final TransactionRepository transactionRepository;
    private final PlanService planService;
    private final PlanAuthorization planAuthorization;

    public ImportMemory(
            TransactionRepository transactionRepository, PlanService planService, PlanAuthorization planAuthorization) {
        this.transactionRepository = transactionRepository;
        this.planService = planService;
        this.planAuthorization = planAuthorization;
    }

    /** Suggests a category and people to every row to import that has no kind. */
    public void suggest(PlanContext ctx, List<ImportDraftRow> rows) {
        List<ImportDraftRow> asking = rows.stream()
                .filter(row -> row.getAction() == ImportAction.IMPORT && row.getKind() == null)
                .toList();
        if (asking.isEmpty()) {
            return;
        }
        String[] texts =
                asking.stream().map(ImportDraftRow::getSourceText).distinct().toArray(String[]::new);
        Map<String, Long> rememberedIds = new HashMap<>();
        for (Object[] found : transactionRepository.findRememberedByBankText(ctx.planId(), texts)) {
            rememberedIds.put((String) found[0], ((Number) found[1]).longValue());
        }
        if (rememberedIds.isEmpty()) {
            return;
        }

        List<Transaction> remembered = transactionRepository.findAllWithDetailsByIdIn(rememberedIds.values());
        transactionRepository.fetchParticipants(remembered);
        Map<Long, Transaction> byId = new HashMap<>();
        remembered.forEach(transaction -> byId.put(transaction.getId(), transaction));
        Set<Long> memberIds = new HashSet<>();
        for (PlanMembership membership : planService.findMemberships(ctx.planId())) {
            memberIds.add(membership.getUser().getId());
        }
        boolean mayAttribute = planAuthorization.canAttributeToOthers(ctx.role());

        for (ImportDraftRow row : asking) {
            Transaction source = byId.get(rememberedIds.get(row.getSourceText()));
            if (source == null) {
                continue;
            }
            Category category = source.getCategory();
            boolean categoryFits = category != null && category.getType() == row.type();
            row.suggest(categoryFits ? category : null, mayAttribute ? people(source, row, memberIds) : List.of());
        }
    }

    private static List<Share> people(Transaction source, ImportDraftRow row, Set<Long> memberIds) {
        return source.getParticipants().stream()
                .filter(participant -> stillApplies(participant, row, memberIds))
                .map(TransactionParticipant::toShare)
                .map(share -> share.withAmount(null))
                .toList();
    }

    /** A contact's share is money lent out, so it exists on an expense only. */
    private static boolean stillApplies(TransactionParticipant participant, ImportDraftRow row, Set<Long> memberIds) {
        if (participant.getContact() != null) {
            return row.type() == TransactionType.DEBIT
                    && !participant.getContact().isArchived();
        }
        return memberIds.contains(participant.getMember().getId());
    }
}
