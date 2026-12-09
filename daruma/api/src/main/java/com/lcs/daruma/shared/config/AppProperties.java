package com.lcs.daruma.shared.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The build version, shown in the API document. */
@Validated
@ConfigurationProperties("app")
public record AppProperties(@NotBlank String version) {}
