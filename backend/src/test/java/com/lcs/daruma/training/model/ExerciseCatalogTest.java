package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExerciseCatalogTest {

    @Test
    void theSixRulerLifts() {
        List<Exercise> rulers =
                Arrays.stream(Exercise.values()).filter(Exercise::rulerLift).toList();

        assertThat(rulers)
                .containsExactlyInAnyOrder(
                        Exercise.AGACHAMENTO_LIVRE,
                        Exercise.SUPINO_RETO_BARRA,
                        Exercise.LEVANTAMENTO_TERRA,
                        Exercise.DESENVOLVIMENTO_BARRA,
                        Exercise.REMADA_CURVADA_BARRA,
                        Exercise.BARRA_FIXA);
        assertThat(rulers)
                .filteredOn(lift -> lift != Exercise.BARRA_FIXA)
                .allMatch(lift -> lift.equipment() == Equipment.BARRA_LIVRE);
    }

    @Test
    void holdsTheEightNewExercisesWithGroupAndEquipment() {
        assertThat(Exercise.fromName("Desenvolvimento na máquina"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.OMBROS, Equipment.MAQUINA));
        assertThat(Exercise.fromName("Supino na máquina"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.PEITO, Equipment.MAQUINA));
        assertThat(Exercise.fromName("Rosca martelo"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.BICEPS, Equipment.HALTER));
        assertThat(Exercise.fromName("Rosca direta com halteres"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.BICEPS, Equipment.HALTER));
        assertThat(Exercise.fromName("Abdominal infra"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL));
        assertThat(Exercise.fromName("Abdominal na máquina"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.ABDOMEN, Equipment.MAQUINA));
        assertThat(Exercise.fromName("Abdominal nas argolas"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.ABDOMEN, Equipment.PESO_CORPORAL));
        assertThat(Exercise.fromName("Panturrilha sentada"))
                .hasValueSatisfying(e -> assertGroupAndEquipment(e, MuscleGroup.PANTURRILHAS, Equipment.MAQUINA));
    }

    @Test
    void onlyMachinesAndCablesAreConvertible() {
        assertThat(Arrays.stream(Equipment.values()).filter(Equipment::convertible))
                .containsExactlyInAnyOrder(Equipment.MAQUINA, Equipment.CABO);
    }

    private static void assertGroupAndEquipment(Exercise exercise, MuscleGroup group, Equipment equipment) {
        assertThat(exercise.muscleGroup()).isEqualTo(group);
        assertThat(exercise.equipment()).isEqualTo(equipment);
        assertThat(exercise.rulerLift()).isFalse();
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
