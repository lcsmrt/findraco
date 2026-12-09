package com.lcs.daruma.checkin.model;

import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.training.model.MuscleGroup;
import org.jspecify.annotations.Nullable;

/** The answer to "ainda com dor em <grupo>?": is the condition of that muscle group still there. */
public record StillAnswer(ConditionCode condition, @Nullable MuscleGroup muscleGroup, boolean still) {}
