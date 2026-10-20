package ru.lukesv.shared.starters.oauthresourceserver.configs;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

/** Конфигурация сервера ресурсов OAuth. */
@AutoConfiguration(
    after = OAuth2ResourceServerAutoConfiguration.class,
    before = {
      ManagementWebSecurityAutoConfiguration.class,
      OAuth2ResourceServerWebSecurityAutoConfiguration.class,
      ServletWebSecurityAutoConfiguration.class
    })
class OAuthResourceServerConfig {
  // region Constants

  /** Ответ для случая неуспешной аутентификации по bearer токену. */
  private static final AuthenticationEntryPoint BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT =
      new BearerTokenAuthenticationEntryPoint();

  /** Имя бина цепочки фильтров безопасности для API запросов. */
  private static final String API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME =
      "apiRequestsSecurityFilterChain";

  /** Имя бина цепочки фильтров безопасности для остальных запросов. */
  private static final String ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME =
      "anyRequestsSecurityFilterChain";

  // endregion
  // region Private static

  /**
   * Применяет общие настройки stateless цепочек для bearer токенов.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Настроенный конфигуратор фильтров безопасности.
   */
  private static HttpSecurity configureStateless(HttpSecurity httpSecurity) {
    return httpSecurity
        .securityContext(AbstractHttpConfigurer::disable)
        .servletApi(AbstractHttpConfigurer::disable)
        .cors(AbstractHttpConfigurer::disable)
        .csrf(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .requestCache(AbstractHttpConfigurer::disable)
        .anonymous(AbstractHttpConfigurer::disable)
        .sessionManagement(AbstractHttpConfigurer::disable)
        .exceptionHandling(
            configurer ->
                configurer.authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT));
  }

  // endregion
  // region Configs

  /**
   * Настраивает цепочку фильтров безопасности для API запросов.
   *
   * <p>Хранение security context отключено, поэтому асинхронные типы ответа не поддерживаются.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Настроенная цепочка фильтров безопасности для API запросов.
   */
  @Bean(API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME)
  @ConditionalOnMissingBean(name = API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME)
  @Order(Ordered.LOWEST_PRECEDENCE - 100)
  SecurityFilterChain apiRequestsSecurityFilterChain(HttpSecurity httpSecurity) {
    return configureStateless(httpSecurity)
        .securityMatcher("/api/**")
        .oauth2ResourceServer(
            configurer ->
                configurer
                    .jwt(Customizer.withDefaults())
                    .authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT))
        .authorizeHttpRequests(configurer -> configurer.anyRequest().authenticated())
        .build();
  }

  /**
   * Настраивает цепочку фильтров безопасности для остальных запросов.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Настроенная цепочка фильтров безопасности для остальных запросов.
   */
  @Bean(ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME)
  @ConditionalOnMissingBean(name = ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME)
  @Order(Ordered.LOWEST_PRECEDENCE)
  SecurityFilterChain anyRequestsSecurityFilterChain(HttpSecurity httpSecurity) {
    return configureStateless(httpSecurity)
        .oauth2ResourceServer(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            configurer ->
                configurer
                    .dispatcherTypeMatchers(DispatcherType.ERROR)
                    .permitAll()
                    .anyRequest()
                    .denyAll())
        .build();
  }

  // endregion
}
