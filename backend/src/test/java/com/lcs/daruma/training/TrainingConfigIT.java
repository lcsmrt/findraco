package com.lcs.daruma.training;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractDarumaIT;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** What Claude configures for training: gyms, routines and the week plan. */
class TrainingConfigIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-training-config";

    private JsonNode call(String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(PLAYER, READ_WRITE).callJson(tool, arguments);
    }

    private static Map<String, Object> equipment(String exercise, double kg) {
        return Map.of("exercicio", exercise, "peso_base_kg", kg);
    }

    private static Map<String, Object> item(String exercise, int sets, int reps) {
        return Map.of("exercicio", exercise, "series", sets, "repeticoes", reps);
    }

    private List<String> rows(String sql) {
        return darumaJdbc.sql(sql).query(String.class).list();
    }

    @Test
    void gymReplacesItsBaseWeights() throws Exception {
        JsonNode first = call(
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(equipment("Supino reto com barra", 20), equipment("leg press", 0))));
        call("cadastrar_academia", Map.of("nome", "bulk", "equipamentos", List.of(equipment("SUPINO_RETO_BARRA", 15))));

        assertThat(first.path("narracao").asString())
                .isEqualTo("Academia Bulk salva: Supino reto com barra 20,0 kg, Leg press 0,0 kg.");
        assertThat(count("gyms")).isOne();
        assertThat(rows("SELECT exercise || ' ' || base_kg::text FROM gym_equipment"))
                .containsExactly("SUPINO_RETO_BARRA 15.00");
    }

    @Test
    void routineReplacesSameCode() throws Exception {
        call(
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Peito e tríceps",
                        "exercicios",
                        List.of(item("Supino reto com barra", 4, 8), item("Tríceps corda", 3, 12))));
        call(
                "definir_rotina",
                Map.of("codigo", "B", "nome", "Costas", "exercicios", List.of(item("Puxada frontal", 4, 10))));
        call(
                "definir_rotina",
                Map.of("codigo", "A", "nome", "Peito", "exercicios", List.of(item("Crucifixo máquina", 3, 15))));

        assertThat(rows("SELECT code || ' ' || name FROM routines ORDER BY code"))
                .containsExactly("A Peito", "B Costas");
        assertThat(rows("SELECT r.code || ' ' || i.position || ' ' || i.exercise || ' ' || i.target_sets || 'x' "
                        + "|| i.target_reps FROM routine_items i JOIN routines r ON r.id = i.routine_id "
                        + "ORDER BY r.code, i.position"))
                .containsExactly("A 0 CRUCIFIXO_MAQUINA 3x15", "B 0 PUXADA_FRONTAL 4x10");
    }

    @Test
    void exerciseOutsideCatalogIsRefused() throws Exception {
        JsonNode gym = mcpClient(PLAYER, READ_WRITE)
                .callTool(
                        "cadastrar_academia",
                        Map.of(
                                "nome",
                                "Bulk",
                                "equipamentos",
                                List.of(equipment("Supino reto com barra", 20), equipment("Supino na lua", 5))));
        JsonNode routine = mcpClient(PLAYER, READ_WRITE)
                .callTool(
                        "definir_rotina",
                        Map.of("codigo", "A", "nome", "X", "exercicios", List.of(item("Remada fantasma", 3, 10))));

        assertThat(errorText(gym)).isEqualTo("Exercício fora do catálogo: Supino na lua.");
        assertThat(errorText(routine)).isEqualTo("Exercício fora do catálogo: Remada fantasma.");
        assertThat(count("gyms")).isZero();
        assertThat(count("gym_equipment")).isZero();
        assertThat(count("routines")).isZero();
        assertThat(count("routine_items")).isZero();
    }

    @Test
    void weekPlanReplacesDays() throws Exception {
        call(
                "planejar_semana",
                Map.of(
                        "dias",
                        List.of(
                                Map.of("dia", "2026-12-07", "rotina", "A"),
                                Map.of("dia", "2026-12-08", "rotina", "B"))));
        JsonNode second = call(
                "planejar_semana",
                Map.of(
                        "dias",
                        List.of(
                                Map.of("dia", "2026-12-07", "rotina", "C"),
                                Map.of("dia", "2026-12-09", "rotina", "A"))));

        assertThat(second.path("narracao").asString())
                .isEqualTo("Plano salvo: seg 07/12 rotina C, qua 09/12 rotina A.");
        assertThat(rows("SELECT day::text || ' ' || routine_code FROM day_plans ORDER BY day"))
                .containsExactly("2026-12-07 C", "2026-12-08 B", "2026-12-09 A");

        call("planejar_semana", Map.of("dias", List.of(clear("2026-12-08"))));
        assertThat(rows("SELECT day::text FROM day_plans ORDER BY day")).containsExactly("2026-12-07", "2026-12-09");
    }

    private static Map<String, Object> clear(String day) {
        Map<String, Object> entry = new java.util.HashMap<>();
        entry.put("dia", day);
        entry.put("rotina", null);
        return entry;
    }
}
