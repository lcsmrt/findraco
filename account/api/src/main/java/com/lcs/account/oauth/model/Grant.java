package com.lcs.account.oauth.model;

import org.jspecify.annotations.Nullable;

/**
 * A grant the provider issued: its id, the client it went to and, for an app's sign-in, the account session it came
 * from (the ID token's {@code sid}); a connector's grant has none.
 */
public record Grant(
        String id,
        String clientId,
        String subject,
        @Nullable String sid) {}
