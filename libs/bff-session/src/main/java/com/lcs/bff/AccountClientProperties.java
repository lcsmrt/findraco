package com.lcs.bff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;

/**
 * The app as a client of the account: the account's issuer (its public origin, where every endpoint lives) and the
 * app's client id and secret, as the account registered them.
 */
public record AccountClientProperties(
        @NotNull URI issuer,
        @NotBlank String clientId,
        @NotBlank String clientSecret) {

    /** An endpoint of the account, by path. */
    public URI endpoint(String path) {
        return URI.create(issuer.toString().replaceAll("/+$", "") + path);
    }
}
