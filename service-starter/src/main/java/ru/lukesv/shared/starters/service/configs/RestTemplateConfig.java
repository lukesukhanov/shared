package ru.lukesv.shared.starters.service.configs;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.boot.restclient.autoconfigure.RestTemplateAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/** Конфигурация http клиента для вызовов внешних сервисов. */
@AutoConfiguration(after = RestTemplateAutoConfiguration.class)
class RestTemplateConfig {
  // region Configs

  /**
   * Настраивает http клиент. Создаётся, только если Spring Boot настроил {@link
   * RestTemplateBuilder}, например не создаётся в реактивном приложении.
   *
   * @param restTemplateBuilder Настройщик http клиента.
   * @return Http клиент.
   */
  @Bean
  @ConditionalOnBean(RestTemplateBuilder.class)
  @ConditionalOnMissingBean
  RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
    return restTemplateBuilder.build();
  }

  // endregion
}
