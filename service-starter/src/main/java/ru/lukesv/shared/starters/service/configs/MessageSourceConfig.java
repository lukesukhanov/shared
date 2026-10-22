package ru.lukesv.shared.starters.service.configs;

import java.util.Locale;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ResourceBundleMessageSource;

/** Конфигурация провайдера сообщений. */
@AutoConfiguration(before = MessageSourceAutoConfiguration.class)
class MessageSourceConfig {
  // region Configs

  /**
   * Настраивает провайдер сообщений.
   *
   * @return Настроенный провайдер сообщений.
   */
  @Bean
  @ConditionalOnMissingBean
  MessageSource messageSource() {
    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
    messageSource.setBasenames("shared_messages/messages", "messages/messages");
    messageSource.setDefaultEncoding("UTF-8");
    messageSource.setDefaultLocale(Locale.forLanguageTag("ru"));
    return messageSource;
  }

  // endregion
}
