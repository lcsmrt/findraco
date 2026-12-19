package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;

/**
 * One set entry of a session: the machine's base weight at the time plus what was added, for {@code sets} x {@code
 * reps}, on {@code machine} ({@code machineId}); a unilateral set's load and reps are per side. A {@code warmup} set is
 * kept and shown but never counts toward strength, records or suggestions.
 */
public record SetInput(
        Exercise exercise,
        double baseKg,
        double addedKg,
        int sets,
        int reps,
        long machineId,
        String machine,
        boolean unilateral,
        boolean warmup) {

    /** A working set (not a warm-up). */
    public SetInput(
            Exercise exercise,
            double baseKg,
            double addedKg,
            int sets,
            int reps,
            long machineId,
            String machine,
            boolean unilateral) {
        this(exercise, baseKg, addedKg, sets, reps, machineId, machine, unilateral, false);
    }

    /** A bilateral set of the exercise's own machine, as the engine's rules see a set before machines were told. */
    public SetInput(Exercise exercise, double baseKg, double addedKg, int sets, int reps) {
        this(exercise, baseKg, addedKg, sets, reps, 0, exercise.displayName(), false);
    }

    public double totalKg() {
        return baseKg + addedKg;
    }
}
