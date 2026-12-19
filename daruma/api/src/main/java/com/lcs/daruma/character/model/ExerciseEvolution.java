package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One progression line's Evolução: its strength up to 10 reps and with every set, and its record table (fewest reps
 * first). {@code bodyweightMissing}: a bodyweight exercise with no weight recorded, so no estimate.
 */
public record ExerciseEvolution(
        Exercise exercise,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        boolean bodyweightMissing,
        StrengthView upToTen,
        StrengthView all,
        List<RepRecord> records) {}
