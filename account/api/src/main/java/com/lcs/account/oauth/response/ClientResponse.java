package com.lcs.account.oauth.response;

import org.jspecify.annotations.Nullable;

/**
 * What the account's pages show about a client: its name, the host it sends the user back to, and, for a first-party
 * app, the address of its home ("return to Daruma"); a connector has none.
 */
public record ClientResponse(
        String name, String redirectHost, @Nullable String homeUri) {}
