package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.Equipment;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.MuscleGroup;

/** An exercise of the catalog with its primary muscle group and equipment. */
public record CatalogExerciseResponse(
        Exercise code,
        String name,
        MuscleGroup muscleGroup,
        String muscleGroupLabel,
        Equipment equipment,
        String equipmentLabel,
        boolean rulerLift,
        boolean perSide) {}
