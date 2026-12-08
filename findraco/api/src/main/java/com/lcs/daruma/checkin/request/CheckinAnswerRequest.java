package com.lcs.daruma.checkin.request;

import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.training.model.MuscleGroup;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

/** The answer to a "still?" question: {@code still} false ends the condition of that muscle group. */
public record CheckinAnswerRequest(
        @NotNull ConditionCode condition, @Nullable MuscleGroup muscleGroup, boolean still) {}
