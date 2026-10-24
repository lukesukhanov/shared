package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.errorCode;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.perform;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.performAndReadBody;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.readBody;

import java.io.Serial;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

/** Обработка ошибок, для которых сервисная ошибка выбирается по коду ответа. */
class HttpErrorHandlingTest {
  // region Fields

  private final MockMvc mockMvc = ExceptionHandlerTestSupport.createMockMvc(new TestController());

  // endregion
  // region Test sources

  @ResponseStatus(HttpStatus.GONE)
  static class GoneException extends RuntimeException {
    @Serial private static final long serialVersionUID = 1L;
  }

  static class TooManyRequestsException extends RuntimeException implements ErrorResponse {
    @Serial private static final long serialVersionUID = 1L;

    @Override
    public HttpStatusCode getStatusCode() {
      return HttpStatus.TOO_MANY_REQUESTS;
    }

    @Override
    public HttpHeaders getHeaders() {
      HttpHeaders headers = new HttpHeaders();
      headers.set(HttpHeaders.RETRY_AFTER, "10");
      return headers;
    }

    @Override
    public ProblemDetail getBody() {
      return ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, "Secret detail");
    }
  }

  record JsonBody(String value) {}

  @RestController
  static class TestController {
    @GetMapping("/get-only")
    void getOnly() {}

    @PostMapping("/json-body")
    void jsonBody(@RequestBody JsonBody body) {}

    @GetMapping(value = "/json", produces = MediaType.APPLICATION_JSON_VALUE)
    String json() {
      return "{}";
    }

    @GetMapping("/too-large")
    void tooLarge() {
      throw new MaxUploadSizeExceededException(1024);
    }

    @GetMapping("/timeout")
    void timeout() {
      throw new AsyncRequestTimeoutException();
    }

    @GetMapping("/status/{code}")
    void status(@PathVariable("code") int code) {
      throw new ResponseStatusException(HttpStatusCode.valueOf(code), "Secret reason");
    }

    @GetMapping("/gone")
    void gone() {
      throw new GoneException();
    }

    @GetMapping("/error-response")
    void errorResponse() {
      throw new TooManyRequestsException();
    }
  }

  // endregion
  // region Tests
  // region handleHttpRequestMethodNotSupported(...)

  @Test
  @DisplayName("Неподдерживаемый HTTP метод возвращает свой код и заголовок Allow")
  void handleHttpRequestMethodNotSupported_methodIsWrong_returnsMethodNotSupported()
      throws Exception {
    MockHttpServletResponse response = perform(mockMvc, post("/get-only"), 405);

    assertThat(errorCode(readBody(response))).isEqualTo("001.0007");
    assertThat(response.getHeader(HttpHeaders.ALLOW)).contains("GET");
  }

  // endregion
  // region handleHttpMediaTypeNotSupported(...)

  @Test
  @DisplayName("Неподдерживаемый тип содержимого запроса возвращает свой код")
  void handleHttpMediaTypeNotSupported_contentTypeIsWrong_returnsMediaTypeNotSupported()
      throws Exception {
    JsonNode body =
        performAndReadBody(
            mockMvc, post("/json-body").contentType(MediaType.TEXT_PLAIN).content("text"), 415);

    assertThat(errorCode(body)).isEqualTo("001.0008");
  }

  // endregion
  // region handleHttpMediaTypeNotAcceptable(...)

  @Test
  @DisplayName("Если клиент не принимает JSON, возвращается 406 без тела")
  void handleHttpMediaTypeNotAcceptable_acceptIsNotJson_returnsNotAcceptable() throws Exception {
    MockHttpServletResponse response = perform(mockMvc, get("/json").accept("text/csv"), 406);

    assertThat(response.getContentAsString()).isEmpty();
  }

  // endregion
  // region handleNoHandlerFoundException(...)

  @Test
  @DisplayName("Запрос к несуществующему пути возвращает ошибку ненайденного ресурса")
  void handleNoHandlerFoundException_pathIsUnknown_returnsResourceNotFound() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/unknown"), 404);

    assertThat(errorCode(body)).isEqualTo("001.0010");
  }

  // endregion
  // region handleMaxUploadSizeExceededException(...)

  @Test
  @DisplayName("Превышение размера загрузки возвращает свой код")
  void handleMaxUploadSizeExceededException_uploadIsTooLarge_returnsPayloadTooLarge()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/too-large"), 413);

    assertThat(errorCode(body)).isEqualTo("001.0011");
  }

  // endregion
  // region handleAsyncRequestTimeoutException(...)

  @Test
  @DisplayName("Таймаут асинхронного запроса возвращает недоступность сервиса")
  void handleAsyncRequestTimeoutException_requestTimedOut_returnsServiceUnavailable()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/timeout"), 503);

    assertThat(errorCode(body)).isEqualTo("001.0012");
  }

  // endregion
  // region handleErrorResponseException(...)

  @ParameterizedTest
  @CsvSource({"404, 001.0010", "409, 001.0013", "502, 001.0001", "503, 001.0012"})
  @DisplayName("ResponseStatusException сохраняет код ответа и не раскрывает причину")
  void handleErrorResponseException_statusIsSet_returnsServiceErrorByStatus(
      int status, String expectedErrorCode) throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/status/" + status), status);

    assertThat(errorCode(body)).isEqualTo(expectedErrorCode);
    assertThat(body.toString()).doesNotContain("Secret reason");
  }

  // endregion
  // region handleUnexpectedException(Exception, WebRequest)

  @Test
  @DisplayName("Исключение с @ResponseStatus возвращает тело с ошибкой и статус из аннотации")
  void handleUnexpectedException_exceptionHasResponseStatus_returnsServiceErrorByStatus()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/gone"), 410);

    assertThat(errorCode(body)).isEqualTo("001.0013");
  }

  @Test
  @DisplayName("Реализация ErrorResponse возвращает свой статус и заголовки без деталей ошибки")
  void handleUnexpectedException_exceptionIsErrorResponse_usesItsStatusAndHeaders()
      throws Exception {
    MockHttpServletResponse response = perform(mockMvc, get("/error-response"), 429);

    assertThat(errorCode(readBody(response))).isEqualTo("001.0013");
    assertThat(response.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("10");
    assertThat(response.getContentAsString()).doesNotContain("Secret detail");
  }

  // endregion
  // endregion
}
