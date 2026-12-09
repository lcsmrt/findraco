package com.lcs.bff;

import org.jspecify.annotations.Nullable;

/** Who signed in, as the account's ID token names them: {@code subject} is the account's id of the user. */
public record AccountIdentity(
        String issuer,
        String subject,
        @Nullable String email,
        @Nullable String name) {}
