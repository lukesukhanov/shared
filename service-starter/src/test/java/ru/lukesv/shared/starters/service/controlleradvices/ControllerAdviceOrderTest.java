package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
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

  private static CustomizedResponseEntityExceptionHandler createStarterAdvice() {
    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
    messageSource.setBasenames("shared_messages/messages");
    messageSource.setDefaultEncoding("UTF-8");
    return new CustomizedResponseEntityExceptionHandler(messageSource);
  }

  private static MockHttpServletResponse performServiceError(MockMvc mockMvc) throws Exception {
    return mockMvc.perform(get("/service-error")).andReturn().getResponse();
  }

  static class ServiceSpecificException extends RuntimeException {}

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
      return ResponseEntity.status(HttpStatus.I_AM_A_TEAPOT).body("service");
    }
  }

  @RestControllerAdvice
  @Order(Ordered.HIGHEST_PRECEDENCE)
  static class OrderedServiceAdvice {
    @ExceptionHandler(ServiceSpecificException.class)
    ResponseEntity<String> handle(ServiceSpecificException e) {
      return ResponseEntity.status(HttpStatus.I_AM_A_TEAPOT).body("service");
    }
  }

  // endregion
  // region Tests

  @Test
  @DisplayName(
      "Перехватчик сервиса, зарегистрированный раньше стартера, обрабатывает свои исключения")
  void exceptionHandling_serviceAdviceIsRegisteredFirst_usesServiceHandler() throws Exception {
    MockHttpServletResponse response =
        performServiceError(createMockMvc(new UnorderedServiceAdvice(), createStarterAdvice()));

    assertThat(response.getStatus()).isEqualTo(418);
    assertThat(response.getContentAsString()).isEqualTo("service");
  }

  @Test
  @DisplayName(
      "Перехватчик сервиса с явным @Order обрабатывает свои исключения при любой регистрации")
  void exceptionHandling_serviceAdviceHasHigherOrder_usesServiceHandler() throws Exception {
    MockHttpServletResponse response =
        performServiceError(createMockMvc(createStarterAdvice(), new OrderedServiceAdvice()));

    assertThat(response.getStatus()).isEqualTo(418);
    assertThat(response.getContentAsString()).isEqualTo("service");
  }

  @Test
  @DisplayName(
      "Перехватчик сервиса без @Order, зарегистрированный после стартера, не получает исключения")
  void exceptionHandling_unorderedServiceAdviceIsRegisteredLast_usesStarterHandler()
      throws Exception {
    MockHttpServletResponse response =
        performServiceError(createMockMvc(createStarterAdvice(), new UnorderedServiceAdvice()));

    assertThat(response.getStatus()).isEqualTo(500);
    assertThat(response.getContentAsString()).contains("001.0001");
  }

  // endregion
}
