package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.ExerciseProgression;
import com.lcs.daruma.training.model.Exercise;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An exercise's heaviest total load from session to session on one machine ({@code machine}, in {@code gym}) and side; a bilateral
 * ruler lift compares across gyms ({@code gym} and {@code machine} null). {@code unilateral}: per side. {@code bodyweight}:
 * the load is what was added to the body.
 */
public record ProgressionResponse(
        Exercise exercise,
        String name,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        boolean bodyweight,
        List<ProgressPointResponse> points) {

    public static ProgressionResponse of(ExerciseProgression progression) {
        return new ProgressionResponse(
                progression.exercise(),
                progression.exercise().displayName(),
                progression.gym(),
                progression.machine(),
                progression.unilateral(),
                progression.exercise().bodyweight(),
                progression.points().stream()
                        .map(point -> new ProgressPointResponse(point.day(), point.kg()))
                        .toList());
    }
}
