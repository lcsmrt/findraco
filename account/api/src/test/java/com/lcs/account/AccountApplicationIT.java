package com.lcs.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.account.support.AbstractIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class AccountApplicationIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void startsAndAppliesTheMigrations() {
        List<Boolean> applied = jdbc.sql("SELECT success FROM flyway_schema_history WHERE version IS NOT NULL")
                .query(Boolean.class)
                .list();
        List<String> tables = jdbc.sql("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'")
                .query(String.class)
                .list();

        assertThat(applied).isNotEmpty().containsOnly(true);
        assertThat(tables)
                .contains(
                        "users",
                        "password_reset_tokens",
                        "oauth2_authorization",
                        "oauth2_authorization_consent",
                        "spring_session",
                        "spring_session_attributes");
    }

    @Test
    void anImportedIdIsFollowedByAFreshOneOnceTheSequenceIsAdvanced() {
        jdbc.sql("INSERT INTO users (id, email, name, password_hash, created_at) "
                        + "VALUES (41, 'old@example.com', 'Old', 'hash', now())")
                .update();
        jdbc.sql("SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT max(id) FROM users))")
                .query()
                .singleValue();

        long next = jdbc.sql("INSERT INTO users (email, name, password_hash, created_at) "
                        + "VALUES ('new@example.com', 'New', 'hash', now()) RETURNING id")
                .query(Long.class)
                .single();

        assertThat(next).isEqualTo(42);
    }
}
