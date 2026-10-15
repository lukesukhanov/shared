package ru.lukesv.shared.starters.postgres.configs;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.lukesv.shared.starters.postgres.annotations.Postgres;

import javax.sql.DataSource;

/**
 * Конфигурация источника данных для работы с postgres.
 */
@Configuration(proxyBeanMethods = false)
class PostgresDataSourceConfig {

    /**
     * Настройки hikari.
     *
     * @return Настройки hikari.
     */
    @Bean
    @ConfigurationProperties("ru.lukesv.shared.postgres")
    @Postgres
    HikariConfig postgresHikariProperties() {

        HikariConfig hikariProperties = new HikariConfig();
        hikariProperties.setDriverClassName("org.postgresql.Driver");

        return hikariProperties;
    }

    /**
     * Источник данных postgres.
     *
     * @param hikariProperties Настройки hikari.
     *
     * @return Источник данных postgres.
     */
    @Bean
    @Postgres
    DataSource postgresDataSource(@Postgres HikariConfig hikariProperties) {

        return new HikariDataSource(hikariProperties);
    }

    /**
     * Клиент JDBC postgres.
     *
     * @param dataSource Источник данных postgres.
     *
     * @return Клиент JDBC postgres.
     */
    @Bean
    @Postgres
    JdbcClient postgresJdbcClient(@Postgres DataSource dataSource) {

        return JdbcClient.create(dataSource);
    }
}
