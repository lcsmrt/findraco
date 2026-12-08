package com.lcs.daruma.shared.config;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Runs Daruma's migrations on its own DataSource, with a history table inside schema {@code daruma}. It is
 * deliberately not a {@link Flyway} bean, so Spring Boot's auto-configured Flyway for findraco does not see it. A
 * repository that depends on this bean cannot run a query before the schema exists.
 */
@Component
public class DarumaMigrations implements InitializingBean {

    private final DataSource dataSource;

    public DarumaMigrations(@Qualifier("daruma") DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void afterPropertiesSet() {
        Flyway.configure()
                .dataSource(dataSource)
                .schemas(DarumaPersistenceConfig.SCHEMA)
                .defaultSchema(DarumaPersistenceConfig.SCHEMA)
                .createSchemas(false)
                .locations("classpath:db/daruma")
                .load()
                .migrate();
    }
}
