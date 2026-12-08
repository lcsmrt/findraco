package com.lcs.daruma.shared.config;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

/**
 * Daruma's own DataSource, transaction manager and {@link JdbcClient}. None is a default candidate, so findraco's
 * auto-configured DataSource, JPA transaction manager and Flyway stay what every unqualified injection resolves to.
 */
@Configuration(proxyBeanMethods = false)
public class DarumaPersistenceConfig {

    static final String SCHEMA = "daruma";

    @Bean(defaultCandidate = false)
    @Qualifier("daruma")
    public HikariDataSource darumaDataSource(JdbcConnectionDetails details, DarumaDataSourceProperties properties) {
        // Setters, not the HikariConfig constructor: the pool connects on first use, after the role exists.
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(details.getJdbcUrl());
        dataSource.setUsername(properties.username());
        dataSource.setPassword(properties.password());
        dataSource.setPoolName("daruma");
        dataSource.setMaximumPoolSize(properties.poolMaxSize());
        dataSource.addDataSourceProperty("currentSchema", SCHEMA);
        return dataSource;
    }

    @Bean(defaultCandidate = false)
    @Qualifier("daruma")
    public DataSourceTransactionManager darumaTransactionManager(@Qualifier("daruma") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(defaultCandidate = false)
    @Qualifier("daruma")
    public JdbcClient darumaJdbc(@Qualifier("daruma") DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }
}
