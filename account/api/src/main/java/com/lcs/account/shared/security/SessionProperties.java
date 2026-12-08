package com.lcs.account.shared.security;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The account session expires after {@code ttl} without a request; each request restarts it. */
@Validated
@ConfigurationProperties("app.session")
public record SessionProperties(
        @NotNull @DurationMin(minutes = 1) Duration ttl) {}
