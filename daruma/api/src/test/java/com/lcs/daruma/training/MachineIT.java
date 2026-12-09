package com.lcs.daruma.training;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Gyms and machines made from the app: bounds, names that never repeat in a gym, renaming and ownership. */
class MachineIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-machine";
    private static final String FLEXORA = "Cadeira flexora";

    @Autowired
    private ObjectMapper objectMapper;

    private ResultActions send(MockHttpServletRequestBuilder request, String player, Map<String, Object> body)
            throws Exception {
        return mockMvc.perform(request.with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private JsonNode answer(ResultActions result, HttpStatus expected) throws Exception {
        return objectMapper.readTree(result.andExpect(status().is(expected.value()))
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    private JsonNode gym(String player, String name) throws Exception {
        return answer(send(post(TrainingRoutes.GYMS), player, Map.of("name", name)), HttpStatus.OK);
    }

    private ResultActions createMachine(String player, String gym, String exercise, String name, double baseKg)
            throws Exception {
        return send(
                post(TrainingRoutes.MACHINES),
                player,
                Map.of("gym", gym, "exercise", exercise, "name", name, "baseKg", baseKg));
    }

    private JsonNode machine(String player, String gym, String exercise, String name, double baseKg) throws Exception {
        return answer(createMachine(player, gym, exercise, name, baseKg), HttpStatus.CREATED);
    }

    private ResultActions rename(String player, long id, String name, double baseKg) throws Exception {
        return send(patch(TrainingRoutes.MACHINES + "/" + id), player, Map.of("name", name, "baseKg", baseKg));
    }

    @Test
    void gymHoldsSeveralNamedMachinesPerExerciseWithBase() throws Exception {
        String player = PLAYER + "-several";
        gym(player, "Bulk");

        machine(player, "Bulk", "CADEIRA_FLEXORA", "Flexora azul", 10);
        JsonNode heavy = machine(player, "Bulk", FLEXORA, "Flexora preta", 500);
        machine(player, "Bulk", FLEXORA, "Flexora vazia", 0);

        assertThat(heavy.path("baseKg").asDouble()).isEqualTo(500.0);
        assertThat(heavy.path("gym").asString()).isEqualTo("Bulk");
        assertThat(heavy.path("exercise").asString()).isEqualTo(FLEXORA);
        createMachine(player, "Bulk", FLEXORA, "Flexora demais", 501)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        createMachine(player, "Bulk", FLEXORA, "Flexora negativa", -1)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        JsonNode training = objectMapper.readTree(
                mockMvc.perform(get(TrainingRoutes.TRAINING).with(asPlayer(player)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
        assertThat(training.path("gyms").path(0).path("machines").size()).isEqualTo(3);
        rename(player, heavy.path("id").asLong(), "Flexora preta", 501)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
    }

    @Test
    void dumbbellAndBodyweightMachinesRefuseABase() throws Exception {
        String player = PLAYER + "-free";
        gym(player, "Bulk");

        createMachine(player, "Bulk", "SUPINO_RETO_HALTERES", "Halteres", 5)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "machine-base-not-allowed"));
        createMachine(player, "Bulk", "BARRA_FIXA", "Barra", 1)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "machine-base-not-allowed"));
        JsonNode dumbbell = machine(player, "Bulk", "SUPINO_RETO_HALTERES", "Halteres", 0);
        assertThat(dumbbell.path("equipment").asString()).isEqualTo("HALTER");
        rename(player, dumbbell.path("id").asLong(), "Halteres", 5)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "machine-base-not-allowed"));
        JsonNode cable = machine(player, "Bulk", "CADEIRA_FLEXORA", "Flexora", 5);
        assertThat(cable.path("equipment").asString()).isNotEqualTo("HALTER");

        JsonNode training = objectMapper.readTree(
                mockMvc.perform(get(TrainingRoutes.TRAINING).with(asPlayer(player)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
        List<String> equipment = new ArrayList<>();
        training.path("gyms")
                .path(0)
                .path("machines")
                .forEach(m -> equipment.add(m.path("equipment").asString()));
        assertThat(equipment).containsExactlyInAnyOrder("HALTER", "MAQUINA");
    }

    @Test
    void newGymByAnExistingNameAnswersThatGym() throws Exception {
        String player = PLAYER + "-gym";
        gym(player, "Bulk Fit");
        machine(player, "Bulk Fit", FLEXORA, "Flexora azul", 10);

        JsonNode again = gym(player, "bulk fit");

        assertThat(again.path("name").asString()).isEqualTo("Bulk Fit");
        assertThat(again.path("machines").size()).isEqualTo(1);
        assertThat(darumaJdbc
                        .sql("SELECT count(*) FROM gyms g JOIN players p ON p.id = g.player_id "
                                + "WHERE p.subject = :subject")
                        .param("subject", player)
                        .query(Long.class)
                        .single())
                .isEqualTo(1L);
    }

    @Test
    void renameKeepsSetsHistoryAndEquivalences() throws Exception {
        String player = PLAYER + "-rename";
        gym(player, "Bulk");
        JsonNode flexora = machine(player, "Bulk", FLEXORA, "Flexora", 10);
        JsonNode other = machine(player, "Bulk", FLEXORA, "Flexora preta", 5);
        long id = flexora.path("id").asLong();
        long otherId = other.path("id").asLong();
        answer(
                send(
                        post(TrainingRoutes.WORKOUTS),
                        player,
                        Map.of(
                                "gym",
                                "Bulk",
                                "minutes",
                                50,
                                "effort",
                                7,
                                "sets",
                                List.of(Map.of(
                                        "exercise",
                                        "CADEIRA_FLEXORA",
                                        "machineId",
                                        id,
                                        "addedKg",
                                        20,
                                        "sets",
                                        3,
                                        "reps",
                                        10,
                                        "unilateral",
                                        false)))),
                HttpStatus.OK);
        darumaJdbc
                .sql("INSERT INTO machine_equivalences (machine_a_id, load_a_kg, reps_a, machine_b_id, load_b_kg, "
                        + "reps_b, recorded_at) VALUES (:a, 30, 10, :b, 25, 10, now())")
                .param("a", Math.min(id, otherId))
                .param("b", Math.max(id, otherId))
                .update();

        JsonNode renamed = answer(rename(player, id, FLEXORA, 15), HttpStatus.OK);

        assertThat(renamed.path("id").asLong()).isEqualTo(id);
        assertThat(renamed.path("name").asString()).isEqualTo(FLEXORA);
        assertThat(renamed.path("baseKg").asDouble()).isEqualTo(15.0);
        Map<String, Object> set = darumaJdbc
                .sql("SELECT machine_id, base_kg FROM workout_sets w JOIN workout_sessions s ON s.id = w.session_id "
                        + "JOIN players p ON p.id = s.player_id WHERE p.subject = :subject")
                .param("subject", player)
                .query()
                .singleRow();
        assertThat(set.get("machine_id")).isEqualTo(id);
        assertThat(((Number) set.get("base_kg")).doubleValue()).isEqualTo(10.0);
        JsonNode training = objectMapper.readTree(
                mockMvc.perform(get(TrainingRoutes.TRAINING).with(asPlayer(player)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());
        assertThat(training.path("sessions")
                        .path(0)
                        .path("sets")
                        .path(0)
                        .path("machine")
                        .asString())
                .isEqualTo(FLEXORA);
        assertThat(training.path("progression").path(0).path("machine").asString())
                .isEqualTo(FLEXORA);
        JsonNode pair = training.path("equivalences").path(0);
        assertThat(List.of(
                        pair.path("machineA").asString(), pair.path("machineB").asString()))
                .contains(FLEXORA);
    }

    @Test
    void repeatedNameIgnoringCaseIsRefused() throws Exception {
        String player = PLAYER + "-taken";
        gym(player, "Bulk");
        machine(player, "Bulk", "MESA_FLEXORA", "Mesa flexora", 10);
        JsonNode other = machine(player, "Bulk", "MESA_FLEXORA", "Mesa preta", 10);

        createMachine(player, "Bulk", "Mesa flexora", "mesa FLEXORA", 10)
                .andExpect(problem(HttpStatus.CONFLICT, "machine-name-taken"));
        rename(player, other.path("id").asLong(), "MESA flexora", 10)
                .andExpect(problem(HttpStatus.CONFLICT, "machine-name-taken"));

        assertThat(answer(rename(player, other.path("id").asLong(), "MESA PRETA", 12), HttpStatus.OK)
                        .path("name")
                        .asString())
                .isEqualTo("MESA PRETA");
        machine(player, "Bulk", "CADEIRA_FLEXORA", "mesa flexora", 10);
    }

    @Test
    void anotherPlayersMachineAnswersNotFound() throws Exception {
        String owner = PLAYER + "-owner";
        gym(owner, "Bulk");
        JsonNode machine = machine(owner, "Bulk", FLEXORA, "Flexora", 10);

        rename(PLAYER + "-stranger", machine.path("id").asLong(), "Minha", 10)
                .andExpect(problem(HttpStatus.NOT_FOUND, "not-found"));
        rename(owner, 999_999_999L, "Nada", 10).andExpect(problem(HttpStatus.NOT_FOUND, "not-found"));
        assertThat(answer(rename(owner, machine.path("id").asLong(), "Flexora", 12), HttpStatus.OK)
                        .path("baseKg")
                        .asDouble())
                .isEqualTo(12.0);
    }

    @Test
    void invalidInputsAnswerTheirProblem() throws Exception {
        String player = PLAYER + "-invalid";
        gym(player, "Bulk");

        send(post(TrainingRoutes.GYMS), player, Map.of("name", "g".repeat(61)))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        send(post(TrainingRoutes.GYMS), player, Map.of("name", "  "))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        createMachine(player, "Bulk", FLEXORA, "n".repeat(61), 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        createMachine(player, "Bulk", "Pular corda", "Corda", 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "exercise-not-in-catalog"));
        createMachine(player, "Nenhuma", FLEXORA, "Flexora", 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "gym-not-found"));
    }

    @Test
    void withoutAnAccessTokenAnswersUnauthenticated() throws Exception {
        for (MockHttpServletRequestBuilder request : List.of(
                post(TrainingRoutes.GYMS), post(TrainingRoutes.MACHINES), patch(TrainingRoutes.MACHINES + "/1"))) {
            mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
        }
    }
}
