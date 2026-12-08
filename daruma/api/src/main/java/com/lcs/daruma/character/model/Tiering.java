package com.lcs.daruma.character.model;

import java.util.List;

/** Ranks a value against ascending thresholds; there is one more name than thresholds (the one below the first). */
final class Tiering {

    private Tiering() {}

    static Tier rank(double value, List<Double> thresholds, List<String> names) {
        int index = 0;
        while (index < thresholds.size() && thresholds.get(index) <= value) {
            index++;
        }
        if (index == thresholds.size()) {
            return new Tier(index, names.get(index), null, 100);
        }
        double lower = index == 0 ? 0 : thresholds.get(index - 1);
        double upper = thresholds.get(index);
        return new Tier(index, names.get(index), names.get(index + 1), (value - lower) / (upper - lower) * 100);
    }

    /** The tier of a continuous position (an index plus a fraction), as the mean of several lifts gives. */
    static Tier fromPosition(double position, List<String> names) {
        int top = names.size() - 1;
        if (position >= top) {
            return new Tier(top, names.get(top), null, 100);
        }
        int index = (int) Math.floor(position);
        return new Tier(index, names.get(index), names.get(index + 1), (position - index) * 100);
    }
}
