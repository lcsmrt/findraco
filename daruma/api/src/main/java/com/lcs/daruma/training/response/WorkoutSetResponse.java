package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.SetInput;

/**
 * A set entry: the machine's base weight when it was recorded, the load added, their sum and sets x reps; a
 * unilateral set's load and reps are per side.
 */
public record WorkoutSetResponse(
        String exercise,
        String machine,
        boolean unilateral,
        double baseKg,
        double addedKg,
        double totalKg,
        int sets,
        int reps) {

    public static WorkoutSetResponse of(SetInput set) {
        return new WorkoutSetResponse(
                set.exercise().displayName(),
                set.machine(),
                set.unilateral(),
                set.baseKg(),
                set.addedKg(),
                set.totalKg(),
                set.sets(),
                set.reps());
    }
}
