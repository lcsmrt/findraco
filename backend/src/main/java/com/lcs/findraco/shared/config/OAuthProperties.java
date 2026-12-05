package com.lcs.findraco.shared.config;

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
 * The authorization server that issues Claude's tokens. {@code issuer} is the origin the server's metadata names,
 * {@code resources} the resources it issues tokens for, by name (each with its canonical URL, the {@code aud} of its
 * tokens, and its scopes), {@code defaultResource} the one a request that names none is for, {@code
 * darumaApiAudience} the audience of the access tokens of a Daruma session (its REST API, not an OAuth resource), and
 * {@code signingKey} the path of the PKCS#8 PEM holding the RSA key that signs them: a key generated at startup
 * would invalidate every live token on each deploy, so the application refuses to start without one. {@code
 * grantPurgeCron} is when the daily job deletes expired grants (a Spring cron expression, or {@code -} for never).
 */
// SPEC_DEVIATION: design.md sets app.oauth.issuer to https://<domain>/oauth2; the issuer is the bare origin.
// Reason: Spring's authorization server builds every endpoint URL as issuer + path (/oauth2/authorize), and with a
// single issuer serves its metadata only at /.well-known/oauth-authorization-server, which RFC 8414 pairs with an
// issuer without a path.
@Validated
@ConfigurationProperties("app.oauth")
public record OAuthProperties(
        @NotNull URI issuer,
        @NotEmpty Map<String, @Valid OAuthResource> resources,
        @NotBlank String defaultResource,
        @NotNull URI darumaApiAudience,
        @NotNull Path signingKey,
        @NotNull @Valid CimdProperties cimd,
        @NotBlank String grantPurgeCron) {

    /** The resource entry of findraco's own MCP endpoint. */
    public static final String FINDRACO_RESOURCE = "findraco";

    /** The canonical URL of findraco's MCP endpoint: the audience its connector's tokens carry. */
    public URI mcpResource() {
        return resources.get(FINDRACO_RESOURCE).uri();
    }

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

    @AssertTrue(message = "resources must hold the findraco resource and the default-resource entry")
    public boolean isDefaultResourceConfigured() {
        return resources != null && resources.containsKey(FINDRACO_RESOURCE) && resources.containsKey(defaultResource);
    }
}
