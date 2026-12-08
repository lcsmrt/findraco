package com.lcs.daruma.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.findraco.support.AbstractIntegrationTest;
import java.util.Map;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** V4 and V5 run on a database shaped like production's (V3 with real sessions and gyms), never on an empty one. */
class TrainingMachinesMigrationIT extends AbstractIntegrationTest {

    private static final String SCHEMA = "daruma_machines_it";
    private static final String S = SCHEMA + ".";

    @Autowired
    private DataSource dataSource;

    @Test
    void buildsOneMachinePerGymAndExerciseAndAttachesEverySet() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        try {
            flyway("3").migrate();
            seedProductionShape(jdbc);

            flyway("4").migrate();

            assertThat(jdbc.queryForList("SELECT g.name AS gym, m.exercise, m.name, m.base_kg FROM " + S
                            + "machines m JOIN " + S + "gyms g ON g.id = m.gym_id ORDER BY g.name, m.exercise"))
                    .containsExactly(
                            machine("Bernal Espaço Fitness", "ELEVACAO_LATERAL", "Elevação lateral", "0.00"),
                            machine("Bernal Espaço Fitness", "LEG_PRESS", "Leg press", "0.00"),
                            machine("Bulk Fit", "PUXADA_FRONTAL", "Puxada frontal", "0.00"),
                            machine("Bulk Fit", "SUPINO_RETO_BARRA", "Supino reto com barra", "20.00"));
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + S + "workout_sets", Long.class))
                    .isEqualTo(4);
            assertThat(jdbc.queryForObject(
                            "SELECT count(*) FROM " + S + "workout_sets WHERE machine_id IS NULL", Long.class))
                    .isZero();
            assertThat(jdbc.queryForList("SELECT w.exercise, m.exercise AS machine_exercise, "
                            + "s.gym_id = m.gym_id AS same_gym, w.base_kg, w.unilateral FROM " + S + "workout_sets w "
                            + "JOIN " + S + "workout_sessions s ON s.id = w.session_id JOIN " + S
                            + "machines m ON m.id = w.machine_id"))
                    .allSatisfy(row -> {
                        assertThat(row.get("machine_exercise")).isEqualTo(row.get("exercise"));
                        assertThat(row.get("same_gym")).isEqualTo(true);
                        assertThat(row.get("unilateral")).isEqualTo(false);
                    });
            assertThat(jdbc.queryForObject(
                            "SELECT base_kg FROM " + S + "workout_sets WHERE exercise = 'SUPINO_RETO_BARRA'",
                            java.math.BigDecimal.class))
                    .isEqualByComparingTo("20");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        }
    }

    @Test
    void contractLeavesNoSetWithoutMachine() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        try {
            flyway("3").migrate();
            seedProductionShape(jdbc);

            flyway("5").migrate();

            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + S + "workout_sets", Long.class))
                    .isEqualTo(4);
            assertThat(jdbc.queryForObject(
                            "SELECT count(*) FROM " + S + "workout_sets WHERE machine_id IS NULL", Long.class))
                    .isZero();
            assertThat(jdbc.queryForObject(
                            "SELECT is_nullable FROM information_schema.columns WHERE table_schema = ? "
                                    + "AND table_name = 'workout_sets' AND column_name = 'machine_id'",
                            String.class,
                            SCHEMA))
                    .isEqualTo("NO");
            assertThat(jdbc.queryForObject(
                            "SELECT count(*) FROM information_schema.tables WHERE table_schema = ? "
                                    + "AND table_name = 'gym_equipment'",
                            Long.class,
                            SCHEMA))
                    .isZero();
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + S + "machines", Long.class))
                    .isEqualTo(4);
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        }
    }

    private static Map<String, Object> machine(String gym, String exercise, String name, String base) {
        return Map.of("gym", gym, "exercise", exercise, "name", name, "base_kg", new java.math.BigDecimal(base));
    }

    /**
     * Production's shape: one player, Bernal with no equipment, Bulk Fit with Supino at 20 kg, one session per gym, a
     * superseded version of Bulk Fit's session (with an exercise found nowhere else) and a removed session in Bernal.
     */
    private void seedProductionShape(JdbcTemplate jdbc) {
        jdbc.update("INSERT INTO " + S + "players (issuer, subject, created_at) VALUES ('i', 's', now())");
        jdbc.update("INSERT INTO " + S
                + "gyms (player_id, name, created_at) SELECT id, 'Bernal Espaço Fitness', now() FROM " + S + "players");
        jdbc.update("INSERT INTO " + S + "gyms (player_id, name, created_at) SELECT id, 'Bulk Fit', now() FROM " + S
                + "players");
        jdbc.update("INSERT INTO " + S
                + "gym_equipment (gym_id, exercise, base_kg) SELECT id, 'SUPINO_RETO_BARRA', 20 FROM " + S
                + "gyms WHERE name = 'Bulk Fit'");

        session(jdbc, "Bernal Espaço Fitness", "bernal-1", "2026-12-01 10:00+00", "LEG_PRESS", 0);
        session(jdbc, "Bulk Fit", "bulk-1", "2026-12-02 10:00+00", "PUXADA_FRONTAL", 0);
        session(jdbc, "Bulk Fit", "bulk-1", "2026-12-02 11:00+00", "SUPINO_RETO_BARRA", 20);
        session(jdbc, "Bernal Espaço Fitness", "bernal-removed", "2026-12-03 10:00+00", "ELEVACAO_LATERAL", 0);
        jdbc.update("INSERT INTO " + S + "record_removals (player_id, kind, entry_key, recorded_at, time_zone, source) "
                + "SELECT id, 'workout', 'bernal-removed', timestamptz '2026-12-03 12:00+00', 'America/Sao_Paulo', 'mcp' FROM "
                + S + "players");
    }

    private void session(JdbcTemplate jdbc, String gym, String entryKey, String at, String exercise, int base) {
        jdbc.update(
                "INSERT INTO " + S + "workout_sessions (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, day, gym_id, minutes, effort) SELECT g.player_id, ?, "
                        + "?::timestamptz, 'America/Sao_Paulo', 1, 1, 'mcp', date '2026-12-01', g.id, 60, 7 FROM " + S
                        + "gyms g WHERE g.name = ?",
                entryKey,
                at,
                gym);
        jdbc.update(
                "INSERT INTO " + S + "workout_sets (session_id, position, exercise, base_kg, added_kg, sets, reps) "
                        + "SELECT max(id), 1, ?, ?, 30, 3, 10 FROM " + S + "workout_sessions",
                exercise,
                base);
    }

    private Flyway flyway(String target) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas(SCHEMA)
                .defaultSchema(SCHEMA)
                .createSchemas(true)
                .locations("classpath:db/daruma")
                .target(target)
                .load();
    }
}
