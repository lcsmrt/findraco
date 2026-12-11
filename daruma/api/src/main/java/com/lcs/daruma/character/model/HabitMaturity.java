package com.lcs.daruma.character.model;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** A habit's maturity: its score, the stage it falls in, and what is left to the next stage (none at the last). */
public record HabitMaturity(
        Habit habit,
        int score,
        MaturityStage stage,
        @Nullable Integer pointsToNext,
        @Nullable MaturityStage next) {

    public static HabitMaturity of(Habit habit, int score, List<Integer> stageStarts) {
        MaturityStage stage = MaturityStage.of(score, stageStarts);
        MaturityStage next = stage.next();
        if (next == null) {
            return new HabitMaturity(habit, score, stage, null, null);
        }
        return new HabitMaturity(habit, score, stage, next.start(stageStarts) - score, next);
    }
}
