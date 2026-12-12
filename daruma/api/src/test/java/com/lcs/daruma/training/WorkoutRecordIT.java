package com.lcs.daruma.training;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.model.WorkoutSetEntry;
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
                .startsWith("Treino de 20/11 registrado em Bulk: 60 min, esforço 8, carga 480, 2 exercícios "
                        + "(Supino reto com barra 10 kg 3x8, Leg press 100 kg 3x12).");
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
                .extracting(
                        SetInput::exercise,
                        SetInput::machine,
                        SetInput::baseKg,
                        SetInput::addedKg,
                        SetInput::sets,
                        SetInput::reps,
                        SetInput::unilateral)
                .containsExactly(
                        tuple(Exercise.SUPINO_RETO_BARRA, "Supino reto com barra", 20.0, 12.5, 4, 6, false),
                        tuple(Exercise.REMADA_BAIXA, "Remada baixa", 0.0, 40.0, 3, 10, false));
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

    private void flexoras() throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bernal",
                        "equipamentos",
                        List.of(
                                Map.of("exercicio", "Cadeira flexora", "maquina", "Flexora azul", "peso_base_kg", 10),
                                Map.of(
                                        "exercicio",
                                        "Cadeira flexora",
                                        "maquina",
                                        "Flexora verde",
                                        "peso_base_kg",
                                        15))));
    }

    private void recordAs(String gym, WorkoutSetEntry entry) {
        workouts.record(
                new PlayerRef(ISSUER, PLAYER),
                new RecordWorkoutCommand(null, null, gym, null, 60, 8, List.of(entry), null, null, NightSource.MCP));
    }

    private List<String> setMachines() {
        return darumaJdbc
                .sql("SELECT m.name || ' ' || w.base_kg || ' ' || w.unilateral FROM workout_sets w "
                        + "JOIN machines m ON m.id = w.machine_id ORDER BY w.id")
                .query(String.class)
                .list();
    }

    @Test
    void setGoesToTheOnlyMachineOfItsExercise() throws Exception {
        bulk(20);

        call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 10, 3, 8))));

        assertThat(count("machines")).isOne();
        assertThat(setMachines()).containsExactly("Supino reto com barra 20.00 false");
    }

    @Test
    void claudeWithoutMachineUsesTheLastUsedInThatGym() throws Exception {
        flexoras();
        recordAs("Bernal", new WorkoutSetEntry("Cadeira flexora", null, "Flexora verde", 30, 3, 10, false));

        call("registrar_treino", session("Bernal", List.of(set("Cadeira flexora", 32.5, 3, 10))));

        assertThat(setMachines()).containsExactly("Flexora verde 15.00 false", "Flexora verde 15.00 false");
        assertThat(count("machines")).isEqualTo(2);
    }

    @Test
    void firstSetOfAnExerciseWithoutMachineCreatesOneWithBaseZero() throws Exception {
        bulk(20);

        call("registrar_treino", session("Bulk", List.of(set("Leg press", 100, 3, 12))));

        assertThat(darumaJdbc
                        .sql("SELECT name || ' ' || base_kg FROM machines WHERE exercise = 'LEG_PRESS'")
                        .query(String.class)
                        .list())
                .containsExactly("Leg press 0.00");
        assertThat(setMachines()).containsExactly("Leg press 0.00 false");
    }

    @Test
    void unilateralSetIsStoredPerSide() throws Exception {
        bulk(20);

        recordAs("Bulk", new WorkoutSetEntry("Supino reto com barra", null, null, 12.5, 3, 10, true));

        assertThat(darumaJdbc
                        .sql("SELECT unilateral || ' ' || added_kg || ' ' || sets || 'x' || reps FROM workout_sets")
                        .query(String.class)
                        .list())
                .containsExactly("true 12.50 3x10");
        assertThat(workouts.sessionsOf(player(PLAYER)).getFirst().workout().sets())
                .extracting(SetInput::unilateral, SetInput::addedKg, SetInput::reps)
                .containsExactly(tuple(true, 12.5, 10));
    }

    @Test
    void schemaVersionOneSetsReadAsBilateral() throws Exception {
        bulk(20);
        long playerId = player(PLAYER);
        darumaJdbc
                .sql("INSERT INTO workout_sessions (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, day, gym_id, minutes, effort) SELECT :player, 'old', now(), "
                        + "'America/Sao_Paulo', 1, 1, 'mcp', date '2026-11-01', id, 60, 7 FROM gyms")
                .param("player", playerId)
                .update();
        darumaJdbc
                .sql("INSERT INTO workout_sets (session_id, position, exercise, machine_id, base_kg, added_kg, "
                        + "sets, reps, unilateral) SELECT s.id, 0, 'SUPINO_RETO_BARRA', m.id, 20, 10, 3, 8, false "
                        + "FROM workout_sessions s, machines m WHERE s.entry_key = 'old'")
                .update();

        call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 10, 3, 8))));

        assertThat(workouts.sessionsOf(playerId))
                .flatExtracting(w -> w.workout().sets())
                .extracting(SetInput::unilateral)
                .containsExactly(false, false);
        assertThat(darumaJdbc
                        .sql("SELECT schema_version FROM workout_sessions WHERE entry_key = 'old'")
                        .query(Integer.class)
                        .single())
                .isOne();
        assertThat(darumaJdbc
                        .sql("SELECT schema_version FROM workout_sessions WHERE entry_key <> 'old'")
                        .query(Integer.class)
                        .single())
                .isEqualTo(2);
    }

    private List<Double> totals() {
        return workouts.sessionsOf(player(PLAYER)).stream()
                .flatMap(w -> w.workout().sets().stream())
                .map(SetInput::totalKg)
                .toList();
    }

    @Test
    void aSetTotalIsTheMachinesCurrentBasePlusItsLoad() throws Exception {
        bulk(18);

        call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 5, 3, 8))));

        assertThat(totals()).containsExactly(23.0);
    }

    @Test
    void aBaseChangeRewritesEveryPastTotalOnThatMachine() throws Exception {
        bulk(20);
        call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 5, 3, 8))));

        bulk(18);

        assertThat(totals()).containsExactly(23.0);
        assertThat(call("ver_treino", Map.of()).path("result").path("gyms").toString())
                .contains("\"baseKg\":18.0");
    }

    @Test
    void aBaseChangeKeepsLoadRepsAndSets() throws Exception {
        bulk(20);
        call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 5, 3, 8))));

        bulk(18);

        assertThat(workouts.sessionsOf(player(PLAYER)).getFirst().workout().sets())
                .extracting(SetInput::addedKg, SetInput::sets, SetInput::reps)
                .containsExactly(tuple(5.0, 3, 8));
    }

    @Test
    void aBaseChangeLeavesOtherMachinesAlone() throws Exception {
        call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(
                                Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20),
                                Map.of("exercicio", "Agachamento livre", "peso_base_kg", 15))));
        call(
                "registrar_treino",
                session("Bulk", List.of(set("Supino reto com barra", 5, 3, 8), set("Agachamento livre", 10, 3, 8))));

        bulk(18);

        assertThat(totals()).containsExactly(23.0, 25.0);
    }

    @Test
    void aNewSetTotalsWithTheCurrentBase() throws Exception {
        bulk(20);
        bulk(18);

        JsonNode reply = call("registrar_treino", session("Bulk", List.of(set("Supino reto com barra", 5, 3, 8))));

        assertThat(reply.path("result").path("sets").path(0).path("totalKg").asDouble())
                .isEqualTo(23.0);
    }
}
