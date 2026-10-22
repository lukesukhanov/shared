package ru.lukesv.shared.starters.service.validations;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/** Конфигурация сервисных валидаций. */
@AutoConfiguration
class ServiceValidationsConfig {
  // region Configs

  /**
   * Настраивает сервисные валидации.
   *
   * @return Сервисные валидации.
   */
  @Bean
  @ConditionalOnMissingBean
  ServiceValidations serviceValidations() {
    return new ServiceValidations();
  }

  // endregion
}
