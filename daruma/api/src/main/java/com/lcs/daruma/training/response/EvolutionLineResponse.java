package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.ExerciseEvolution;
import com.lcs.daruma.training.model.Exercise;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * One line of Evolução: an exercise on one machine ({@code machine}, in {@code gym}) and side, or a bilateral ruler lift
 * across gyms ({@code gym} and {@code machine} null); its strength up to 10 reps and with every set, and its record
 * table. {@code rulerLift}: it counts toward Força, so never on a unilateral line. {@code bodyweightMissing}: a bodyweight exercise with no weight
 * recorded, so no estimate.
 */
public record EvolutionLineResponse(
        Exercise exercise,
        String name,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        boolean bodyweight,
        boolean rulerLift,
        boolean bodyweightMissing,
        EvolutionViewResponse upToTen,
        EvolutionViewResponse all,
        List<RepRecordResponse> records) {

    public static EvolutionLineResponse of(ExerciseEvolution line) {
        return new EvolutionLineResponse(
                line.exercise(),
                line.exercise().displayName(),
                line.gym(),
                line.machine(),
                line.unilateral(),
                line.exercise().bodyweight(),
                line.exercise().rulerLift() && !line.unilateral(),
                line.bodyweightMissing(),
                EvolutionViewResponse.of(line.upToTen()),
                EvolutionViewResponse.of(line.all()),
                line.records().stream().map(RepRecordResponse::of).toList());
    }
}
