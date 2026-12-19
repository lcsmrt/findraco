package com.lcs.daruma.training;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Recording a workout from the app: what is stored, what is refused and the equivalences the reply offers. */
class WorkoutAppIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-workout-app";

    @Autowired
    private ObjectMapper objectMapper;

    private void gym(String player, String name, String... machines) throws Exception {
        List<Map<String, Object>> items = new java.util.ArrayList<>();
        for (int i = 0; i < machines.length; i++) {
            items.add(Map.of("exercicio", "Mesa flexora", "maquina", machines[i], "peso_base_kg", 10 - i * 5));
        }
        mcpClient(player, READ_WRITE).callJson("cadastrar_academia", Map.of("nome", name, "equipamentos", items));
    }

    private long machine(String player, String name) {
        return darumaJdbc
                .sql("SELECT m.id FROM machines m JOIN gyms g ON g.id = m.gym_id JOIN players p ON p.id = g.player_id "
                        + "WHERE p.subject = :subject AND m.name = :name")
                .param("subject", player)
                .param("name", name)
                .query(Long.class)
                .single();
    }

    private static Map<String, Object> set(Long machineId, double addedKg, int sets, int reps, boolean unilateral) {
        Map<String, Object> set = new java.util.HashMap<>();
        set.put("exercise", "MESA_FLEXORA");
        set.put("machineId", machineId);
        set.put("addedKg", addedKg);
        set.put("sets", sets);
        set.put("reps", reps);
        set.put("unilateral", unilateral);
        return set;
    }

    private static Map<String, Object> workout(String gym, String day, List<Map<String, Object>> sets, String key) {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("gym", gym);
        body.put("minutes", 55);
        body.put("effort", 8);
        body.put("sets", sets);
        if (day != null) {
            body.put("day", day);
        }
        if (key != null) {
            body.put("idempotencyKey", key);
        }
        return body;
    }

    private JsonNode save(String player, Map<String, Object> body) throws Exception {
        return objectMapper.readTree(mockMvc.perform(post(TrainingRoutes.WORKOUTS)
                        .with(asPlayer(player))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    private List<Boolean> storedWarmups(String player) {
        return darumaJdbc
                .sql("SELECT w.warmup FROM workout_sets w JOIN workout_sessions s ON s.id = w.session_id "
                        + "JOIN players p ON p.id = s.player_id WHERE p.subject = :subject ORDER BY w.position")
                .param("subject", player)
                .query(Boolean.class)
                .list();
    }

    @Test
    void warmUpSetIsStoredAndReturned() throws Exception {
        String player = PLAYER + "-warmup";
        gym(player, "Bulk", "Mesa azul");
        long machine = machine(player, "Mesa azul");
        Map<String, Object> warmup = set(machine, 5, 1, 15, false);
        warmup.put("warmup", true);
        Map<String, Object> working = set(machine, 20, 3, 10, false);
        working.put("warmup", false);

        JsonNode saved = save(player, workout("Bulk", null, List.of(warmup, working), null));

        assertThat(saved.path("session").path("sets").path(0).path("warmup").asBoolean())
                .isTrue();
        assertThat(saved.path("session").path("sets").path(1).path("warmup").asBoolean())
                .isFalse();
        assertThat(storedWarmups(player)).containsExactly(true, false);
    }

    @Test
    void setWithoutWarmupIsAWorkingSet() throws Exception {
        String player = PLAYER + "-no-warmup";
        gym(player, "Bulk", "Mesa azul");
        long machine = machine(player, "Mesa azul");

        JsonNode saved = save(player, workout("Bulk", null, List.of(set(machine, 20, 3, 10, false)), null));

        assertThat(saved.path("session").path("sets").path(0).path("warmup").asBoolean())
                .isFalse();
        assertThat(storedWarmups(player)).containsExactly(false);
    }

    @Test
    void appRecordStoresDayGymRoutineMinutesEffortAndSets() throws Exception {
        String player = PLAYER + "-store";
        gym(player, "Bulk", "Mesa azul");
        long machine = machine(player, "Mesa azul");
        String day = gameToday().minusDays(1).toString();
        Map<String, Object> body = workout("Bulk", day, List.of(set(machine, 17.5, 3, 12, true)), null);
        body.put("routine", "A");

        JsonNode saved = save(player, body);

        assertThat(saved.path("session").path("gym").asString()).isEqualTo("Bulk");
        assertThat(saved.path("session").path("day").asString()).isEqualTo(day);
        assertThat(saved.path("session").path("routine").asString()).isEqualTo("A");
        assertThat(saved.path("session").path("sets").path(0).path("machine").asString())
                .isEqualTo("Mesa azul");
        assertThat(saved.path("session").path("sets").path(0).path("unilateral").asBoolean())
                .isTrue();
        assertThat(saved.path("proposals").size()).isZero();
        Map<String, Object> row = darumaJdbc
                .sql("SELECT s.source, s.day, s.routine_code, s.minutes, s.effort, w.machine_id, w.base_kg, "
                        + "w.added_kg, w.sets, w.reps, w.unilateral FROM workout_sessions s "
                        + "JOIN workout_sets w ON w.session_id = s.id JOIN players p ON p.id = s.player_id "
                        + "WHERE p.subject = :subject")
                .param("subject", player)
                .query()
                .singleRow();
        assertThat(row.get("source")).isEqualTo("pwa");
        assertThat(row.get("day").toString()).isEqualTo(day);
        assertThat(row.get("routine_code")).isEqualTo("A");
        assertThat(row.get("minutes")).isEqualTo(55);
        assertThat(row.get("effort")).isEqualTo(8);
        assertThat(row.get("machine_id")).isEqualTo(machine);
        assertThat(((Number) row.get("base_kg")).doubleValue()).isEqualTo(10.0);
        assertThat(((Number) row.get("added_kg")).doubleValue()).isEqualTo(17.5);
        assertThat(row.get("sets")).isEqualTo(3);
        assertThat(row.get("reps")).isEqualTo(12);
        assertThat(row.get("unilateral")).isEqualTo(true);
    }

    @Test
    void sameKeyRecordsOneWorkout() throws Exception {
        String player = PLAYER + "-key";
        gym(player, "Bulk", "Mesa azul");
        long machine = machine(player, "Mesa azul");
        Map<String, Object> body = workout("Bulk", null, List.of(set(machine, 20, 3, 10, false)), "treino-1");

        JsonNode first = save(player, body);
        JsonNode again = save(player, body);

        assertThat(again.path("session").path("sessionKey").asString())
                .isEqualTo(first.path("session").path("sessionKey").asString());
        assertThat(darumaJdbc
                        .sql("SELECT count(*) FROM workout_sessions s JOIN players p ON p.id = s.player_id "
                                + "WHERE p.subject = :subject")
                        .param("subject", player)
                        .query(Long.class)
                        .single())
                .isEqualTo(1L);
    }

    @Test
    void firstUseOfAMachineOffersTheEquivalenceAndAReplayOffersItAgain() throws Exception {
        String player = PLAYER + "-proposal";
        gym(player, "Bulk", "Mesa azul", "Mesa verde");
        long azul = machine(player, "Mesa azul");
        long verde = machine(player, "Mesa verde");
        save(player, workout("Bulk", gameToday().minusDays(3).toString(), List.of(set(azul, 20, 3, 10, false)), null));
        Map<String, Object> second = workout("Bulk", null, List.of(set(verde, 15, 3, 10, false)), "treino-2");

        JsonNode saved = save(player, second);
        JsonNode replay = save(player, second);

        assertThat(saved.path("proposals").size()).isEqualTo(1);
        JsonNode proposal = saved.path("proposals").path(0);
        assertThat(proposal.path("fromMachineId").asLong()).isEqualTo(azul);
        assertThat(proposal.path("fromMachine").asString()).isEqualTo("Mesa azul");
        assertThat(proposal.path("fromGym").asString()).isEqualTo("Bulk");
        assertThat(proposal.path("loadA").asDouble()).isEqualTo(30.0);
        assertThat(proposal.path("repsA").asInt()).isEqualTo(10);
        assertThat(proposal.path("toMachineId").asLong()).isEqualTo(verde);
        assertThat(proposal.path("loadB").asDouble()).isEqualTo(20.0);
        assertThat(proposal.path("repsB").asInt()).isEqualTo(10);
        assertThat(replay.path("proposals")).isEqualTo(saved.path("proposals"));
    }

    @Test
    void valuesOutOfBoundsAnswerValidationFailedAndStoreNothing() throws Exception {
        String player = PLAYER + "-bounds";
        gym(player, "Bulk", "Mesa azul");
        long machine = machine(player, "Mesa azul");
        List<Map<String, Object>> bodies = new java.util.ArrayList<>();
        for (int minutes : new int[] {0, 601}) {
            Map<String, Object> body = workout("Bulk", null, List.of(set(machine, 20, 3, 10, false)), null);
            body.put("minutes", minutes);
            bodies.add(body);
        }
        for (int effort : new int[] {-1, 11}) {
            Map<String, Object> body = workout("Bulk", null, List.of(set(machine, 20, 3, 10, false)), null);
            body.put("effort", effort);
            bodies.add(body);
        }
        for (double load : new double[] {-0.5, 500.5}) {
            bodies.add(workout("Bulk", null, List.of(set(machine, load, 3, 10, false)), null));
        }
        for (int reps : new int[] {0, 101}) {
            bodies.add(workout("Bulk", null, List.of(set(machine, 20, 3, reps, false)), null));
        }
        for (Map<String, Object> body : bodies) {
            mockMvc.perform(post(TrainingRoutes.WORKOUTS)
                            .with(asPlayer(player))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        }
        assertThat(darumaJdbc
                        .sql("SELECT count(*) FROM workout_sessions s JOIN players p ON p.id = s.player_id "
                                + "WHERE p.subject = :subject")
                        .param("subject", player)
                        .query(Long.class)
                        .single())
                .isZero();
    }

    @Test
    void unknownGymAnswersGymNotFound() throws Exception {
        mockMvc.perform(post(TrainingRoutes.WORKOUTS)
                        .with(asPlayer(PLAYER + "-nogym"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                workout("Nenhuma", null, List.of(set(null, 20, 3, 10, false)), null))))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "gym-not-found"));
    }

    @Test
    void aMachineOfAnotherGymAnswersMachineNotFound() throws Exception {
        String player = PLAYER + "-other";
        gym(player, "Bulk", "Mesa azul");
        gym(player, "Smart", "Mesa Smart");
        long smart = machine(player, "Mesa Smart");

        mockMvc.perform(post(TrainingRoutes.WORKOUTS)
                        .with(asPlayer(player))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                workout("Bulk", null, List.of(set(smart, 20, 3, 10, false)), null))))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "machine-not-found"));
    }

    @Test
    void withoutAnAccessTokenAnswersUnauthenticated() throws Exception {
        mockMvc.perform(post(TrainingRoutes.WORKOUTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }
}
