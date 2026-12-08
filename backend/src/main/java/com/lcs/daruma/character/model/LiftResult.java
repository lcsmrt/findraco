package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * One ruler lift: the set its estimate came from, the day of its last set and, with a profile, its ratio to bodyweight
 * and tier. A lift with sets only above the rep cap has no source, no ratio and {@code needsShortSet}. The estimate
 * itself never leaves the engine.
 */
public record LiftResult(
        Exercise exercise,
        Optional<SourceSet> source,
        LocalDate lastSetOn,
        OptionalDouble ratio,
        Optional<Tier> tier,
        boolean needsShortSet) {}
