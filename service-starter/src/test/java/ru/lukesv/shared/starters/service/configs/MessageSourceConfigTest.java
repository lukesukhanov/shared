package ru.lukesv.shared.starters.service.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.support.StaticMessageSource;

class MessageSourceConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  MessageSourceConfig.class, MessageSourceAutoConfiguration.class));

  // endregion
  // region Tests
  // region messageSource()

  @Test
  @DisplayName("Сообщения стартера доступны на русском и английском")
  void messageSource_sharedMessageIsRequested_resolvesForLocale() {
    contextRunner.run(
        context -> {
          MessageSource messageSource = context.getBean(MessageSource.class);

          assertThat(
                  messageSource.getMessage(
                      "http.request.outdatedDataVersion", null, Locale.forLanguageTag("ru")))
              .isEqualTo("Версия данных устарела");
          assertThat(
                  messageSource.getMessage(
                      "http.request.outdatedDataVersion", null, Locale.forLanguageTag("en")))
              .isEqualTo("Outdated data version");
        });
  }

  @Test
  @DisplayName("Для неподдерживаемой локали используется русский текст")
  void messageSource_localeIsUnsupported_fallsBackToRu() {
    contextRunner.run(
        context ->
            assertThat(
                    context
                        .getBean(MessageSource.class)
                        .getMessage("http.request.outdatedDataVersion", null, Locale.GERMAN))
                .isEqualTo("Версия данных устарела"));
  }

  @Test
  @DisplayName("Сообщения сервиса из messages/messages доступны вместе с сообщениями стартера")
  void messageSource_serviceMessageIsRequested_resolvesFromServiceBundle() {
    contextRunner.run(
        context ->
            assertThat(
                    context
                        .getBean(MessageSource.class)
                        .getMessage("test.serviceMessage", null, Locale.forLanguageTag("ru")))
                .isEqualTo("Сообщение сервиса"));
  }

  @Test
  @DisplayName("Для отсутствующего ключа выбрасывается исключение, а не возвращается ключ")
  void messageSource_keyIsMissing_throwsNoSuchMessage() {
    contextRunner.run(
        context ->
            assertThatThrownBy(
                    () ->
                        context
                            .getBean(MessageSource.class)
                            .getMessage("test.missing", null, Locale.forLanguageTag("ru")))
                .isInstanceOf(NoSuchMessageException.class));
  }

  @Test
  @DisplayName("Если в контексте уже есть MessageSource, автоконфигурация свой не создаёт")
  void messageSource_userBeanExists_backsOff() {
    contextRunner
        .withBean("messageSource", MessageSource.class, StaticMessageSource::new)
        .run(
            context -> {
              assertThat(context).hasSingleBean(MessageSource.class);
              assertThat(context.getBean(MessageSource.class))
                  .isInstanceOf(StaticMessageSource.class);
            });
  }

  // endregion
  // endregion
}
