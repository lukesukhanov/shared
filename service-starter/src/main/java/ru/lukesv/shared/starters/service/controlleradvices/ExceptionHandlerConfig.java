package ru.lukesv.shared.starters.service.controlleradvices;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;

/** Конфигурация перехватчика исключений, вылетающих в методах контроллеров. */
@AutoConfiguration
class ExceptionHandlerConfig {
  // region Configs

  /**
   * Настраивает перехватчик исключений.
   *
   * @param messageSource Провайдер сообщений.
   * @return Перехватчик исключений.
   */
  @Bean
  CustomizedResponseEntityExceptionHandler customizedResponseEntityExceptionHandler(
      MessageSource messageSource) {
    return new CustomizedResponseEntityExceptionHandler(messageSource);
  }

  // endregion
}
