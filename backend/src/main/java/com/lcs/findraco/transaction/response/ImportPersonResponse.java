package com.lcs.findraco.transaction.response;

import com.lcs.findraco.transaction.model.ImportDraftRowPerson;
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
}
