package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.training.model.MuscleGroup;

/** A "still?" question due today. */
public record StillQuestionResponse(ConditionCode condition, MuscleGroup muscleGroup, String text) {}
