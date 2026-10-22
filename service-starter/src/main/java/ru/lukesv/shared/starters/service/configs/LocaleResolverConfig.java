package ru.lukesv.shared.starters.service.configs;

import java.util.List;
import java.util.Locale;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/** Конфигурация локалей. */
@AutoConfiguration(before = WebMvcAutoConfiguration.class)
class LocaleResolverConfig {
  // region Configs

  /**
   * Настраивает локали.
   *
   * @return Настройщик локалей.
   */
  @Bean
  @ConditionalOnMissingBean
  LocaleResolver localeResolver() {
    AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
    resolver.setDefaultLocale(Locale.forLanguageTag("ru"));
    resolver.setSupportedLocales(List.of(Locale.forLanguageTag("ru"), Locale.forLanguageTag("en")));
    return resolver;
  }

  // endregion
}
