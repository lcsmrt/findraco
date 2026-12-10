package com.lcs.daruma.character.model;

import java.util.Optional;

/** A step of the one ladder: 8 tiers of 4 divisions (IV lowest to I), step 0 to 31, with the position it came from. */
public record Level(double position, int step) {

    public String tier() {
        return Ladder.TIERS.get(step / Ladder.DIVISIONS.size());
    }

    public String division() {
        return Ladder.DIVISIONS.get(step % Ladder.DIVISIONS.size());
    }

    public String name() {
        return nameOf(step);
    }

    /** The name of the next step; empty at the top (Lenda I). */
    public Optional<String> next() {
        return step >= Ladder.STEPS - 1 ? Optional.empty() : Optional.of(nameOf(step + 1));
    }

    private static String nameOf(int step) {
        return Ladder.TIERS.get(step / Ladder.DIVISIONS.size()) + " "
                + Ladder.DIVISIONS.get(step % Ladder.DIVISIONS.size());
    }
}
