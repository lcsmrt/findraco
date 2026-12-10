package com.lcs.daruma.character.response;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * One ruler lift: the set its estimate came from ({@code setKg} x {@code setReps}; for a bodyweight lift {@code setKg}
 * is the added load and {@code bodyweight} is set) and, with a profile, the estimated ratio to bodyweight and level.
 * {@code nextKg} is the load at the same reps that reaches the next division (the added load for a bodyweight lift).
 * {@code needsShortSet} says the lift has sets only above 10 reps, so it has no set, ratio nor level. No 1RM in kg.
 */
public record LiftResponse(
        Exercise exercise,
        String name,
        @Nullable Double setKg,
        @Nullable Integer setReps,
        boolean bodyweight,
        LocalDate lastSetOn,
        @Nullable Double ratio,
        @Nullable LevelResponse level,
        @Nullable Double nextKg,
        boolean needsShortSet) {}
