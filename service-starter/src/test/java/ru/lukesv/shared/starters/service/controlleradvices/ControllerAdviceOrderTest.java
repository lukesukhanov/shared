package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.errorCode;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.perform;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.readBody;

import java.io.Serial;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Порядок перехватчика стартера относительно перехватчиков сервиса. Spring выбирает сначала
 * перехватчик по порядку и только потом обработчик внутри него, поэтому обработчик стартера для
 * {@link Exception} забирает исключение у перехватчиков, которые идут после него.
 */
class ControllerAdviceOrderTest {
  // region Test sources

  private static MockMvc createMockMvc(Object... controllerAdvices) {
    return MockMvcBuilders.standaloneSetup(new TestController())
        .setControllerAdvice(controllerAdvices)
        .build();
  }

  static class ServiceSpecificException extends RuntimeException {
    @Serial private static final long serialVersionUID = 1L;
  }

  @RestController
  static class TestController {
    @GetMapping("/service-error")
    void serviceError() {
      throw new ServiceSpecificException();
    }
  }

  @RestControllerAdvice
  static class UnorderedServiceAdvice {
    @ExceptionHandler(ServiceSpecificException.class)
    ResponseEntity<String> handle(ServiceSpecificException e) {
      return ResponseEntity.status(HttpStatus.GONE).body("service");
    }
  }

  @RestControllerAdvice
  @Order(Ordered.HIGHEST_PRECEDENCE)
  static class OrderedServiceAdvice {
    @ExceptionHandler(ServiceSpecificException.class)
    ResponseEntity<String> handle(ServiceSpecificException e) {
      return ResponseEntity.status(HttpStatus.GONE).body("service");
    }
  }

  // endregion
  // region Tests
  // region handleUnexpectedException(Exception, WebRequest)

  @Test
  @DisplayName(
      "Перехватчик сервиса, зарегистрированный раньше стартера, обрабатывает свои исключения")
  void handleUnexpectedException_serviceAdviceIsRegisteredFirst_isNotCalled() throws Exception {
    MockMvc mockMvc =
        createMockMvc(
            new UnorderedServiceAdvice(), ExceptionHandlerTestSupport.createStarterAdvice());

    MockHttpServletResponse response = perform(mockMvc, get("/service-error"), 410);

    assertThat(response.getContentAsString()).isEqualTo("service");
  }

  @Test
  @DisplayName(
      "Перехватчик сервиса с явным @Order обрабатывает свои исключения при любой регистрации")
  void handleUnexpectedException_serviceAdviceHasHigherOrder_isNotCalled() throws Exception {
    MockMvc mockMvc =
        createMockMvc(
            ExceptionHandlerTestSupport.createStarterAdvice(), new OrderedServiceAdvice());

    MockHttpServletResponse response = perform(mockMvc, get("/service-error"), 410);

    assertThat(response.getContentAsString()).isEqualTo("service");
  }

  @Test
  @DisplayName(
      "Перехватчик сервиса без @Order, зарегистрированный после стартера, не получает исключения")
  void handleUnexpectedException_unorderedServiceAdviceIsRegisteredLast_returnsInternalError()
      throws Exception {
    MockMvc mockMvc =
        createMockMvc(
            ExceptionHandlerTestSupport.createStarterAdvice(), new UnorderedServiceAdvice());

    MockHttpServletResponse response = perform(mockMvc, get("/service-error"), 500);

    assertThat(errorCode(readBody(response))).isEqualTo("001.0001");
  }

  // endregion
  // endregion
}
