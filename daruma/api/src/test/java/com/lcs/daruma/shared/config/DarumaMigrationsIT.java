package com.lcs.daruma.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractIntegrationTest;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

/** Schema {@code daruma} follows the naming and indexing rules {@code MigrationsIT} holds schema {@code public} to. */
class DarumaMigrationsIT extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void everyConstraintCarriesAConventionalName() {
        assertThat(names("SELECT conname FROM pg_constraint WHERE connamespace = 'daruma'::regnamespace "
                        + "AND conrelid <> 'daruma.flyway_schema_history'::regclass "
                        + "AND contype IN ('p', 'u', 'f', 'c') AND conname !~ '^(pk|uk|fk|ck)_'"))
                .isEmpty();
    }

    @Test
    void everyIndexCarriesAConventionalName() {
        assertThat(names("SELECT indexname FROM pg_indexes WHERE schemaname = 'daruma' "
                        + "AND tablename <> 'flyway_schema_history' AND indexname !~ '^(pk|uk|idx)_'"))
                .isEmpty();
    }

    @Test
    void everyForeignKeyIsIndexed() {
        assertThat(names("SELECT c.conrelid::regclass::text || ' ' || c.conname FROM pg_constraint c "
                        + "WHERE c.contype = 'f' AND c.connamespace = 'daruma'::regnamespace "
                        + "AND NOT EXISTS (SELECT 1 FROM pg_index i WHERE i.indrelid = c.conrelid "
                        + "AND i.indkey[0] = c.conkey[1])"))
                .isEmpty();
    }

    @Test
    void instantColumnsAreTimestamptz() {
        assertThat(names("SELECT table_name || '.' || column_name FROM information_schema.columns "
                        + "WHERE table_schema = 'daruma' AND table_name <> 'flyway_schema_history' "
                        + "AND data_type = 'timestamp without time zone'"))
                .isEmpty();
        assertThat(names("SELECT table_name || '.' || column_name FROM information_schema.columns "
                        + "WHERE table_schema = 'daruma' AND data_type = 'timestamp with time zone'"))
                .containsExactlyInAnyOrder(
                        "players.created_at",
                        "machines.created_at",
                        "machine_equivalences.recorded_at",
                        "night_facts.recorded_at",
                        "player_profile.updated_at",
                        "player_settings.recorded_at",
                        "sleep_facts.recorded_at",
                        "sleep_facts.slept_at",
                        "sleep_facts.woke_at",
                        "checkin_facts.recorded_at",
                        "condition_answers.recorded_at",
                        "gyms.created_at",
                        "workout_sessions.recorded_at",
                        "books.created_at",
                        "reading_facts.recorded_at",
                        "bodyweight_facts.recorded_at",
                        "vo2max_facts.recorded_at",
                        "folga_uses.recorded_at",
                        "focus_facts.recorded_at",
                        "daily_answers.recorded_at",
                        "record_removals.recorded_at",
                        "agenda_changes.at");
    }

    @Test
    void aPlannedDaySurvivesTheAgendaMigrationAsATrainingEvent() {
        String schema = "daruma_agenda_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "8").migrate();
            jdbc.update("INSERT INTO " + schema + ".players (issuer, subject, created_at) VALUES ('i', 's', now())");
            jdbc.update("INSERT INTO " + schema + ".day_plans (player_id, day, routine_code) "
                    + "SELECT id, date '2026-12-07', 'A' FROM " + schema + ".players");
            jdbc.update("INSERT INTO " + schema + ".day_plans (player_id, day, routine_code) "
                    + "SELECT id, date '2026-12-09', 'B' FROM " + schema + ".players");

            flyway(schema, "9").migrate();

            assertThat(jdbc.queryForList(
                            "SELECT day::text || ' ' || kind || ' ' || routine_code FROM " + schema
                                    + ".agenda_events WHERE series_id IS NULL AND NOT cancelled ORDER BY day",
                            String.class))
                    .containsExactly("2026-12-07 treino A", "2026-12-09 treino B");
            assertThat(names("SELECT table_name FROM information_schema.tables WHERE table_schema = '" + schema
                            + "' AND table_name = 'day_plans'"))
                    .isEmpty();
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    @Test
    void aTargetsRowFromAMondayBeforeTheSundayWeekStartsOnThePrecedingSunday() {
        String schema = "daruma_targets_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "9").migrate();
            jdbc.update("INSERT INTO " + schema + ".players (issuer, subject, created_at) VALUES ('i', 's', now())");
            settings(jdbc, schema, "2026-11-30", "2026-11-30 12:00-03", 2);
            settings(jdbc, schema, "2026-11-18", "2026-11-18 12:00-03", 4);
            settings(jdbc, schema, "2026-12-14", "2026-12-12 12:00-03", 5);

            flyway(schema, "10").migrate();

            assertThat(jdbc.queryForList(
                            "SELECT effective_from::text || ' ' || training_per_week FROM " + schema
                                    + ".player_settings ORDER BY recorded_at",
                            String.class))
                    .containsExactly("2026-11-18 4", "2026-11-29 2", "2026-12-14 5");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    @Test
    void everyAgendaRowThatExistedBeforeTheHistoryStartsItAsACreation() {
        String schema = "daruma_history_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "10").migrate();
            jdbc.update("INSERT INTO " + schema + ".players (issuer, subject, created_at) VALUES ('i', 's', now())");
            jdbc.update("INSERT INTO " + schema + ".agenda_series (player_id, title, kind, weekdays, start_time, "
                    + "duration_minutes, starts_on) SELECT id, 'Trabalho', 'trabalho', 62, time '09:00', 540, "
                    + "date '2026-12-07' FROM " + schema + ".players");
            jdbc.update("INSERT INTO " + schema + ".agenda_events (player_id, day, kind, routine_code) "
                    + "SELECT id, date '2026-12-09', 'treino', 'B' FROM " + schema + ".players");
            jdbc.update("INSERT INTO " + schema + ".agenda_habit_times (player_id, habit, start_time) "
                    + "SELECT id, 'training', time '18:30' FROM " + schema + ".players");

            flyway(schema, "11").migrate();

            assertThat(jdbc.queryForList(
                            "SELECT entity || ' ' || (before IS NULL) || ' ' || (after ->> 'kind' IS NOT NULL "
                                    + "OR after ->> 'habit' IS NOT NULL) FROM " + schema
                                    + ".agenda_changes ORDER BY entity",
                            String.class))
                    .containsExactly("event true true", "habit_time true true", "series true true");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    /** A session of a gym with one set per entry {@code exercise|day|addedKg|unilateral}, on the schema at V11. */
    private void sets(JdbcTemplate jdbc, String schema, String... entries) {
        jdbc.update("INSERT INTO " + schema + ".players (issuer, subject, created_at) VALUES ('i', 's', now())");
        jdbc.update("INSERT INTO " + schema + ".gyms (player_id, name, created_at) SELECT id, 'Bulk Fit', now() FROM "
                + schema + ".players");
        for (String entry : entries) {
            List<String> part = List.of(StringUtils.delimitedListToStringArray(entry, "|"));
            jdbc.update(
                    "INSERT INTO " + schema + ".machines (gym_id, exercise, name, base_kg, created_at) "
                            + "SELECT id, ?, ?, 0, now() FROM " + schema + ".gyms",
                    part.get(0),
                    part.get(0));
            jdbc.update(
                    "INSERT INTO " + schema + ".workout_sessions (player_id, entry_key, recorded_at, time_zone, "
                            + "schema_version, rules_version, source, day, gym_id, minutes, effort) SELECT p.id, ?, now(), "
                            + "'America/Sao_Paulo', 2, 1, 'mcp', ?::date, g.id, 60, 7 FROM " + schema + ".players p, "
                            + schema + ".gyms g",
                    part.get(0) + part.get(1),
                    part.get(1));
            jdbc.update(
                    "INSERT INTO " + schema + ".workout_sets (session_id, position, exercise, machine_id, base_kg, "
                            + "added_kg, sets, reps, unilateral) SELECT s.id, 0, ?, m.id, 0, ?::numeric, 3, 10, ?::boolean "
                            + "FROM " + schema + ".workout_sessions s, " + schema + ".machines m WHERE s.entry_key = ? "
                            + "AND m.exercise = ?",
                    part.get(0),
                    part.get(2),
                    part.get(3),
                    part.get(0) + part.get(1),
                    part.get(0));
        }
    }

    private List<String> setsRead(JdbcTemplate jdbc, String schema) {
        return jdbc.queryForList(
                "SELECT w.exercise || ' ' || s.day || ' ' || w.added_kg || ' ' || w.unilateral FROM " + schema
                        + ".workout_sets w JOIN " + schema + ".workout_sessions s ON s.id = w.session_id "
                        + "ORDER BY s.day, w.exercise",
                String.class);
    }

    @Test
    void aDumbbellSetStoredTogetherReadsPerSideAfterV12() {
        String schema = "daruma_v12_dumbbell_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "11").migrate();
            sets(jdbc, schema, "ROSCA_ALTERNADA|2026-12-01|8|false", "AFUNDO|2026-12-02|10|true");

            flyway(schema, "12").migrate();

            assertThat(setsRead(jdbc, schema))
                    .containsExactly("ROSCA_ALTERNADA 2026-12-01 8.00 true", "AFUNDO 2026-12-02 10.00 true");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    @Test
    void aMachineSetStoredTogetherStaysTogetherAfterV12() {
        String schema = "daruma_v12_machine_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "11").migrate();
            sets(jdbc, schema, "PUXADA_FRONTAL|2026-12-01|40|false", "SUPINO_RETO_BARRA|2026-12-02|10|false");

            flyway(schema, "12").migrate();

            assertThat(setsRead(jdbc, schema))
                    .containsExactly(
                            "PUXADA_FRONTAL 2026-12-01 40.00 false", "SUPINO_RETO_BARRA 2026-12-02 10.00 false");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    @Test
    void elevacaoLateralBecomesOnePerSideLineAfterV12() {
        String schema = "daruma_v12_lateral_it";
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        try {
            flyway(schema, "11").migrate();
            sets(jdbc, schema, "ELEVACAO_LATERAL|2026-12-01|4|false");
            jdbc.update("INSERT INTO " + schema + ".workout_sessions (player_id, entry_key, recorded_at, time_zone, "
                    + "schema_version, rules_version, source, day, gym_id, minutes, effort) SELECT player_id, 'last', "
                    + "now(), 'America/Sao_Paulo', 2, 1, 'mcp', date '2026-12-12', gym_id, 60, 7 FROM " + schema
                    + ".workout_sessions");
            jdbc.update("INSERT INTO " + schema + ".workout_sets (session_id, position, exercise, machine_id, base_kg, "
                    + "added_kg, sets, reps, unilateral) SELECT s.id, 0, 'ELEVACAO_LATERAL', w.machine_id, 0, 5, 3, "
                    + "10, true FROM " + schema + ".workout_sessions s, " + schema + ".workout_sets w "
                    + "WHERE s.entry_key = 'last'");

            flyway(schema, "12").migrate();

            assertThat(jdbc.queryForList(
                            "SELECT count(DISTINCT w.machine_id || ' ' || w.unilateral) || ' ' || string_agg("
                                    + "w.added_kg::text, ' > ' ORDER BY s.day) FROM " + schema + ".workout_sets w JOIN "
                                    + schema + ".workout_sessions s ON s.id = w.session_id",
                            String.class))
                    .containsExactly("1 4.00 > 5.00");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    private void settings(JdbcTemplate jdbc, String schema, String from, String recordedAt, int training) {
        jdbc.update(
                "INSERT INTO " + schema + ".player_settings (player_id, effective_from, recorded_at, "
                        + "training_per_week, reading_days_per_week) SELECT id, ?::date, ?::timestamptz, ?, 3 FROM "
                        + schema + ".players",
                from,
                recordedAt,
                training);
    }

    private Flyway flyway(String schema, String target) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .createSchemas(true)
                .locations("classpath:db/daruma")
                .target(target)
                .load();
    }

    private List<String> names(String sql) {
        return new JdbcTemplate(dataSource).queryForList(sql, String.class);
    }
}
