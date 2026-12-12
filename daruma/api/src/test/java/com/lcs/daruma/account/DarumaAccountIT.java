package com.lcs.daruma.account;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.account.controller.DarumaAccountRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Taking every Daruma record out and erasing it: the player's own data, nothing of anyone else's or of any other schema. */
class DarumaAccountIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-account";
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate adminJdbc;

    private void factWithVersion(long playerId, LocalDate night, String result, int rulesVersion, String zone) {
        darumaJdbc
                .sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source) "
                        + "VALUES (:player, 'sleep', :night, :result, :at, :zone, 1, :rules, 'mcp')")
                .param("player", playerId)
                .param("night", night)
                .param("result", result)
                .param("at", Instant.parse("2026-11-24T10:00:00Z").atOffset(ZoneOffset.UTC))
                .param("zone", zone)
                .param("rules", rulesVersion)
                .update();
    }

    private JsonNode call(String player, String tool, Map<String, Object> arguments) throws Exception {
        return mcpClient(player, READ_WRITE).callJson(tool, arguments);
    }

    /** One row in every table the v1 habits write to, through the tools Claude would use. */
    private void seedEveryTable(String player) throws Exception {
        LocalDate today = gameToday();
        String day = today.minusDays(2).toString();
        call(player, "configurar_perfil", Map.of("nascimento", "1990-05-03", "sexo", "M"));
        call(player, "configurar_metas", Map.of("treinos_semana", 4, "despertar", Map.of("seg", "07:00")));
        call(player, "registrar_noite", Map.of("noite", day, "dormiu", "23:00", "acordou", "06:30"));
        call(
                player,
                "registrar_checkin",
                Map.of(
                        "qualidade_sono",
                        3,
                        "estresse",
                        2,
                        "fadiga",
                        3,
                        "dor",
                        4,
                        "dia",
                        day,
                        "ainda",
                        List.of(Map.of("condicao", "dor_muscular", "grupo", "peito", "ativa", false))));
        call(
                player,
                "cadastrar_academia",
                Map.of(
                        "nome",
                        "Bulk",
                        "equipamentos",
                        List.of(
                                Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20),
                                Map.of(
                                        "exercicio",
                                        "Supino reto com barra",
                                        "maquina",
                                        "Supino guiado",
                                        "peso_base_kg",
                                        10))));
        call(
                player,
                "definir_rotina",
                Map.of(
                        "codigo",
                        "A",
                        "nome",
                        "Peito",
                        "exercicios",
                        List.of(Map.of("exercicio", "Supino reto com barra", "series", 4, "repeticoes", 8))));
        call(player, "planejar_semana", Map.of("dias", List.of(Map.of("dia", today.toString(), "rotina", "A"))));
        call(
                player,
                "registrar_treino",
                Map.of(
                        "academia",
                        "Bulk",
                        "minutos",
                        45,
                        "esforco",
                        7,
                        "dia",
                        day,
                        "series",
                        List.of(Map.of(
                                "exercicio", "Supino reto com barra", "carga_kg", 10, "series", 3, "repeticoes", 8))));
        long book = call(
                        player,
                        "cadastrar_livro",
                        Map.of(
                                "titulo",
                                "Meditações",
                                "autor",
                                "Marco Aurélio",
                                "paginas",
                                320,
                                "area",
                                "filosofia",
                                "genero",
                                "Estoicismo"))
                .path("result")
                .path("id")
                .asLong();
        call(player, "registrar_leitura", Map.of("livro", book, "paginas", 12, "dia", day));
        call(player, "registrar_peso", Map.of("kg", 80, "dia", day));
        call(player, "registrar_vo2max", Map.of("fonte", "laboratorio", "valor", 45.0, "dia", day));
        call(player, "remover_registro", Map.of("tipo", "peso", "chave", day));
        darumaJdbc
                .sql("INSERT INTO machine_equivalences (machine_a_id, load_a_kg, reps_a, machine_b_id, load_b_kg, "
                        + "reps_b, recorded_at) SELECT min(m.id), 30, 10, max(m.id), 20, 10, now() FROM machines m "
                        + "JOIN gyms g ON g.id = m.gym_id JOIN players p ON p.id = g.player_id "
                        + "WHERE p.subject = :player")
                .param("player", player)
                .update();
        darumaJdbc
                .sql(
                        "INSERT INTO folga_uses (player_id, entry_key, recorded_at, time_zone, schema_version, "
                                + "rules_version, source, habit, day) SELECT id, 'sleep:' || cast(:day AS text), now(), "
                                + "'America/Sao_Paulo', 1, 9, 'mcp', 'sleep', cast(:day AS date) FROM players WHERE subject = :player")
                .param("day", today.toString())
                .param("player", player)
                .update();
        darumaJdbc
                .sql("INSERT INTO focus_facts (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, habit, action) SELECT id, 'focus:sleep:1', now(), "
                        + "'America/Sao_Paulo', 1, 9, 'mcp', 'sleep', 'add' FROM players WHERE subject = :player")
                .param("player", player)
                .update();
        darumaJdbc
                .sql("INSERT INTO agenda_series (player_id, title, kind, weekdays, start_time, duration_minutes, "
                        + "starts_on) SELECT id, 'Trabalho', 'trabalho', 62, time '09:00', 540, cast(:day AS date) "
                        + "FROM players WHERE subject = :player")
                .param("day", today.toString())
                .param("player", player)
                .update();
        darumaJdbc
                .sql("INSERT INTO agenda_habit_times (player_id, habit, start_time) "
                        + "SELECT id, 'training', time '18:30' FROM players WHERE subject = :player")
                .param("player", player)
                .update();
    }

    private static final List<String> V1_TABLES = List.of(
            "player_profile",
            "player_settings",
            "sleep_facts",
            "checkin_facts",
            "condition_answers",
            "gyms",
            "machines",
            "machine_equivalences",
            "routines",
            "routine_items",
            "agenda_series",
            "agenda_events",
            "agenda_habit_times",
            "agenda_changes",
            "workout_sessions",
            "workout_sets",
            "books",
            "reading_facts",
            "bodyweight_facts",
            "vo2max_facts",
            "folga_uses",
            "focus_facts",
            "record_removals");

    private static final List<String> FACT_TABLES = List.of(
            "sleep_facts",
            "checkin_facts",
            "workout_sessions",
            "reading_facts",
            "bodyweight_facts",
            "vo2max_facts",
            "folga_uses",
            "focus_facts");

    @Test
    void exportCarriesEveryFactAndConfiguration() throws Exception {
        long id = player(PLAYER);
        factWithVersion(id, MONDAY, "fiz", 1, "America/Sao_Paulo");
        seedEveryTable(PLAYER);
        seedEveryTable("player-other");

        JsonNode export = objectMapper.readTree(
                mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer(PLAYER)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        JsonNode records = export.path("records");
        for (String table : V1_TABLES) {
            assertThat(records.path(table)).as("rows of %s", table).hasSize(rowsSeeded(table));
        }
        for (String table : FACT_TABLES) {
            JsonNode row = records.path(table).get(0);
            assertThat(row.path("rules_version").asInt())
                    .as("rules version of %s", table)
                    .isEqualTo(9);
            assertThat(row.path("time_zone").asString()).as("zone of %s", table).isEqualTo("America/Sao_Paulo");
        }
        assertThat(records.path("record_removals").get(0).path("kind").asString())
                .isEqualTo("weight");
        assertThat(records.path("workout_sets").get(0).path("exercise").asString())
                .isEqualTo("SUPINO_RETO_BARRA");
        // The v0 night is still in the export, with its version and zone.
        assertThat(export.path("facts")).hasSize(1);
        assertThat(export.path("facts").get(0).path("rulesVersion").asInt()).isEqualTo(1);
    }

    @Test
    void deleteErasesV1RowsOnly() throws Exception {
        Map<String, Long> publicBefore = publicRowCounts();
        seedEveryTable(PLAYER);
        seedEveryTable("player-other");
        long other = player("player-other");
        long mine = player(PLAYER);

        erase(PLAYER, Map.of("confirmation", "APAGAR")).andExpect(status().isNoContent());

        assertThat(count("players WHERE id = " + mine)).isZero();
        for (String table : V1_TABLES) {
            assertThat(playerRows(table, mine))
                    .as("rows of %s after delete", table)
                    .isZero();
            assertThat(playerRows(table, other))
                    .as("rows of %s kept for another player", table)
                    .isEqualTo(rowsSeeded(table));
        }
        assertThat(publicRowCounts()).isEqualTo(publicBefore);
    }

    /** The rows {@link #seedEveryTable} writes to the table for one player: the gym holds two machines. */
    private static int rowsSeeded(String table) {
        return "machines".equals(table) ? 2 : 1;
    }

    /** The rows of {@code table} that belong to the player, directly or through their parent. */
    private long playerRows(String table, long player) {
        String from =
                switch (table) {
                    case "machines" -> "machines t JOIN gyms p ON p.id = t.gym_id WHERE p.player_id = ";
                    case "machine_equivalences" ->
                        "machine_equivalences t JOIN machines m ON m.id = t.machine_a_id "
                                + "JOIN gyms p ON p.id = m.gym_id WHERE p.player_id = ";
                    case "routine_items" ->
                        "routine_items t JOIN routines p ON p.id = t.routine_id WHERE p.player_id = ";
                    case "workout_sets" ->
                        "workout_sets t JOIN workout_sessions p ON p.id = t.session_id WHERE p.player_id = ";
                    default -> table + " t WHERE t.player_id = ";
                };
        return count(from + player);
    }

    private ResultActions erase(String player, Map<String, Object> body) throws Exception {
        return mockMvc.perform(delete(DarumaAccountRoutes.DATA)
                .with(asPlayer(player))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    @Test
    void exportReturnsFactsWithVersionAndZone() throws Exception {
        long id = player(PLAYER);
        factWithVersion(id, MONDAY, "fiz", 1, "America/Sao_Paulo");
        factWithVersion(id, MONDAY, "falhei", 2, "Asia/Tokyo");
        factWithVersion(id, MONDAY.plusDays(1), "folga", 2, "America/Sao_Paulo");
        long other = player("player-other");
        factWithVersion(other, MONDAY, "fiz", 1, "America/Sao_Paulo");

        JsonNode export = objectMapper.readTree(
                mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer(PLAYER)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        // Every fact, a correction included, with the rules version and zone it was recorded under.
        JsonNode facts = export.path("facts");
        assertThat(facts).hasSize(3);
        List<String> rows = facts.valueStream()
                .map(fact -> fact.path("night").asString() + " "
                        + fact.path("result").asString() + " "
                        + fact.path("rulesVersion").asInt() + " "
                        + fact.path("timeZone").asString())
                .sorted()
                .toList();
        assertThat(rows)
                .containsExactly(
                        "2026-11-23 FALHEI 2 Asia/Tokyo",
                        "2026-11-23 FIZ 1 America/Sao_Paulo",
                        "2026-11-24 FOLGA 2 America/Sao_Paulo");
        assertThat(facts.get(0).path("schemaVersion").asInt()).isEqualTo(1);
        assertThat(facts.get(0).path("recordedAt").asString()).isEqualTo("2026-11-24T10:00:00Z");
        assertThat(facts.get(0).path("source").asString()).isEqualTo("MCP");
        // Nothing of another player: the three facts above are all of this one.
    }

    @Test
    void exportOfAPlayerWithNoDataIsEmptyAndWritesNothing() throws Exception {
        mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer("player-nobody")))
                .andExpect(status().isOk());

        assertThat(count("players")).isZero();
    }

    @Test
    void deleteErasesDarumaRowsOnly() throws Exception {
        Map<String, Long> publicBefore = publicRowCounts();
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");
        fact(id, MONDAY.plusDays(1), "falhei", Instant.now(), "America/Sao_Paulo");
        long other = player("player-other");
        fact(other, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");

        erase(PLAYER, Map.of("confirmation", "APAGAR")).andExpect(status().isNoContent());

        assertThat(count("night_facts WHERE player_id = " + id)).isZero();
        assertThat(count("players WHERE id = " + id)).isZero();
        // Another player keeps everything, and so does every public row.
        assertThat(count("players WHERE id = " + other)).isOne();
        assertThat(count("night_facts WHERE player_id = " + other)).isOne();
        assertThat(publicRowCounts()).isEqualTo(publicBefore);
    }

    @Test
    void aWrongConfirmationIs422AndDeletesNothing() throws Exception {
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");

        for (String confirmation : List.of("apagar", "APAGAR ", "SIM", "")) {
            erase(PLAYER, Map.of("confirmation", confirmation))
                    .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "delete-not-confirmed"));
        }
        erase(PLAYER, new LinkedHashMap<>()).andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));

        assertThat(count("players")).isOne();
        assertThat(count("night_facts")).isOne();
    }

    @Test
    void exportAfterDeleteIsEmpty() throws Exception {
        long id = player(PLAYER);
        fact(id, MONDAY, "fiz", Instant.now(), "America/Sao_Paulo");
        erase(PLAYER, Map.of("confirmation", "APAGAR")).andExpect(status().isNoContent());

        JsonNode export = objectMapper.readTree(
                mockMvc.perform(get(DarumaAccountRoutes.EXPORT).with(asPlayer(PLAYER)))
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        assertThat(export.path("facts")).isEmpty();
    }

    private Map<String, Long> publicRowCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String table : adminJdbc.queryForList(
                "SELECT table_name FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name",
                String.class)) {
            counts.put(table, adminJdbc.queryForObject("SELECT count(*) FROM \"" + table + "\"", Long.class));
        }
        return counts;
    }
}
