package ru.lukesv.shared.starters.web.configs;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Конфигурация http клиента для вызовов внешних сервисов.
 */
@Configuration(proxyBeanMethods = false)
class RestTemplateConfig {
    //region Beans

    /**
     * Http клиент.
     *
     * @return Http клиент.
     */
    @Bean
    RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {

        return restTemplateBuilder.build();
    }

    //endregion
}
