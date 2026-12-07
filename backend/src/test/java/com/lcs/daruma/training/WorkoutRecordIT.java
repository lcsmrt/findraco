package com.lcs.daruma.training;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.service.WorkoutService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

/** Recording a workout: the gym's base weight is snapshotted per set, a known session key makes a new version. */
class WorkoutRecordIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-workout";
    private static final String DAY = "2026-11-20";

    @Autowired
    private WorkoutService workouts;

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private void bulk(double benchBarKg) throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", benchBarKg))));
    }

    private static Map<String, Object> set(String exercise, double kg, int sets, int reps) {
        return Map.of("exercicio", exercise, "carga_kg", kg, "series", sets, "repeticoes", reps);
    }

    private static Map<String, Object> session(String gym, List<Map<String, Object>> sets) {
        return Map.of("academia", gym, "minutos", 60, "esforco", 8, "dia", DAY, "series", sets);
    }

    @Test
    void sessionStoresSetsWithSnapshottedBase() throws Exception {
        bulk(20);

        JsonNode reply = call(
                "registrar_treino",
                session("bulk", List.of(set("Supino reto com barra", 10, 3, 8), set("Leg press", 100, 3, 12))));
        bulk(25);

        assertThat(reply.path("result").path("load").asInt()).isEqualTo(480);
        assertThat(reply.path("result").path("gym").asString()).isEqualTo("Bulk");
        assertThat(reply.path("result").path("sets").path(0).path("totalKg").asDouble())
                .isEqualTo(30.0);
        assertThat(reply.path("result").path("sets").path(1).path("totalKg").asDouble())
                .isEqualTo(100.0);
        assertThat(reply.path("narracao").asString())
                .startsWith("Treino de 20/11 registrado em Bulk: 60 min, esforço 8, carga 480, 2 exercícios.");
        assertThat(darumaJdbc
                        .sql("SELECT s.day::text || ' ' || s.minutes || ' ' || s.effort || ' ' || w.position || ' ' "
                                + "|| w.exercise || ' ' || w.base_kg || ' ' || w.added_kg || ' ' || w.sets || 'x' "
                                + "|| w.reps FROM workout_sessions s JOIN workout_sets w ON w.session_id = s.id "
                                + "ORDER BY w.position")
                        .query(String.class)
                        .list())
                .containsExactly(
                        "2026-11-20 60 8 0 SUPINO_RETO_BARRA 20.00 10.00 3x8",
                        "2026-11-20 60 8 1 LEG_PRESS 0.00 100.00 3x12");
    }

    @Test
    void exercisesOutsideTheRoutineAreAccepted() throws Exception {
        bulk(20);
        call(
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Peito",
                        "exercicios",
                        List.of(Map.of("exercicio", "Supino reto com barra", "series", 4, "repeticoes", 8))));
        Map<String, Object> arguments = new java.util.HashMap<>(
                session("Bulk", List.of(set("Supino reto com barra", 10, 4, 8), set("Remada baixa", 40, 3, 10))));
        arguments.put("rotina", "A");

        JsonNode reply = call("registrar_treino", arguments);

        assertThat(reply.path("result").path("routine").asString()).isEqualTo("A");
        assertThat(count("workout_sets")).isEqualTo(2);
    }

    @Test
    void sameSessionKeyMakesNewVersionAndKeepsOld() throws Exception {
        bulk(20);
        Map<String, Object> first =
                new java.util.HashMap<>(session("Bulk", List.of(set("Supino reto com barra", 10, 3, 8))));
        first.put("sessao", "s-1");
        Map<String, Object> corrected = new java.util.HashMap<>(
                session("Bulk", List.of(set("Supino reto com barra", 12.5, 4, 6), set("Remada baixa", 40, 3, 10))));
        corrected.put("sessao", "s-1");

        JsonNode firstReply = call("registrar_treino", first);
        call("registrar_treino", corrected);

        assertThat(firstReply.path("result").path("sessionKey").asString()).isEqualTo("s-1");
        assertThat(count("workout_sessions WHERE entry_key = 's-1'")).isEqualTo(2);
        assertThat(count("workout_sets")).isEqualTo(3);
        List<StoredWorkout> effective = workouts.sessionsOf(player(PLAYER));
        assertThat(effective).hasSize(1);
        assertThat(effective.getFirst().workout().sets())
                .containsExactly(
                        new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 12.5, 4, 6),
                        new SetInput(Exercise.REMADA_BAIXA, 0, 40, 3, 10));
    }

    @Test
    void unknownGymIsRefused() throws Exception {
        JsonNode refused = mcpClient(PLAYER, READ_WRITE)
                .callTool("registrar_treino", session("Inexistente", List.of(set("Leg press", 100, 3, 12))));
        JsonNode outsideCatalog = mcpClient(PLAYER, READ_WRITE)
                .callTool("registrar_treino", session("Bulk", List.of(set("Supino na lua", 10, 3, 8))));

        assertThat(errorText(refused)).isEqualTo("Academia não cadastrada: Inexistente.");
        assertThat(errorText(outsideCatalog)).isEqualTo("Exercício fora do catálogo: Supino na lua.");
        assertThat(count("workout_sessions")).isZero();
        assertThat(count("workout_sets")).isZero();
    }

    @Test
    void retryWithSameKeyStoresOneSession() throws Exception {
        bulk(20);
        Map<String, Object> arguments = new java.util.HashMap<>(session("Bulk", List.of(set("Leg press", 100, 3, 12))));
        arguments.put("chave", "k-workout");

        JsonNode first = call("registrar_treino", arguments);
        JsonNode retry = call("registrar_treino", arguments);

        assertThat(retry).isEqualTo(first);
        assertThat(count("workout_sessions")).isOne();
    }
}
