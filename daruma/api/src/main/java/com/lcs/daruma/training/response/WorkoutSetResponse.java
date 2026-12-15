package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.SetInput;

/**
 * A set entry: the machine's base weight, the load added, their sum and sets x reps; a unilateral set's load and reps
 * are per side. {@code bodyweight}: the load is what was added to the body.
 */
public record WorkoutSetResponse(
        String exercise,
        String machine,
        boolean unilateral,
        boolean bodyweight,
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
                set.exercise().bodyweight(),
                set.baseKg(),
                set.addedKg(),
                set.totalKg(),
                set.sets(),
                set.reps());
    }
}
