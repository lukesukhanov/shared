package ru.lukesv.shared.starters.service.configs;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Конфигурация локалей.
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigureBefore(WebMvcAutoConfiguration.class)
class LocaleResolverConfig {

    /**
     * Настройки локалей.
     *
     * @return Настройки локалей.
     */
    @Bean
    LocaleResolver localeResolver() {

        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(Locale.forLanguageTag("ru"));
        resolver.setSupportedLocales(
            List.of(
                Locale.forLanguageTag("ru"),
                Locale.forLanguageTag("en")
            )
        );

        return resolver;
    }
}
