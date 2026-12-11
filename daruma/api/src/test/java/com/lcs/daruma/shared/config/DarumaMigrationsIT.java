package com.lcs.daruma.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.support.AbstractIntegrationTest;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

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
                        "record_removals.recorded_at");
    }

    private List<String> names(String sql) {
        return new JdbcTemplate(dataSource).queryForList(sql, String.class);
    }
}
