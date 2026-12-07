package com.lcs.daruma.training.model;

import com.lcs.daruma.character.model.WorkoutInput;
import org.jspecify.annotations.Nullable;

/** A session as one fact stored it: what the engine reads plus the routine it was recorded under. */
public record StoredWorkout(WorkoutInput workout, @Nullable String routineCode) {}
