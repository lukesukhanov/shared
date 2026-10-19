package ru.lukesv.shared.starters.security.configs;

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
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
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

  // endregion
  // region Configs

  /**
   * Конфигурация цепочки фильтров безопасности для http запросов.
   *
   * <p>Хранение security context отключено, поэтому асинхронные типы ответа не поддерживаются.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Цепочка фильтров безопасности для http запросов.
   */
  @Bean
  @ConditionalOnMissingBean(name = "apiRequestsSecurityFilterChain")
  @Order(Ordered.LOWEST_PRECEDENCE - 100)
  SecurityFilterChain apiRequestsSecurityFilterChain(HttpSecurity httpSecurity) {
    return httpSecurity
        .securityMatcher("/api/**")
        .securityContext(AbstractHttpConfigurer::disable)
        .servletApi(AbstractHttpConfigurer::disable)
        .headers(Customizer.withDefaults())
        .cors(AbstractHttpConfigurer::disable)
        .csrf(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .oauth2ResourceServer(
            (OAuth2ResourceServerConfigurer<HttpSecurity> configurer) ->
                configurer
                    .jwt(Customizer.withDefaults())
                    .authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT))
        .requestCache(AbstractHttpConfigurer::disable)
        .anonymous(AbstractHttpConfigurer::disable)
        .sessionManagement(AbstractHttpConfigurer::disable)
        .exceptionHandling(
            (ExceptionHandlingConfigurer<HttpSecurity> configurer) ->
                configurer.authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT))
        .authorizeHttpRequests(
            (AuthorizeHttpRequestsConfigurer<HttpSecurity>
                        .AuthorizationManagerRequestMatcherRegistry
                    configurer) -> configurer.anyRequest().authenticated())
        .build();
  }

  /**
   * Конфигурация цепочки фильтров безопасности для запросов с ошибкой.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Цепочка фильтров безопасности для http запросов.
   */
  @Bean
  @ConditionalOnMissingBean(name = "errorRequestsSecurityFilterChain")
  @Order(Ordered.LOWEST_PRECEDENCE - 50)
  SecurityFilterChain errorRequestsSecurityFilterChain(HttpSecurity httpSecurity) {
    return httpSecurity
        .securityContext(AbstractHttpConfigurer::disable)
        .servletApi(AbstractHttpConfigurer::disable)
        .headers(Customizer.withDefaults())
        .cors(AbstractHttpConfigurer::disable)
        .csrf(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .oauth2ResourceServer(AbstractHttpConfigurer::disable)
        .requestCache(AbstractHttpConfigurer::disable)
        .anonymous(AbstractHttpConfigurer::disable)
        .sessionManagement(AbstractHttpConfigurer::disable)
        .exceptionHandling(
            (ExceptionHandlingConfigurer<HttpSecurity> configurer) ->
                configurer.authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT))
        .authorizeHttpRequests(
            (AuthorizeHttpRequestsConfigurer<HttpSecurity>
                        .AuthorizationManagerRequestMatcherRegistry
                    configurer) ->
                configurer.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll())
        .build();
  }

  /**
   * Конфигурация цепочки фильтров безопасности для остальных запросов.
   *
   * @param httpSecurity Конфигуратор фильтров безопасности.
   * @return Цепочка фильтров безопасности для http запросов.
   */
  @Bean
  @ConditionalOnMissingBean(name = "anyRequestsSecurityFilterChain")
  @Order
  SecurityFilterChain anyRequestsSecurityFilterChain(HttpSecurity httpSecurity) {
    return httpSecurity
        .securityContext(AbstractHttpConfigurer::disable)
        .servletApi(AbstractHttpConfigurer::disable)
        .headers(Customizer.withDefaults())
        .cors(AbstractHttpConfigurer::disable)
        .csrf(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .oauth2ResourceServer(AbstractHttpConfigurer::disable)
        .requestCache(AbstractHttpConfigurer::disable)
        .anonymous(AbstractHttpConfigurer::disable)
        .sessionManagement(AbstractHttpConfigurer::disable)
        .exceptionHandling(
            (ExceptionHandlingConfigurer<HttpSecurity> configurer) ->
                configurer.authenticationEntryPoint(BEARER_TOKEN_AUTHENTICATION_ENTRY_POINT))
        .authorizeHttpRequests(
            (AuthorizeHttpRequestsConfigurer<HttpSecurity>
                        .AuthorizationManagerRequestMatcherRegistry
                    configurer) ->
                configurer
                    .dispatcherTypeMatchers(DispatcherType.ERROR)
                    .permitAll()
                    .anyRequest()
                    .denyAll())
        .build();
  }

  // endregion
}
