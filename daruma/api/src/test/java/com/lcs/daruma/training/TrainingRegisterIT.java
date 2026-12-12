package com.lcs.daruma.training;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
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
import org.springframework.http.HttpStatus;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** The bundle the register screen opens with: the chosen gym, its machines and the prefill of each exercise. */
class TrainingRegisterIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-register";

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode call(String player, String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(player, READ_WRITE).callJson(tool, arguments);
    }

    private void gym(String player, String name) throws Exception {
        call(
                player,
                "cadastrar_academia",
                Map.of(
                        "nome",
                        name,
                        "equipamentos",
                        List.of(Map.of("exercicio", "Mesa flexora", "maquina", "Mesa " + name, "peso_base_kg", 10))));
    }

    private void workout(String player, String gym, LocalDate day, double load, String key) throws Exception {
        Map<String, Object> arguments = new java.util.HashMap<>();
        arguments.put("academia", gym);
        arguments.put("minutos", 50);
        arguments.put("esforco", 7);
        arguments.put("dia", day.toString());
        arguments.put(
                "series",
                List.of(Map.of("exercicio", "Mesa flexora", "carga_kg", load, "series", 3, "repeticoes", 10)));
        if (key != null) {
            arguments.put("sessao", key);
        }
        call(player, "registrar_treino", arguments);
    }

    private JsonNode register(String player, String query) throws Exception {
        return objectMapper.readTree(
                mockMvc.perform(get(TrainingRoutes.REGISTER + query).with(asPlayer(player)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
    }

    private static JsonNode exercise(JsonNode register, String code) {
        for (JsonNode exercise : register.path("exercises")) {
            if (code.equals(exercise.path("code").asString())) {
                return exercise;
            }
        }
        throw new AssertionError("no exercise " + code);
    }

    @Test
    void choosesTheGymOfTheLastWorkout() throws Exception {
        String player = PLAYER + "-gym";
        gym(player, "Alfa");
        gym(player, "Bulk");

        assertThat(register(player, "").path("gym").asString()).isEqualTo("Alfa");

        workout(player, "Bulk", gameToday().minusDays(2), 20, null);
        JsonNode bundle = register(player, "");

        assertThat(bundle.path("gym").asString()).isEqualTo("Bulk");
        assertThat(bundle.path("gameDay").asString()).isEqualTo(gameToday().toString());
        assertThat(bundle.path("gyms").size()).isEqualTo(2);
        JsonNode machines = exercise(bundle, "MESA_FLEXORA").path("machines");
        assertThat(machines.size()).isEqualTo(1);
        assertThat(machines.path(0).path("name").asString()).isEqualTo("Mesa Bulk");
        assertThat(machines.path(0).path("baseKg").asDouble()).isEqualTo(10.0);
        assertThat(register(player, "?gym=alfa").path("gym").asString()).isEqualTo("Alfa");
    }

    @Test
    void theRegisterPlanSaysWhichExercisesArePerSide() throws Exception {
        JsonNode bundle = register(PLAYER + "-per-side", "");

        assertThat(exercise(bundle, "ELEVACAO_LATERAL").path("perSide").asBoolean(false))
                .isTrue();
        assertThat(exercise(bundle, "PUXADA_FRONTAL").path("perSide").asBoolean(true))
                .isFalse();
    }

    @Test
    void withoutGymsTheBundleHasNoGymButStillListsTheCatalog() throws Exception {
        JsonNode bundle = register(PLAYER + "-none", "");

        assertThat(bundle.path("gym").isNull()).isTrue();
        assertThat(bundle.path("gyms").size()).isZero();
        assertThat(exercise(bundle, "MESA_FLEXORA").path("machines").size()).isZero();
    }

    @Test
    void prefillReadsTheCorrectedVersion() throws Exception {
        String player = PLAYER + "-corrected";
        gym(player, "Bulk");
        workout(player, "Bulk", gameToday().minusDays(3), 20, "sessao-1");
        workout(player, "Bulk", gameToday().minusDays(3), 25, "sessao-1");

        JsonNode machine =
                exercise(register(player, ""), "MESA_FLEXORA").path("machines").path(0);

        assertThat(machine.path("prefill").path("kind").asString()).isEqualTo("OWN");
        assertThat(machine.path("prefill").path("sets").size()).isEqualTo(3);
        assertThat(machine.path("prefill").path("sets").path(0).path("addedKg").asDouble())
                .isEqualTo(25.0);
        assertThat(machine.path("prefill").path("sets").path(0).path("reps").asInt())
                .isEqualTo(10);
    }

    @Test
    void ownPrefillCarriesTheRoutinesNextLoadSuggestion() throws Exception {
        String player = PLAYER + "-next";
        call(
                player,
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Puxada frontal", "maquina", "Puxada", "peso_base_kg", 0))));
        call(
                player,
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Costas",
                        "exercicios",
                        List.of(Map.of("exercicio", "Puxada frontal", "series", 3, "repeticoes", 10))));
        call(
                player,
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        50,
                        "esforco",
                        7,
                        "dia",
                        gameToday().minusDays(3).toString(),
                        "series",
                        List.of(Map.of("exercicio", "Puxada frontal", "carga_kg", 30, "series", 3, "repeticoes", 10))));

        JsonNode prefill = exercise(register(player, ""), "PUXADA_FRONTAL")
                .path("machines")
                .path(0)
                .path("prefill");

        assertThat(prefill.path("kind").asString()).isEqualTo("OWN");
        assertThat(prefill.path("sets")
                        .valueStream()
                        .map(row -> row.path("addedKg").asDouble()))
                .containsExactly(30.0, 30.0, 30.0);
        JsonNode suggestion = prefill.path("suggestions").path(0);
        assertThat(prefill.path("suggestions")).hasSize(1);
        assertThat(suggestion.path("routine").asString()).isEqualTo("A");
        assertThat(suggestion
                        .path("sets")
                        .valueStream()
                        .map(row -> row.path("addedKg").asDouble()))
                .containsExactly(32.5, 32.5, 32.5);
        assertThat(suggestion.path("line").asString()).isEqualTo("Bateu 3×10 com 30 kg: sobe para 32,5 kg");
    }

    @Test
    void lowEnergiaFromRecordedNightsKeepsTheSuggestedLoadWithTheReason() throws Exception {
        String player = PLAYER + "-holdback";
        call(
                player,
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Puxada frontal", "maquina", "Puxada", "peso_base_kg", 0))));
        call(
                player,
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Costas",
                        "exercicios",
                        List.of(Map.of("exercicio", "Puxada frontal", "series", 3, "repeticoes", 10))));
        call(
                player,
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        50,
                        "esforco",
                        7,
                        "dia",
                        gameToday().minusDays(12).toString(),
                        "series",
                        List.of(Map.of("exercicio", "Puxada frontal", "carga_kg", 30, "series", 3, "repeticoes", 10))));
        for (int back = 4; back <= 10; back++) {
            call(
                    player,
                    "registrar_noite",
                    Map.of("noite", gameToday().minusDays(back).toString(), "dormiu", "23:00", "acordou", "04:00"));
        }

        JsonNode suggestion = exercise(register(player, ""), "PUXADA_FRONTAL")
                .path("machines")
                .path(0)
                .path("prefill")
                .path("suggestions")
                .path(0);

        assertThat(suggestion
                        .path("sets")
                        .valueStream()
                        .map(row -> row.path("addedKg").asDouble()))
                .containsExactly(30.0, 30.0, 30.0);
        assertThat(suggestion.path("line").asString()).startsWith("Mantém 30 kg hoje: Energia baixa");
    }

    @Test
    void aGymNameOverTheLimitAnswersValidationFailed() throws Exception {
        mockMvc.perform(get(TrainingRoutes.REGISTER + "?gym=" + "g".repeat(61)).with(asPlayer(PLAYER)))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
    }

    @Test
    void withoutAnAccessTokenAnswersUnauthenticated() throws Exception {
        mockMvc.perform(get(TrainingRoutes.REGISTER)).andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }
}
