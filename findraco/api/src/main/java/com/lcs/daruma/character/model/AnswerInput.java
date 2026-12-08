package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.MuscleGroup;
import java.time.LocalDate;

/** The answer to a "still?" question of a check-in: is the condition of that muscle group still there. */
public record AnswerInput(LocalDate day, ConditionCode condition, MuscleGroup muscleGroup, boolean still) {}
