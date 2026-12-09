package com.lcs.findraco.support;

import com.lcs.bff.fake.FakeAccount;
import com.lcs.findraco.FindracoApplication;
import java.sql.Connection;
import java.time.LocalDate;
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

@SpringBootTest(classes = FindracoApplication.class, webEnvironment = WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, TestSessions.class, Fixtures.class})
public abstract class AbstractIntegrationTest {

    /** The account, faked at its HTTP boundary: one for the JVM, so every IT shares one application context. */
    protected static final FakeAccount ACCOUNT = new FakeAccount("findraco", "findraco-test-secret");

    @DynamicPropertySource
    static void account(DynamicPropertyRegistry registry) {
        registry.add("app.bff.account.issuer", ACCOUNT::issuer);
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected TestSessions testSessions;

    @Autowired
    protected Fixtures fixtures;

    protected LocalDate today() {
        return fixtures.today();
    }

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void truncateAll() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        DisposableDatabaseGuard.requireDisposable(
                jdbcTemplate.execute((ConnectionCallback<String>) Connection::getCatalog));

        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_schema || '.' || table_name FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' "
                        + "AND table_name <> 'flyway_schema_history'",
                String.class);
        if (tables.isEmpty()) {
            return;
        }
        jdbcTemplate.execute("TRUNCATE TABLE " + String.join(", ", tables) + " RESTART IDENTITY CASCADE");
    }
}
