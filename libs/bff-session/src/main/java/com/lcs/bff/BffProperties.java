package com.lcs.bff;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The BFF of one app. {@code app} names its routes ({@code /api/<app>/sign-in}) and its session cookie ({@code
 * __Host-<APP>SESSION}); {@code origin} is the public origin its web and API share, where the account sends the user
 * back; {@code account} is how it reaches the account.
 */
@Validated
@ConfigurationProperties("app.bff")
public record BffProperties(
        @NotNull @Pattern(regexp = "[a-z]+") String app,
        @NotNull URI origin,
        @NotNull @Valid AccountClientProperties account) {

    /** An absolute URL on the app's origin, by path. */
    public String originUrl(String path) {
        return origin.toString().replaceAll("/+$", "") + path;
    }
}
