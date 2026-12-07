package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExerciseCatalogTest {

    @Test
    void onlyTheFourFreeBarbellLiftsAreRulers() {
        List<Exercise> rulers =
                Arrays.stream(Exercise.values()).filter(Exercise::rulerLift).toList();

        assertThat(rulers)
                .containsExactlyInAnyOrder(
                        Exercise.AGACHAMENTO_LIVRE,
                        Exercise.SUPINO_RETO_BARRA,
                        Exercise.LEVANTAMENTO_TERRA,
                        Exercise.DESENVOLVIMENTO_BARRA);
        assertThat(rulers).allMatch(lift -> lift.equipment() == Equipment.BARRA_LIVRE);
    }

    @Test
    void fromNameResolvesByPortugueseNameIgnoringCaseAndAccents() {
        assertThat(Exercise.fromName("Supino reto com barra")).contains(Exercise.SUPINO_RETO_BARRA);
        assertThat(Exercise.fromName("SUPINO RETO COM BARRA")).contains(Exercise.SUPINO_RETO_BARRA);
        assertThat(Exercise.fromName("elevacao pelvica")).contains(Exercise.ELEVACAO_PELVICA);
        assertThat(Exercise.fromName("SUPINO_RETO_BARRA")).contains(Exercise.SUPINO_RETO_BARRA);
    }

    @Test
    void anUnknownNameResolvesToEmpty() {
        assertThat(Exercise.fromName("Supino no teto")).isEmpty();
        assertThat(Exercise.fromName(null)).isEmpty();
    }
}
