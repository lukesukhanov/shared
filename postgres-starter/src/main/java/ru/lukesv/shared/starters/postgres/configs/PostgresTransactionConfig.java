package ru.lukesv.shared.starters.postgres.configs;

import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import ru.lukesv.shared.starters.postgres.annotations.Postgres;

/** Конфигурация транзакций postgres. */
@AutoConfiguration(before = DataSourceAutoConfiguration.class)
@EnableTransactionManagement
class PostgresTransactionConfig {

  /**
   * Настраивает менеджер транзакций postgres.
   *
   * @param dataSource Источник данных postgres.
   * @return Настроенный менеджер транзакций postgres.
   */
  @Bean("postgresTransactionManager")
  PlatformTransactionManager postgresTransactionManager(@Postgres DataSource dataSource) {
    return new DataSourceTransactionManager(dataSource);
  }
}
