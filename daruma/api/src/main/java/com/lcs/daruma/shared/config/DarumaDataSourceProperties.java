package com.lcs.daruma.shared.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The database account of Daruma: the same server as findraco (its JDBC URL), a role of its own that sees only schema
 * {@code daruma}. {@code poolMaxSize} bounds its connections so Daruma cannot starve findraco's pool.
 */
@Validated
@ConfigurationProperties("app.daruma.datasource")
public record DarumaDataSourceProperties(
        @NotBlank String username,
        @NotBlank String password,
        @Min(1) @Max(20) int poolMaxSize) {}
