package ru.lukesv.shared.starters.postgres.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import ru.lukesv.shared.starters.postgres.annotations.Postgres;

import javax.sql.DataSource;

/**
 * Конфигурация транзакций для работы с postgres.
 */
@Configuration(proxyBeanMethods = false)
@EnableTransactionManagement
class PostgresTransactionConfig {

    /**
     * Менеджер транзакций postgres.
     *
     * @param dataSource Источник данных postgres.
     *
     * @return Менеджер транзакций postgres.
     */
    @Bean("postgresTransactionManager")
    PlatformTransactionManager postgresTransactionManager(@Postgres DataSource dataSource) {

        return new DataSourceTransactionManager(dataSource);
    }
}
