package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Endurance: the latest VO2max after detraining, with its source and date, stale after 120 days. {@code profileMissing}
 * means the sex or birth date is missing.
 */
public record Resistencia(
        OptionalDouble vo2max,
        String source,
        LocalDate measuredOn,
        boolean stale,
        Optional<Level> level,
        OptionalDouble nextVo2max,
        boolean profileMissing) {}
