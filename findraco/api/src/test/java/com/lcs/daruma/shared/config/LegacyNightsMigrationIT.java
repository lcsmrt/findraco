package com.lcs.daruma.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.findraco.support.AbstractIntegrationTest;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** v1's migrations run on a database that already holds v0 nights, as production does. */
class LegacyNightsMigrationIT extends AbstractIntegrationTest {

    private static final String SCHEMA = "daruma_legacy_it";

    @Autowired
    private DataSource dataSource;

    @Test
    void v0NightsSurviveV3Unchanged() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        try {
            flyway("2").migrate();
            jdbc.update("INSERT INTO " + SCHEMA + ".players (issuer, subject, created_at) VALUES ('i', 's', now())");
            for (String result : List.of("fiz", "falhei", "folga", "removida")) {
                jdbc.update(
                        "INSERT INTO " + SCHEMA + ".night_facts (player_id, habit, night, result, recorded_at, "
                                + "time_zone, schema_version, rules_version, source, idempotency_key) "
                                + "SELECT id, 'sleep', date '2026-11-30' + length(?), ?, "
                                + "timestamptz '2026-12-01 10:00+00' + length(?) * interval '1 hour', "
                                + "'America/Sao_Paulo', 1, 1, 'mcp', ? FROM " + SCHEMA + ".players",
                        result,
                        result,
                        result,
                        "key-" + result);
            }
            List<Map<String, Object>> before = nights(jdbc);
            assertThat(before).hasSize(4);

            flyway(null).migrate();

            assertThat(nights(jdbc)).isEqualTo(before);
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + SCHEMA + ".sleep_facts", Long.class))
                    .isZero();
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        }
    }

    private List<Map<String, Object>> nights(JdbcTemplate jdbc) {
        return jdbc.queryForList("SELECT * FROM " + SCHEMA + ".night_facts ORDER BY id");
    }

    private Flyway flyway(String target) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas(SCHEMA)
                .defaultSchema(SCHEMA)
                .createSchemas(true)
                .locations("classpath:db/daruma")
                .target(target == null ? "latest" : target)
                .load();
    }
}
