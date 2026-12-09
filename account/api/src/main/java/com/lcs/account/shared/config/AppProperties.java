package com.lcs.account.shared.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The account's public origin (links sent by e-mail, redirects to its pages) and the build version. */
@Validated
@ConfigurationProperties("app")
public record AppProperties(@NotNull URI url, @NotBlank String version) {}
