package ru.lukesv.shared.starters.security.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Конфигурация сервера ресурсов OAuth2.
 */
@Configuration(proxyBeanMethods = false)
class OAuthResourceServerConfig {
    //region Constants

    /**
     * Ответ 401 для случая неуспешной аутентификации.
     */
    private static final AuthenticationEntryPoint UNAUTHORIZED_AUTHENTICATION_ENTRY_POINT =
        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

    //endregion
    //region Configs

    /**
     * Цепочка фильтров безопасности для http запросов.
     *
     * @param httpSecurity Конфигуратор фильтров безопасности.
     *
     * @return Цепочка фильтров безопасности для http запросов.
     */
    @Bean
    @Order(Integer.MAX_VALUE - 1)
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
            .oauth2ResourceServer((OAuth2ResourceServerConfigurer<HttpSecurity> configurer) ->
                configurer
                    .jwt(Customizer.withDefaults())
                    .authenticationEntryPoint(UNAUTHORIZED_AUTHENTICATION_ENTRY_POINT)
            )
            .requestCache(AbstractHttpConfigurer::disable)
            .anonymous(AbstractHttpConfigurer::disable)
            .sessionManagement(AbstractHttpConfigurer::disable)
            .exceptionHandling((ExceptionHandlingConfigurer<HttpSecurity> configurer) ->
                configurer
                    .authenticationEntryPoint(UNAUTHORIZED_AUTHENTICATION_ENTRY_POINT)
            )
            .authorizeHttpRequests(
                (AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry configurer) ->
                    configurer
                        .anyRequest()
                        .authenticated()
            )
            .build();
    }

    //endregion
}
