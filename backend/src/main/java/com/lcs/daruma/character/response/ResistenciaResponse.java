package com.lcs.daruma.character.response;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Resistência: the latest VO2max after detraining, where it came from and its rating. */
public record ResistenciaResponse(
        @Nullable Double vo2max,
        @Nullable String source,
        @Nullable LocalDate measuredOn,
        boolean stale,
        @Nullable String tier,
        @Nullable String nextTier,
        @Nullable Double progressPercent,
        @Nullable Double change30d) {}
