package com.lcs.findraco.transaction.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Bounds of a bank file import. {@code maxBytes} is the file size, {@code maxRows} the data rows and
 * {@code maxErrors} the invalid lines listed in the answer. {@code draftExpiryCron} is when the daily job deletes the
 * reviews untouched for 30 days: a Spring cron expression, or {@code -} to turn the schedule and the startup run off.
 */
@Validated
@ConfigurationProperties("app.import")
public record ImportProperties(
        @Positive long maxBytes,
        @Positive int maxRows,
        @Positive int maxErrors,
        @NotBlank String draftExpiryCron) {}
