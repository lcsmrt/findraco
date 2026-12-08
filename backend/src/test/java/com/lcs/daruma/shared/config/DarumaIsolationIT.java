package com.lcs.daruma.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.findraco.support.AbstractIntegrationTest;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

class DarumaIsolationIT extends AbstractIntegrationTest {

    @Autowired
    private DataSource findracoDataSource;

    @Autowired
    @Qualifier("daruma")
    private DataSource darumaDataSource;

    @Autowired
    private ApplicationContext context;

    @Test
    void playerIsIssuerAndSubjectWithNoForeignKey() {
        JdbcTemplate daruma = new JdbcTemplate(darumaDataSource);
        JdbcTemplate admin = new JdbcTemplate(findracoDataSource);

        List<String> playerColumns = admin.queryForList(
                "SELECT column_name FROM information_schema.columns "
                        + "WHERE table_schema = 'daruma' AND table_name = 'players'",
                String.class);
        assertThat(playerColumns).contains("issuer", "subject").doesNotContain("user_id");

        List<String> foreignKeysOutsideDaruma = admin.queryForList(
                "SELECT c.conname FROM pg_constraint c "
                        + "JOIN pg_class referencing ON referencing.oid = c.conrelid "
                        + "JOIN pg_class referenced ON referenced.oid = c.confrelid "
                        + "WHERE c.contype = 'f' AND referencing.relnamespace = 'daruma'::regnamespace "
                        + "AND referenced.relnamespace <> 'daruma'::regnamespace",
                String.class);
        assertThat(foreignKeysOutsideDaruma).isEmpty();

        String insert = "INSERT INTO players (issuer, subject, created_at) VALUES ('https://issuer', 'abc', now())";
        daruma.update(insert);
        assertThatThrownBy(() -> daruma.update(insert))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_players_issuer_subject");
    }

    @Test
    void darumaRoleCannotReadFindracoAndHasItsOwnHistory() {
        JdbcTemplate daruma = new JdbcTemplate(darumaDataSource);
        JdbcTemplate admin = new JdbcTemplate(findracoDataSource);

        assertThat(daruma.queryForObject("SELECT current_user", String.class)).isEqualTo("daruma");

        assertThatThrownBy(() -> daruma.queryForList("SELECT * FROM public.users"))
                .hasRootCauseInstanceOf(SQLException.class)
                .rootCause()
                .extracting(cause -> ((SQLException) cause).getSQLState())
                .isEqualTo("42501");
        assertThat(admin.queryForObject("SELECT has_schema_privilege('daruma', 'public', 'USAGE')", Boolean.class))
                .isFalse();

        assertThat(admin.queryForList(
                        "SELECT version FROM daruma.flyway_schema_history WHERE success ORDER BY installed_rank",
                        String.class))
                .containsExactly("1", "2", "3", "4", "5");
        assertThat(admin.queryForObject(
                        "SELECT count(*) FROM public.flyway_schema_history WHERE script LIKE '%daruma%'",
                        Integer.class))
                .isZero();
    }

    @Test
    void findracoKeepsItsJpaTransactionManagerBesideDarumasOwn() {
        assertThat(context.getBean("transactionManager")).isInstanceOf(JpaTransactionManager.class);
        assertThat(context.getBean(PlatformTransactionManager.class)).isInstanceOf(JpaTransactionManager.class);
        assertThat(context.getBeanNamesForType(PlatformTransactionManager.class))
                .containsExactlyInAnyOrder("transactionManager", "darumaTransactionManager");
    }
}
