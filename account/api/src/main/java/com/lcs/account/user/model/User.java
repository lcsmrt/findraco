package com.lcs.account.user.model;

import java.time.Instant;

/** An account: the canonical identity every app keys its local profile by ({@code id} is the token's {@code sub}). */
public record User(long id, String email, String name, String passwordHash, Instant createdAt) {

    /** The subject of the tokens issued to this user, and the principal name their grants and sessions carry. */
    public String subject() {
        return String.valueOf(id);
    }
}
