package com.lcs.daruma.training.response;

import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.training.model.Exercise;
import java.util.Arrays;
import java.util.List;

/** What Claude may name: every exercise, the four ruler lifts and every area of knowledge. */
public record CatalogResponse(
        List<CatalogExerciseResponse> exercises, List<String> rulerLifts, List<CatalogAreaResponse> areas) {

    public static CatalogResponse of() {
        List<CatalogExerciseResponse> exercises = Arrays.stream(Exercise.values())
                .map(e -> new CatalogExerciseResponse(
                        e,
                        e.displayName(),
                        e.muscleGroup(),
                        e.muscleGroup().label(),
                        e.equipment(),
                        e.equipment().label(),
                        e.rulerLift(),
                        e.perSide()))
                .toList();
        return new CatalogResponse(
                exercises,
                Arrays.stream(Exercise.values())
                        .filter(Exercise::rulerLift)
                        .map(Exercise::displayName)
                        .toList(),
                Arrays.stream(KnowledgeArea.values())
                        .map(area -> new CatalogAreaResponse(area, area.label()))
                        .toList());
    }
}
