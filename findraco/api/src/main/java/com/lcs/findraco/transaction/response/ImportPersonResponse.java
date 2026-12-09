package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.ImportDraftRowPerson;
import com.lcs.findraco.transaction.model.TransactionParticipant;
import org.jspecify.annotations.Nullable;

/** A person a review row is attributed to: a member ({@code memberId}) or a contact ({@code contactId}). */
public record ImportPersonResponse(
        @Nullable Long memberId, @Nullable Long contactId, String name) {

    public static ImportPersonResponse from(ImportDraftRowPerson person) {
        if (person.getContact() != null) {
            return new ImportPersonResponse(
                    null, person.getContact().getId(), person.getContact().getName());
        }
        return new ImportPersonResponse(
                person.getMember().getId(), null, person.getMember().getName());
    }

    public static ImportPersonResponse from(TransactionParticipant participant) {
        if (participant.getContact() != null) {
            return new ImportPersonResponse(
                    null,
                    participant.getContact().getId(),
                    participant.getContact().getName());
        }
        return new ImportPersonResponse(
                participant.getMember().getId(), null, participant.getMember().getName());
    }
}
