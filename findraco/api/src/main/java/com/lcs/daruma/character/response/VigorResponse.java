package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** Vigor: sleep quality over 90 days; no value while fewer than 7 nights are recorded. */
public record VigorResponse(
        @Nullable Double value,
        int nights,
        @Nullable String tier,
        @Nullable String nextTier,
        @Nullable Double progressPercent,
        @Nullable Double change30d) {}
