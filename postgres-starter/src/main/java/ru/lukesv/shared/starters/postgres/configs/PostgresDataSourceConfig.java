package ru.lukesv.shared.starters.postgres.configs;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.lukesv.shared.starters.postgres.annotations.Postgres;

/** Конфигурация источника данных postgres. */
@AutoConfiguration(before = DataSourceAutoConfiguration.class)
class PostgresDataSourceConfig {

  /**
   * Возвращает настройки hikari.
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
   * Настраивает источник данных postgres.
   *
   * @param hikariProperties Настройки hikari.
   * @return Настроенный источник данных postgres.
   */
  @Bean
  @Postgres
  DataSource postgresDataSource(@Postgres HikariConfig hikariProperties) {
    return new HikariDataSource(hikariProperties);
  }

  /**
   * Настраивает клиент JDBC postgres.
   *
   * @param dataSource Источник данных postgres.
   * @return Настроенный клиент JDBC postgres.
   */
  @Bean
  @Postgres
  JdbcClient postgresJdbcClient(@Postgres DataSource dataSource) {
    return JdbcClient.create(dataSource);
  }
}
