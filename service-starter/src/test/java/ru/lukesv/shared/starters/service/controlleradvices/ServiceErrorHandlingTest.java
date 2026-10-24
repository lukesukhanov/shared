package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.errorCode;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.perform;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.performAndReadBody;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.readBody;

import java.io.IOException;
import java.io.Serial;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.UnknownMessageError;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import tools.jackson.databind.JsonNode;

/** Обработка сервисных, непредвиденных и передаваемых дальше исключений. */
@ExtendWith(OutputCaptureExtension.class)
class ServiceErrorHandlingTest {
  // region Constants

  private static final String INTERNAL_ERROR_LOG =
      "Http request handling failed with unexpected exception";

  // endregion
  // region Fields

  private final MockMvc mockMvc = ExceptionHandlerTestSupport.createMockMvc(new TestController());

  // endregion
  // region Test sources

  static class TestAuthenticationException extends AuthenticationException {
    @Serial private static final long serialVersionUID = 1L;

    TestAuthenticationException() {
      super("Bad credentials");
    }
  }

  @RestController
  static class TestController {
    @GetMapping("/service-error/{code}")
    void serviceError(@PathVariable("code") int code) {
      throw new ServiceException(HttpStatusCode.valueOf(code), UnknownMessageError.INSTANCE);
    }

    @GetMapping("/outdated")
    void outdated() {
      throw new OutdatedDataVersionException();
    }

    @GetMapping("/unexpected")
    void unexpected() {
      throw new IllegalStateException("Secret details");
    }

    @GetMapping("/access-denied")
    void accessDenied() {
      throw new AccessDeniedException("Access denied");
    }

    @GetMapping("/authentication")
    void authentication() {
      throw new TestAuthenticationException();
    }

    @GetMapping("/disconnected")
    void disconnected() throws IOException {
      throw new IOException("Broken pipe");
    }
  }

  // endregion
  // region Tests
  // region handleServiceException(ServiceException, WebRequest)

  @Test
  @DisplayName("Сервисная ошибка без сообщения в бандле возвращает свой код и ключ вместо текста")
  void handleServiceException_messageIsMissing_returnsServiceError() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/service-error/422"), 422);

    assertThat(errorCode(body)).isEqualTo("999.0001");
    assertThat(body.path("errorMessage").asString()).isEqualTo("test.unknownMessage");
  }

  @Test
  @DisplayName("ServiceException с кодом внутренней ошибки логируется")
  void handleServiceException_statusIsServerError_logsError(CapturedOutput output)
      throws Exception {
    perform(mockMvc, get("/service-error/500"), 500);

    assertThat(output).contains(INTERNAL_ERROR_LOG);
  }

  @ParameterizedTest
  @ValueSource(ints = {400, 503})
  @DisplayName("ServiceException с кодом ошибки клиента или недоступности сервиса не логируется")
  void handleServiceException_statusIsNotInternalError_doesNotLogError(
      int status, CapturedOutput output) throws Exception {
    perform(mockMvc, get("/service-error/" + status), status);

    assertThat(output).doesNotContain(INTERNAL_ERROR_LOG);
  }

  @ParameterizedTest
  @ValueSource(strings = {"text/csv", "not a media type"})
  @DisplayName("Если клиент не принимает JSON, ошибка возвращается со своим статусом без тела")
  void handleServiceException_acceptIsNotJson_returnsStatusWithoutBody(String accept)
      throws Exception {
    MockHttpServletResponse response =
        perform(mockMvc, get("/service-error/422").header(HttpHeaders.ACCEPT, accept), 422);

    assertThat(response.getContentAsString()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"application/json", "*/*", "text/html, */*;q=0.8"})
  @DisplayName("Если клиент принимает JSON, ошибка возвращается с телом")
  void handleServiceException_acceptAllowsJson_returnsBody(String accept) throws Exception {
    JsonNode body =
        performAndReadBody(
            mockMvc, get("/service-error/422").header(HttpHeaders.ACCEPT, accept), 422);

    assertThat(errorCode(body)).isEqualTo("999.0001");
  }

  // endregion
  // region handleOutdatedDataVersionException(OutdatedDataVersionException, WebRequest)

  @Test
  @DisplayName("Устаревшая версия данных возвращает 409 и код устаревшей версии")
  void handleOutdatedDataVersionException_versionIsOutdated_returnsConflict() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/outdated"), 409);

    assertThat(errorCode(body)).isEqualTo("001.0002");
  }

  // endregion
  // region handleUnexpectedException(Exception, WebRequest)

  @Test
  @DisplayName("Непредвиденное исключение возвращает внутреннюю ошибку без деталей исключения")
  void handleUnexpectedException_exceptionIsUnexpected_returnsInternalError() throws Exception {
    MockHttpServletResponse response = perform(mockMvc, get("/unexpected"), 500);

    assertThat(errorCode(readBody(response))).isEqualTo("001.0001");
    assertThat(response.getContentAsString()).doesNotContain("Secret details");
  }

  @ParameterizedTest
  @ValueSource(strings = {"/access-denied", "/authentication"})
  @DisplayName("Исключения Spring Security и их наследники передаются дальше без обработки")
  void handleUnexpectedException_exceptionIsSecurity_rethrows(String path) {
    assertThatThrownBy(() -> mockMvc.perform(get(path)))
        .rootCause()
        .isInstanceOfAny(AccessDeniedException.class, AuthenticationException.class);
  }

  @Test
  @DisplayName("Отключение клиента не логируется как ошибка и не формирует тело ответа")
  void handleUnexpectedException_clientDisconnected_returnsEmptyResponse() throws Exception {
    MockHttpServletResponse response = perform(mockMvc, get("/disconnected"), 200);

    assertThat(response.getContentAsString()).isEmpty();
  }

  // endregion
  // endregion
}
