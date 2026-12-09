package com.lcs.daruma.shared.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Daruma's database: its own ({@code url}), reached as its own role, which owns schema {@code daruma}.
 * {@code poolMaxSize} bounds its connections on the shared Postgres.
 */
@Validated
@ConfigurationProperties("app.daruma.datasource")
public record DarumaDataSourceProperties(
        @NotBlank String url,
        @NotBlank String username,
        @NotBlank String password,
        @Min(1) @Max(20) int poolMaxSize) {}
