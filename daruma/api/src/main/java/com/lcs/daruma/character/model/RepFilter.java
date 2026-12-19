package com.lcs.daruma.character.model;

/** Which sets a strength view reads: up to 10 reps, where the estimate is most precise, or all of them. */
public enum RepFilter {
    UP_TO_TEN(10),
    ALL(Integer.MAX_VALUE);

    private final int maxReps;

    RepFilter(int maxReps) {
        this.maxReps = maxReps;
    }

    public boolean admits(int reps) {
        return reps <= maxReps;
    }
}
