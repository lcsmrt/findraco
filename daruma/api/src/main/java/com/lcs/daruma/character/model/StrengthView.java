package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * One line's strength under a {@link RepFilter}: the points, oldest first; the headline, the best point of the last 60
 * days, else the last point with {@code stale} set; the change from the first point to the headline (empty with one
 * point); and how many sets the filter left out.
 */
public record StrengthView(
        List<StrengthPoint> points,
        Optional<StrengthPoint> headline,
        boolean stale,
        OptionalDouble changeKg,
        int hiddenSets) {}
