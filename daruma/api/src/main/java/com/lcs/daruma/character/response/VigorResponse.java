package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/**
 * Vigor: sleep quality over 90 days; no value and no level while fewer than {@code minNights} nights are recorded.
 * {@code nextValue} is the score that reaches the next division.
 */
public record VigorResponse(
        @Nullable Double value,
        int nights,
        int minNights,
        @Nullable LevelResponse level,
        @Nullable Double nextValue) {}
