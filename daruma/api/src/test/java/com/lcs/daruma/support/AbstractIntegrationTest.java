package com.lcs.daruma.support;

import com.lcs.daruma.DarumaApplication;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = DarumaApplication.class, webEnvironment = WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
public abstract class AbstractIntegrationTest {

    /** Daruma's database is the container's, as role daruma; the account is the fake one, shared by the JVM. */
    @DynamicPropertySource
    static void databaseAndAccount(DynamicPropertyRegistry registry) {
        registry.add("app.daruma.datasource.url", TestcontainersConfig::jdbcUrl);
        registry.add("app.bff.account.issuer", DarumaTokens.ACCOUNT::issuer);
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void truncateAll() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        DisposableDatabaseGuard.requireDisposable(
                jdbcTemplate.execute((ConnectionCallback<String>) Connection::getCatalog));

        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_schema || '.' || table_name FROM information_schema.tables "
                        + "WHERE table_schema = 'daruma' AND table_type = 'BASE TABLE' "
                        + "AND table_name <> 'flyway_schema_history'",
                String.class);
        if (tables.isEmpty()) {
            return;
        }
        jdbcTemplate.execute("TRUNCATE TABLE " + String.join(", ", tables) + " RESTART IDENTITY CASCADE");
    }
}
