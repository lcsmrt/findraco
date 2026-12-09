package com.lcs.account.oauth.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;

/**
 * An app of ours that signs its users in here: a confidential client ({@code client_secret_basic}) whose redirect,
 * post-logout and back-channel logout URIs are exact. {@code displayName} names it on the account's pages ("to continue
 * to Daruma") and {@code homeUri} is where they send the user back to.
 */
public record FirstPartyClient(
        @NotBlank String displayName,
        @NotBlank @Size(min = 32) String secret,
        @NotNull URI homeUri,
        @NotNull URI redirectUri,
        @NotNull URI postLogoutRedirectUri,
        @NotNull URI backChannelLogoutUri) {}
