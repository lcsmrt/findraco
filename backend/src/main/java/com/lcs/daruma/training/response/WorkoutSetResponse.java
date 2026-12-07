package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.SetInput;

/** A set entry: the gym's base weight when it was recorded, the load added, their sum and sets x reps. */
public record WorkoutSetResponse(String exercise, double baseKg, double addedKg, double totalKg, int sets, int reps) {

    public static WorkoutSetResponse of(SetInput set) {
        return new WorkoutSetResponse(
                set.exercise().displayName(), set.baseKg(), set.addedKg(), set.totalKg(), set.sets(), set.reps());
    }
}
