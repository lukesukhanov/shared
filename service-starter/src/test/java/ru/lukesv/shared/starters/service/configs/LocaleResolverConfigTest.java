package ru.lukesv.shared.starters.service.configs;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

class LocaleResolverConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(LocaleResolverConfig.class));

  // endregion
  // region Test sources

  private static Locale resolveLocale(LocaleResolver resolver, @Nullable String acceptLanguage) {
    MockHttpServletRequest request = new MockHttpServletRequest();

    if (acceptLanguage != null) {
      request.addHeader(HttpHeaders.ACCEPT_LANGUAGE, acceptLanguage);
    }

    return resolver.resolveLocale(request);
  }

  // endregion
  // region Tests
  // region localeResolver()

  @ParameterizedTest
  @CsvSource({"ru, ru", "en, en", "en-US, en", "'en-US,ru;q=0.5', en", "de, ru"})
  @DisplayName("Локаль запроса выбирается из поддерживаемых ru и en, иначе используется ru")
  void localeResolver_acceptLanguageIsSet_resolvesSupportedLocale(
      String acceptLanguage, String expectedLanguage) {
    contextRunner.run(
        context ->
            assertThat(
                    resolveLocale(context.getBean(LocaleResolver.class), acceptLanguage)
                        .getLanguage())
                .isEqualTo(expectedLanguage));
  }

  @Test
  @DisplayName("Без заголовка Accept-Language используется локаль ru")
  void localeResolver_acceptLanguageIsMissing_resolvesRu() {
    contextRunner.run(
        context ->
            assertThat(resolveLocale(context.getBean(LocaleResolver.class), null).getLanguage())
                .isEqualTo("ru"));
  }

  @Test
  @DisplayName("Если в контексте уже есть LocaleResolver, автоконфигурация свой не создаёт")
  void localeResolver_userBeanExists_backsOff() {
    contextRunner
        .withBean(LocaleResolver.class, () -> new FixedLocaleResolver(Locale.GERMAN))
        .run(
            context -> {
              assertThat(context).hasSingleBean(LocaleResolver.class);
              assertThat(context.getBean(LocaleResolver.class))
                  .isInstanceOf(FixedLocaleResolver.class);
            });
  }

  // endregion
  // endregion
}
