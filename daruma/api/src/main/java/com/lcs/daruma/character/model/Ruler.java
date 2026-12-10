package com.lcs.daruma.character.model;

import java.util.List;

/** A piecewise-linear ruler from a measure to a 0-100 position and back; both lists ascend and have one size. */
public record Ruler(List<Double> values, List<Double> positions) {

    public Ruler {
        if (values.size() != positions.size() || values.size() < 2) {
            throw new IllegalArgumentException("a ruler needs matching lists of at least two points");
        }
    }

    /** The position of a value, clamped to the first and last positions outside the values. */
    public double position(double value) {
        return interpolate(value, values, positions);
    }

    /** The value at a position: the inverse of {@link #position}. */
    public double value(double position) {
        return interpolate(position, positions, values);
    }

    private static double interpolate(double x, List<Double> from, List<Double> to) {
        int last = from.size() - 1;
        if (x <= from.get(0)) {
            return to.get(0);
        }
        if (x >= from.get(last)) {
            return to.get(last);
        }
        int i = 1;
        while (from.get(i) < x) {
            i++;
        }
        double span = from.get(i) - from.get(i - 1);
        return to.get(i - 1) + (x - from.get(i - 1)) / span * (to.get(i) - to.get(i - 1));
    }
}
