package com.lcs.daruma.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

    static final String DATABASE_NAME = "daruma_test";

    // One container for the whole JVM, shared by every cached context. It is never stopped
    // explicitly: the Ryuk reaper removes it when the JVM exits.
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
                    DockerImageName.parse("postgres:16-alpine"))
            .withDatabaseName(DATABASE_NAME)
            .withInitScript("daruma/roles-test.sql");

    static {
        POSTGRES.start();
    }

    /** Where the application connects, as role daruma (the init script creates it and gives it the database). */
    static String jdbcUrl() {
        return POSTGRES.getJdbcUrl();
    }
}
