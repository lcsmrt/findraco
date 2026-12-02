package com.lcs.findraco.transaction.request;

import org.jspecify.annotations.Nullable;

/**
 * Someone a review row is attributed to.
 *
 * @param memberId a member of the plan; exactly one of {@code memberId} and {@code contactId} is sent.
 * @param contactId a contact of the plan; only an expense takes one.
 */
public record ImportPersonRequest(
        @Nullable Long memberId, @Nullable Long contactId) {}
