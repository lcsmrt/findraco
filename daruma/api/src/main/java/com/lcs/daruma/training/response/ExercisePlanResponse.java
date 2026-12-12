package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.Equipment;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.PrefillPlanner;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A catalog exercise in the chosen gym: its machines there with their prefill, the default one and the prefill a new
 * machine of it would get. {@code convertible} is true for machines and cables, whose loads differ between gyms.
 * {@code perSide} is the exercise's "por lado" default.
 */
public record ExercisePlanResponse(
        Exercise code,
        String name,
        Equipment equipment,
        boolean convertible,
        boolean perSide,
        @Nullable Long defaultMachineId,
        List<MachinePlanResponse> machines,
        PrefillResponse newMachine) {

    public static ExercisePlanResponse of(PrefillPlanner.ExercisePlan plan) {
        Exercise exercise = plan.exercise();
        return new ExercisePlanResponse(
                exercise,
                exercise.displayName(),
                exercise.equipment(),
                exercise.equipment().convertible(),
                exercise.perSide(),
                plan.defaultMachineId(),
                plan.machines().stream().map(MachinePlanResponse::of).toList(),
                PrefillResponse.of(plan.newMachine()));
    }
}
