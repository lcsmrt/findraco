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
 * Daruma's OAuth resources: the canonical URL of its MCP endpoint, the audience the account names in its connector's
 * tokens. Who issues them is the account ({@code app.bff.account.issuer}).
 */
@Validated
@ConfigurationProperties("app.oauth")
public record DarumaAuthProperties(@NotEmpty Map<String, @Valid McpResource> resources) {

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
