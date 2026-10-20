package ru.lukesv.shared.starters.postgres.configs;

import javax.sql.DataSource;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseProperties;
import org.springframework.context.annotation.Bean;
import ru.lukesv.shared.starters.postgres.annotations.Postgres;

/** Конфигурация liquibase для работы с postgres. */
@AutoConfiguration
class PostgresLiquibaseConfig {

  /**
   * Возвращает настройки liquibase.
   *
   * @return Настройки liquibase.
   */
  @Bean
  @Postgres
  @ConfigurationProperties(prefix = "ru.lukesv.shared.postgres.liquibase")
  LiquibaseProperties postgresLiquibaseProperties() {
    return new LiquibaseProperties();
  }

  /**
   * Настраивает сервис liquibase.
   *
   * @param dataSource Источник данных postgres.
   * @param liquibaseProperties Настройки liquibase.
   * @return Настроенный сервис liquibase.
   */
  @Bean
  SpringLiquibase postgresSpringLiquibase(
      @Postgres DataSource dataSource, @Postgres LiquibaseProperties liquibaseProperties) {
    SpringLiquibase springLiquibase = new SpringLiquibase();
    springLiquibase.setShouldRun(liquibaseProperties.isEnabled());
    springLiquibase.setDataSource(dataSource);
    springLiquibase.setLiquibaseSchema(liquibaseProperties.getLiquibaseSchema());
    springLiquibase.setDefaultSchema(liquibaseProperties.getDefaultSchema());
    springLiquibase.setChangeLog(liquibaseProperties.getChangeLog());
    return springLiquibase;
  }
}
