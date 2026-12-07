package com.lcs.daruma.training.response;

import com.lcs.daruma.character.model.ExerciseProgression;
import com.lcs.daruma.training.model.Exercise;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** An exercise's e1RM from session to session: in one gym, or across gyms for the ruler lifts ({@code gym} null). */
public record ProgressionResponse(
        Exercise exercise, String name, @Nullable String gym, List<ProgressPointResponse> points) {

    public static ProgressionResponse of(ExerciseProgression progression) {
        return new ProgressionResponse(
                progression.exercise(),
                progression.exercise().displayName(),
                progression.gym(),
                progression.points().stream()
                        .map(point -> new ProgressPointResponse(point.day(), point.e1rm()))
                        .toList());
    }
}
