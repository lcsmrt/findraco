package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.MuscleGroup;
import java.time.LocalDate;

/**
 * An active condition: where it came from, what it does, when it ends (a date, or none when only the data ends it)
 * and, always, the sentence that tells how to leave it.
 */
public record Condition(
        ConditionCode code,
        String name,
        MuscleGroup muscleGroup,
        ConditionKind kind,
        String origin,
        String effect,
        LocalDate endsOn,
        String exit) {}
