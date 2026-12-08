package com.lcs.daruma.shared.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * What Daruma needs to know about the issuer of its tokens, read from the same {@code app.oauth.*} keys the
 * authorization server uses (the products share configuration, not classes): the {@code issuer} its tokens name, the
 * {@code jwksUri} where the issuer publishes the keys that sign them, the
 * {@code darumaApiAudience} of the PWA's access tokens and the canonical URL of its MCP resource.
 */
@Validated
@ConfigurationProperties("app.oauth")
public record DarumaAuthProperties(
        @NotNull URI issuer,
        @NotNull URI jwksUri,
        @NotNull URI darumaApiAudience,
        @NotEmpty Map<String, @Valid McpResource> resources) {

    /** The key of Daruma's MCP resource among {@code app.oauth.resources}. */
    public static final String MCP_RESOURCE = "daruma-mcp";

    /** An OAuth resource entry; Daruma reads only its canonical URL. */
    public record McpResource(@NotNull URI uri) {}

    /** The canonical URL of Daruma's MCP endpoint: the audience its connector's tokens carry. */
    public URI mcpResource() {
        return resources.get(MCP_RESOURCE).uri();
    }

    @AssertTrue(message = "resources must hold the daruma-mcp resource")
    public boolean isMcpResourceConfigured() {
        return resources != null && resources.containsKey(MCP_RESOURCE);
    }
}
