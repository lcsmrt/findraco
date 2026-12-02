package com.lcs.findraco.transaction.service;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.TransactionDetails;
import com.lcs.findraco.transaction.model.TransactionDraft;
import com.lcs.findraco.transaction.request.TransactionParticipantRequest;
import com.lcs.findraco.user.model.User;
import java.util.List;

/** The transaction a review row creates, as the review and the commit both build it. */
final class ImportRowTransactions {

    private ImportRowTransactions() {}

    /** The people of a row as the split of a form asks for them, so the form's rules decide who may be on it. */
    static List<TransactionParticipantRequest> requestsOf(ImportDraftRow row) {
        return row.getPeople().stream()
                .map(person -> new TransactionParticipantRequest(
                        person.getMember() != null ? person.getMember().getId() : null,
                        person.getContact() != null ? person.getContact().getId() : null,
                        null))
                .toList();
    }

    /** The row's own choices and the bank's values, split equally among {@code people}; the importer creates it. */
    static TransactionDraft draftOf(ImportDraftRow row, Plan plan, User importer, List<Share> people) {
        TransactionDetails details = new TransactionDetails(
                row.getCategory(),
                row.type(),
                row.getAmount().abs(),
                row.getDescription(),
                row.getDate(),
                null,
                null,
                row.getKind());
        return new TransactionDraft(
                plan,
                importer,
                details,
                SplitMode.EQUAL,
                people,
                List.of(),
                row.getSourceRef(),
                row.getSourceText(),
                null);
    }
}
