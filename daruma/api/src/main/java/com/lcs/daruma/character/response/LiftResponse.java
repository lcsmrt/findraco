package com.lcs.daruma.character.response;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * One ruler lift: the set its estimate came from ({@code setKg} x {@code setReps}; for a bodyweight lift {@code setKg}
 * is the added load and {@code bodyweight} is set) and, with a profile, the estimated ratio to bodyweight and tier.
 * {@code needsShortSet} says the lift has sets only above 10 reps, so it has no set, ratio nor tier. No 1RM in kg.
 */
public record LiftResponse(
        Exercise exercise,
        String name,
        @Nullable Double setKg,
        @Nullable Integer setReps,
        boolean bodyweight,
        LocalDate lastSetOn,
        @Nullable Double ratio,
        @Nullable String tier,
        @Nullable String nextTier,
        @Nullable Double progressPercent,
        boolean needsShortSet) {}
