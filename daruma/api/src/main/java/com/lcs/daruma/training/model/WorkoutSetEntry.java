package com.lcs.daruma.training.model;

import org.jspecify.annotations.Nullable;

/**
 * One set entry as told: the exercise (catalog code or Portuguese name), the machine by id or by name (neither: the
 * gym's own choice), the load added to the base, the sets x reps and whether they were done one side at a time (load
 * and reps per side); not told, the
 * exercise's default), and whether it was a warm-up (not told: a working set).
 */
public record WorkoutSetEntry(
        String exercise,
        @Nullable Long machineId,
        @Nullable String machine,
        double addedKg,
        int sets,
        int reps,
        @Nullable Boolean unilateral,
        @Nullable Boolean warmup) {}
