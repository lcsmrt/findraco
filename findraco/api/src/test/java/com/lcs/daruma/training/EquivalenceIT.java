package com.lcs.daruma.training;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** The de-para between two machines: stored ordered, replaced when repeated, refused when it makes no sense. */
class EquivalenceIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-equivalence";

    @Autowired
    private ObjectMapper objectMapper;

    private long[] twoMachines(String player) throws Exception {
        mcpClient(player, READ_WRITE)
                .callJson(
                        "cadastrar_academia",
                        Map.of(
                                "nome",
                                "Bulk",
                                "equipamentos",
                                List.of(
                                        Map.of(
                                                "exercicio",
                                                "Cadeira extensora",
                                                "maquina",
                                                "Extensora azul",
                                                "peso_base_kg",
                                                10),
                                        Map.of(
                                                "exercicio",
                                                "Cadeira extensora",
                                                "maquina",
                                                "Extensora preta",
                                                "peso_base_kg",
                                                5),
                                        Map.of("exercicio", "Leg press", "maquina", "Leg 45", "peso_base_kg", 0))));
        return new long[] {id(player, "Extensora azul"), id(player, "Extensora preta"), id(player, "Leg 45")};
    }

    private long id(String player, String name) {
        return darumaJdbc
                .sql("SELECT m.id FROM machines m JOIN gyms g ON g.id = m.gym_id JOIN players p ON p.id = g.player_id "
                        + "WHERE p.subject = :subject AND m.name = :name")
                .param("subject", player)
                .param("name", name)
                .query(Long.class)
                .single();
    }

    private ResultActions save(String player, long a, double loadA, int repsA, long b, double loadB, int repsB)
            throws Exception {
        return mockMvc.perform(put(TrainingRoutes.EQUIVALENCES)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "machineA",
                        a,
                        "loadA",
                        loadA,
                        "repsA",
                        repsA,
                        "machineB",
                        b,
                        "loadB",
                        loadB,
                        "repsB",
                        repsB))));
    }

    private List<Map<String, Object>> rows(String player) {
        return darumaJdbc
                .sql("SELECT e.machine_a_id, e.load_a_kg, e.reps_a, e.machine_b_id, e.load_b_kg, e.reps_b "
                        + "FROM machine_equivalences e JOIN machines m ON m.id = e.machine_a_id "
                        + "JOIN gyms g ON g.id = m.gym_id JOIN players p ON p.id = g.player_id "
                        + "WHERE p.subject = :subject")
                .param("subject", player)
                .query()
                .listOfRows();
    }

    @Test
    void savesBothLoadsAndReps() throws Exception {
        String player = PLAYER + "-save";
        long[] m = twoMachines(player);
        long low = Math.min(m[0], m[1]);
        long high = Math.max(m[0], m[1]);

        // Sent with the higher id first: stored with the lower one as A, loads and reps travelling with their machine.
        save(player, high, 20, 12, low, 30, 10)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.machineAId").value(low))
                .andExpect(jsonPath("$.loadA").value(30.0))
                .andExpect(jsonPath("$.repsA").value(10))
                .andExpect(jsonPath("$.machineBId").value(high))
                .andExpect(jsonPath("$.loadB").value(20.0))
                .andExpect(jsonPath("$.repsB").value(12))
                .andExpect(jsonPath("$.exercise").value("Cadeira extensora"));

        List<Map<String, Object>> stored = rows(player);
        assertThat(stored).hasSize(1);
        assertThat(stored.getFirst().get("machine_a_id")).isEqualTo(low);
        assertThat(((Number) stored.getFirst().get("load_a_kg")).doubleValue()).isEqualTo(30.0);
        assertThat(stored.getFirst().get("reps_a")).isEqualTo(10);
        assertThat(stored.getFirst().get("machine_b_id")).isEqualTo(high);
        assertThat(((Number) stored.getFirst().get("load_b_kg")).doubleValue()).isEqualTo(20.0);
        assertThat(stored.getFirst().get("reps_b")).isEqualTo(12);
    }

    @Test
    void savingAPairAgainReplacesIt() throws Exception {
        String player = PLAYER + "-replace";
        long[] m = twoMachines(player);
        save(player, m[0], 30, 10, m[1], 20, 10).andExpect(status().isOk());

        save(player, m[1], 25, 8, m[0], 35, 8).andExpect(status().isOk());

        List<Map<String, Object>> stored = rows(player);
        assertThat(stored).hasSize(1);
        JsonNode row = objectMapper.valueToTree(stored.getFirst());
        long low = Math.min(m[0], m[1]);
        double loadOfLow = low == m[0] ? 35.0 : 25.0;
        assertThat(row.path("load_a_kg").asDouble()).isEqualTo(loadOfLow);
        assertThat(row.path("reps_a").asInt()).isEqualTo(8);
        assertThat(row.path("reps_b").asInt()).isEqualTo(8);
    }

    @Test
    void zeroLoadIsRefused() throws Exception {
        String player = PLAYER + "-zero";
        long[] m = twoMachines(player);

        save(player, m[0], 0, 10, m[1], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "equivalence-invalid"))
                .andExpect(jsonPath("$.detail").value("As duas cargas precisam ser maiores que 0."));
        save(player, m[0], 30, 10, m[1], 0, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "equivalence-invalid"))
                .andExpect(jsonPath("$.detail").value("As duas cargas precisam ser maiores que 0."));

        assertThat(rows(player)).isEmpty();
    }

    @Test
    void machinesMustDifferShareTheExerciseAndBelongToThePlayer() throws Exception {
        String player = PLAYER + "-rules";
        long[] m = twoMachines(player);
        String stranger = PLAYER + "-stranger";
        long[] others = twoMachines(stranger);

        save(player, m[0], 30, 10, m[0], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "equivalence-invalid"));
        save(player, m[0], 30, 10, m[2], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "equivalence-invalid"));
        save(player, m[0], 30, 10, others[1], 20, 10).andExpect(problem(HttpStatus.NOT_FOUND, "not-found"));
        save(player, m[0], 30, 10, 999_999_999L, 20, 10).andExpect(problem(HttpStatus.NOT_FOUND, "not-found"));

        assertThat(rows(player)).isEmpty();
        assertThat(rows(stranger)).isEmpty();
    }

    @Test
    void valuesOutOfBoundsAnswerValidationFailed() throws Exception {
        String player = PLAYER + "-bounds";
        long[] m = twoMachines(player);

        save(player, m[0], -1, 10, m[1], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        save(player, m[0], 1000.5, 10, m[1], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        save(player, m[0], 30, 0, m[1], 20, 10)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        save(player, m[0], 30, 10, m[1], 20, 101)
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));

        assertThat(rows(player)).isEmpty();
    }

    @Test
    void withoutAnAccessTokenAnswersUnauthenticated() throws Exception {
        mockMvc.perform(put(TrainingRoutes.EQUIVALENCES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }
}
