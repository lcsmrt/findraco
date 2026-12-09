package com.lcs.account.oauth.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The OpenID Provider. {@code issuer} is the origin its metadata names; {@code clients} the first-party apps, by
 * client id; {@code resources} the MCP resources connectors get tokens for, by name (each with its canonical URL, the
 * {@code aud} of its tokens, and its scopes), {@code defaultResource} the one a connector request that names none is
 * for; {@code signingKey} the path of the PKCS#8 PEM holding the RSA key that signs every token: a key generated at
 * startup would invalidate every live token on each deploy, so the application refuses to start without one. {@code
 * grantPurgeCron} is when the daily job deletes expired grants (a Spring cron expression, or {@code -} for never).
 */
@Validated
@ConfigurationProperties("app.oauth")
public record OAuthProperties(
        @NotNull URI issuer,
        @NotEmpty Map<String, @Valid FirstPartyClient> clients,
        @NotEmpty Map<String, @Valid OAuthResource> resources,
        @NotBlank String defaultResource,
        @NotNull Path signingKey,
        @NotNull @Valid CimdProperties cimd,
        @NotBlank String grantPurgeCron) {

    public OAuthResource defaultResourceEntry() {
        return resources.get(defaultResource);
    }

    /** The resource whose canonical URL is {@code uri}, if any. */
    public Optional<OAuthResource> resourceByUri(Object uri) {
        return resources.values().stream()
                .filter(resource -> resource.uri().toString().equals(uri))
                .findFirst();
    }

    /** Every scope of every resource, sorted. */
    public Set<String> allScopes() {
        Set<String> scopes = new TreeSet<>();
        resources.values().forEach(resource -> scopes.addAll(resource.scopes()));
        return scopes;
    }

    @AssertTrue(message = "resources must hold the default-resource entry")
    public boolean isDefaultResourceConfigured() {
        return resources != null && resources.containsKey(defaultResource);
    }
}
