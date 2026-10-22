package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.method.ControllerAdviceBean;

class ExceptionHandlerConfigTest {
  // region Tests
  // region customizedResponseEntityExceptionHandler(MessageSource)

  @Test
  @DisplayName("Перехватчик исключений регистрируется как controller advice")
  void customizedResponseEntityExceptionHandler_contextStarts_isControllerAdvice() {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(ExceptionHandlerConfig.class))
        .run(
            context -> {
              assertThat(context).hasSingleBean(CustomizedResponseEntityExceptionHandler.class);
              assertThat(ControllerAdviceBean.findAnnotatedBeans(context))
                  .extracting(ControllerAdviceBean::getBeanType)
                  .containsExactly(CustomizedResponseEntityExceptionHandler.class);
            });
  }

  // endregion
  // endregion
}
