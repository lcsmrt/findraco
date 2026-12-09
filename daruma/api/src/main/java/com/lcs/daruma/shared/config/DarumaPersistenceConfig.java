package com.lcs.daruma.shared.config;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

/**
 * Daruma's DataSource on its own database, its transaction manager and {@link JdbcClient}: the application's only
 * ones, so the web sessions (Spring Session JDBC) live in the same database and schema as the game.
 */
@Configuration(proxyBeanMethods = false)
public class DarumaPersistenceConfig {

    static final String SCHEMA = "daruma";

    @Bean
    @Qualifier("daruma")
    public HikariDataSource darumaDataSource(DarumaDataSourceProperties properties) {
        // Setters, not the HikariConfig constructor: the pool connects on first use, after the role exists.
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(properties.url());
        dataSource.setUsername(properties.username());
        dataSource.setPassword(properties.password());
        dataSource.setPoolName("daruma");
        dataSource.setMaximumPoolSize(properties.poolMaxSize());
        dataSource.addDataSourceProperty("currentSchema", SCHEMA);
        return dataSource;
    }

    @Bean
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
