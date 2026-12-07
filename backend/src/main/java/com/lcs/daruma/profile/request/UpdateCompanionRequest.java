package com.lcs.daruma.profile.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The companion the player picks: {@code cat} or {@code dog}. */
public record UpdateCompanionRequest(
        @NotNull @Size(max = 3) @Pattern(regexp = "cat|dog") String companion) {}
