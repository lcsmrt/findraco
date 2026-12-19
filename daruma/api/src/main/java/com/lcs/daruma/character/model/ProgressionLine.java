package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.util.Comparator;
import org.jspecify.annotations.Nullable;

/**
 * One progression line: an exercise on one machine and side; a bilateral ruler lift is one line across gyms ({@code
 * gym}, {@code machineId} and {@code machine} unset) (TRR-02 AC6, TRR-03 AC2, D17).
 */
record ProgressionLine(
        Exercise exercise,
        @Nullable String gym,
        long machineId,
        @Nullable String machine,
        boolean unilateral) {

    /** By exercise, gym, machine and side, as the screens list the lines. */
    static final Comparator<ProgressionLine> ORDER = Comparator.comparing(ProgressionLine::exercise)
            .thenComparing(line -> String.valueOf(line.gym()))
            .thenComparing(line -> String.valueOf(line.machine()))
            .thenComparing(ProgressionLine::unilateral);

    static ProgressionLine of(WorkoutInput session, SetInput set) {
        if (set.exercise().rulerLift() && !set.unilateral()) {
            return new ProgressionLine(set.exercise(), null, 0, null, false);
        }
        return new ProgressionLine(set.exercise(), session.gym(), set.machineId(), set.machine(), set.unilateral());
    }
}
