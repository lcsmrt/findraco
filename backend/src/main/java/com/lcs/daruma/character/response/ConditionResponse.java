package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Condition;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.character.model.ConditionKind;
import com.lcs.daruma.training.model.MuscleGroup;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** An active condition: what it is, where it came from, what it does, when it ends and how to leave it. */
public record ConditionResponse(
        ConditionCode code,
        String name,
        @Nullable MuscleGroup muscleGroup,
        ConditionKind kind,
        String origin,
        String effect,
        @Nullable LocalDate endsOn,
        String exit) {

    public static ConditionResponse of(Condition condition) {
        return new ConditionResponse(
                condition.code(),
                condition.name(),
                condition.muscleGroup(),
                condition.kind(),
                condition.origin(),
                condition.effect(),
                condition.endsOn(),
                condition.exit());
    }
}
