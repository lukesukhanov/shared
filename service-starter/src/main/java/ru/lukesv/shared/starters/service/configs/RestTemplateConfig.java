package ru.lukesv.shared.starters.service.configs;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/** Конфигурация http клиента для вызовов внешних сервисов. */
@AutoConfiguration
class RestTemplateConfig {
  // region Configs

  /**
   * Настраивает http клиент.
   *
   * @return Настраивает http клиент.
   */
  @Bean
  @ConditionalOnMissingBean
  RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
    return restTemplateBuilder.build();
  }

  // endregion
}
