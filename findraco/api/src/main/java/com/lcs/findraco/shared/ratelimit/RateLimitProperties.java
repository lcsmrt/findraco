package com.lcs.findraco.shared.ratelimit;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** One rule per {@link RateLimit}; a missing rule fails startup instead of leaving a route unlimited. */
@Validated
@ConfigurationProperties("app.rate-limit")
public record RateLimitProperties(
        @NotNull @Valid RateLimitRule importUser,
        @NotNull @Valid RateLimitRule mcpUser) {

    public RateLimitRule rule(RateLimit limit) {
        return switch (limit) {
            case IMPORT_USER -> importUser;
            case MCP_USER -> mcpUser;
        };
    }
}
