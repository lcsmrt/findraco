package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ExerciseTest {

    @Test
    void exactlyTheDumbbellExercisesArePerSide() {
        assertThat(Arrays.stream(Exercise.values()).filter(Exercise::perSide))
                .isNotEmpty()
                .allMatch(exercise -> exercise.equipment() == Equipment.HALTER);
        assertThat(Arrays.stream(Exercise.values()).filter(exercise -> exercise.equipment() == Equipment.HALTER))
                .allMatch(Exercise::perSide);
    }
}
