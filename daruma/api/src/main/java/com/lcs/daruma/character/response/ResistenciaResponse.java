package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.LevelMissing;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Resistência: the latest VO2max after detraining, where it came from, its level, why it has none and the VO2max
 * that reaches the next division.
 */
public record ResistenciaResponse(
        @Nullable Double vo2max,
        @Nullable String source,
        @Nullable LocalDate measuredOn,
        boolean stale,
        @Nullable LevelResponse level,
        @Nullable LevelMissing missing,
        @Nullable Double nextVo2max) {}
