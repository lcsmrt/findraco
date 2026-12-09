package com.lcs.findraco.shared.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * findraco's OAuth resource: the canonical URL of its MCP endpoint, the audience the account names in its connector's
 * tokens. Who issues them is the account ({@code app.bff.account.issuer}).
 */
@Validated
@ConfigurationProperties("app.oauth")
public record OAuthProperties(@NotNull @Valid Resources resources) {

    /** The resources by name; findraco has one, its MCP endpoint. */
    public record Resources(@NotNull @Valid Resource findraco) {}

    /** An OAuth resource entry: its canonical URL. */
    public record Resource(@NotNull URI uri) {}

    /** The canonical URL of findraco's MCP endpoint: the audience its connector's tokens carry. */
    public URI mcpResource() {
        return resources.findraco().uri();
    }
}
