package com.lcs.daruma.account.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Every v1 row of a player, table by table, as the database holds it (the columns of a fact carry its rules version
 * and zone). Tables without a {@code player_id} reach the player through their parent.
 */
@Repository
@DependsOn("darumaMigrations")
public class AccountExportRepository {

    private static final TypeReference<Map<String, Object>> ROW = new TypeReference<>() {};

    /** Table name to the rows of the player: what follows {@code SELECT to_jsonb(t) FROM}, ordered. */
    private static final Map<String, String> TABLES = new LinkedHashMap<>();

    static {
        TABLES.put("player_profile", "player_profile t WHERE t.player_id = :player");
        TABLES.put("player_settings", own("player_settings", "t.id"));
        TABLES.put("sleep_facts", own("sleep_facts", "t.id"));
        TABLES.put("checkin_facts", own("checkin_facts", "t.id"));
        TABLES.put("condition_answers", own("condition_answers", "t.id"));
        TABLES.put("gyms", own("gyms", "t.id"));
        TABLES.put("machines", "machines t JOIN gyms p ON p.id = t.gym_id WHERE p.player_id = :player ORDER BY t.id");
        TABLES.put(
                "machine_equivalences",
                "machine_equivalences t JOIN machines m ON m.id = t.machine_a_id JOIN gyms p ON p.id = m.gym_id "
                        + "WHERE p.player_id = :player ORDER BY t.id");
        TABLES.put("routines", own("routines", "t.id"));
        TABLES.put(
                "routine_items",
                "routine_items t JOIN routines p ON p.id = t.routine_id WHERE p.player_id = :player "
                        + "ORDER BY t.routine_id, t.position");
        TABLES.put("agenda_series", own("agenda_series", "t.id"));
        TABLES.put("agenda_events", own("agenda_events", "t.id"));
        TABLES.put("agenda_habit_times", own("agenda_habit_times", "t.habit"));
        TABLES.put("agenda_changes", own("agenda_changes", "t.id"));
        TABLES.put("workout_sessions", own("workout_sessions", "t.id"));
        TABLES.put(
                "workout_sets",
                "workout_sets t JOIN workout_sessions p ON p.id = t.session_id WHERE p.player_id = :player "
                        + "ORDER BY t.session_id, t.position");
        TABLES.put("books", own("books", "t.id"));
        TABLES.put("reading_facts", own("reading_facts", "t.id"));
        TABLES.put("bodyweight_facts", own("bodyweight_facts", "t.id"));
        TABLES.put("vo2max_facts", own("vo2max_facts", "t.id"));
        TABLES.put("folga_uses", own("folga_uses", "t.id"));
        TABLES.put("focus_facts", own("focus_facts", "t.id"));
        TABLES.put("record_removals", own("record_removals", "t.id"));
    }

    private final JdbcClient jdbc;
    private final ObjectMapper objectMapper;

    public AccountExportRepository(@Qualifier("daruma") JdbcClient jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    private static String own(String table, String order) {
        return table + " t WHERE t.player_id = :player ORDER BY " + order;
    }

    /** The rows of every table, keyed by table name. */
    public Map<String, List<Map<String, Object>>> rowsOf(long playerId) {
        Map<String, List<Map<String, Object>>> rows = new LinkedHashMap<>();
        TABLES.forEach((table, from) -> rows.put(
                table,
                jdbc
                        .sql("SELECT to_jsonb(t)::text FROM " + from)
                        .param("player", playerId)
                        .query(String.class)
                        .list()
                        .stream()
                        .map(json -> objectMapper.readValue(json, ROW))
                        .toList()));
        return rows;
    }
}
