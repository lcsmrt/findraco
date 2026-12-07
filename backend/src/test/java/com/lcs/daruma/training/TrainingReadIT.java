package com.lcs.daruma.training;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Treino: gyms and routines, the recent sessions with the rendimento each was worth, and the progression. */
class TrainingReadIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-training-read";

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private void gym(String name, double rowBarKg) throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        name,
                        "equipamentos",
                        List.of(Map.of("exercicio", "Remada baixa", "peso_base_kg", rowBarKg))));
    }

    private void row(String gym, LocalDate day) throws Exception {
        call(
                "registrar_treino",
                Map.of(
                        "academia",
                        gym,
                        "minutos",
                        60,
                        "esforco",
                        8,
                        "dia",
                        day.toString(),
                        "series",
                        List.of(Map.of("exercicio", "Remada baixa", "carga_kg", 30, "series", 3, "repeticoes", 10))));
    }

    @Test
    void sessionsCarryRendimentoAndProgressionKeepsGymsApart() throws Exception {
        gym("Bulk", 10);
        gym("Smart", 20);
        call(
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Costas",
                        "exercicios",
                        List.of(Map.of("exercicio", "Remada baixa", "series", 3, "repeticoes", 10))));
        row("Bulk", gameToday().minusDays(20));
        // Seven nights of 6 h 30 before the second session leave Energia at 44: the middle band, 85%.
        for (int back = 4; back <= 10; back++) {
            call(
                    "registrar_noite",
                    Map.of(
                            "noite",
                            gameToday().minusDays(back).toString(),
                            "dormiu",
                            "23:00",
                            "acordou",
                            "05:30",
                            "como_acordou",
                            3));
        }
        row("Smart", gameToday().minusDays(3));

        JsonNode training = objectMapper.readTree(
                mockMvc.perform(get(TrainingRoutes.TRAINING).with(asPlayer(PLAYER)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        assertThat(training.path("rulesVersion").asInt()).isEqualTo(4);
        assertThat(training.path("gyms").valueStream().map(g -> g.path("name").asString()))
                .containsExactly("Bulk", "Smart");
        assertThat(training.path("gyms")
                        .path(1)
                        .path("equipment")
                        .path(0)
                        .path("baseKg")
                        .asDouble())
                .isEqualTo(20.0);
        assertThat(training.path("routines").path(0).path("code").asString()).isEqualTo("A");
        assertThat(training.path("routines")
                        .path(0)
                        .path("items")
                        .path(0)
                        .path("exercise")
                        .asString())
                .isEqualTo("Remada baixa");
        JsonNode newest = training.path("sessions").path(0);
        assertThat(newest.path("gym").asString()).isEqualTo("Smart");
        assertThat(newest.path("load").asInt()).isEqualTo(480);
        assertThat(newest.path("rendimentoPercent").asInt()).isEqualTo(85);
        assertThat(newest.path("sets").path(0).path("totalKg").asDouble()).isEqualTo(50.0);
        assertThat(training.path("sessions").path(1).path("gym").asString()).isEqualTo("Bulk");
        assertThat(training.path("sessions").path(1).path("rendimentoPercent").asInt())
                .isEqualTo(100);
        JsonNode progression = training.path("progression");
        assertThat(progression).hasSize(2);
        assertThat(progression.valueStream().map(p -> p.path("gym").asString()))
                .containsExactlyInAnyOrder("Bulk", "Smart");
        for (JsonNode exercise : progression) {
            assertThat(exercise.path("name").asString()).isEqualTo("Remada baixa");
            double expected =
                    "Bulk".equals(exercise.path("gym").asString()) ? 40 * (1 + 10 / 30.0) : 50 * (1 + 10 / 30.0);
            assertThat(exercise.path("points")).hasSize(1);
            assertThat(exercise.path("points").path(0).path("e1rm").asDouble())
                    .isEqualTo(expected, org.assertj.core.api.Assertions.within(0.01));
        }
    }
}
