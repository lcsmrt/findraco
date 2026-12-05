package com.lcs.daruma.mcp.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** At most {@code rateLimitCapacity} tool calls per player in each {@code rateLimitPeriod}: it only bounds a loop. */
@Validated
@ConfigurationProperties("app.daruma.mcp")
public record DarumaMcpProperties(
        @Min(1) int rateLimitCapacity,
        @NotNull @DurationMin(seconds = 1) Duration rateLimitPeriod) {}
