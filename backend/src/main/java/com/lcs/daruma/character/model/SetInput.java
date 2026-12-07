package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;

/** One set entry of a session: the gym's base weight at the time plus what was added, for {@code sets} x {@code reps}. */
public record SetInput(Exercise exercise, double baseKg, double addedKg, int sets, int reps) {

    public double totalKg() {
        return baseKg + addedKg;
    }
}
