package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Payload;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraintvalidation.SupportedValidationTarget;
import jakarta.validation.constraintvalidation.ValidationTarget;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.codes.ServiceError;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(OutputCaptureExtension.class)
class CustomizedResponseEntityExceptionHandlerTest {
  // region Constants

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  // endregion
  // region Fields

  private final MockMvc mockMvc = createMockMvc();

  private final JsonMapper jsonMapper = JsonMapper.builder().build();

  // endregion
  // region Test sources

  private static MockMvc createMockMvc() {
    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
    messageSource.setBasenames("shared_messages/messages");
    messageSource.setDefaultEncoding("UTF-8");

    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();

    return MockMvcBuilders.standaloneSetup(new TestController())
        .setControllerAdvice(new CustomizedResponseEntityExceptionHandler(messageSource))
        .setValidator(validator)
        .build();
  }

  private MockHttpServletResponse perform(RequestBuilder request, int expectedStatus)
      throws Exception {
    MockHttpServletResponse response = mockMvc.perform(request).andReturn().getResponse();
    assertThat(response.getStatus()).isEqualTo(expectedStatus);
    return response;
  }

  private JsonNode performAndReadBody(RequestBuilder request, int expectedStatus) throws Exception {
    return jsonMapper.readTree(perform(request, expectedStatus).getContentAsString());
  }

  record TestBody(@NotBlank String name) {}

  @RestController
  static class TestController {
    @PostMapping("/body")
    void body(@RequestBody @Valid TestBody body) {}

    @GetMapping("/type")
    void type(@RequestParam("count") int count) {}

    @GetMapping("/constraint")
    void constraint(@RequestParam("size") @Min(1) int size) {}

    @GetMapping("/header")
    void header(@RequestHeader("X-Request-Id") String requestId) {}

    @PostMapping("/part")
    void part(@RequestPart("file") MultipartFile file) {}

    @GetMapping("/broken")
    void broken(@PathVariable("id") String id) {}

    @GetMapping("/unknown-message")
    void unknownMessage() {
      throw new ServiceException(HttpStatus.UNPROCESSABLE_CONTENT, UnknownMessageError.INSTANCE);
    }

    @GetMapping("/violation/param")
    void violationParam() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "create", " ");
    }

    @GetMapping("/violation/nested")
    void violationNested() throws NoSuchMethodException {
      throwParameterViolations(
          new ValidatedController(),
          "update",
          new Order(List.of(new Item(" ")), List.of("ok", " ")));
    }

    @GetMapping("/violation/service")
    void violationService() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedService(), "create", " ");
    }

    @GetMapping("/violation/return-value")
    void violationReturnValue() throws NoSuchMethodException {
      ValidatedController controller = new ValidatedController();
      Method method = ValidatedController.class.getDeclaredMethod("get");
      throw new ConstraintViolationException(
          VALIDATOR.forExecutables().validateReturnValue(controller, method, " "));
    }

    @GetMapping("/violation/empty")
    void violationEmpty() {
      throw new ConstraintViolationException(
          "ValidatedService.create.name: must not be blank", null);
    }

    @GetMapping("/violation/pair")
    void violationPair() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "pair", new Pair("a", "a"));
    }

    @GetMapping("/violation/range")
    void violationRange() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "range", 5, 1);
    }

    @PostMapping("/pair")
    void pair(@RequestBody @Valid Pair pair) {}

    @GetMapping("/range")
    @OrderedParams
    void range(@RequestParam("from_value") @Min(0) int from, @RequestParam("to_value") int to) {}

    @GetMapping("/too-large")
    void tooLarge() {
      throw new MaxUploadSizeExceededException(1024);
    }

    @GetMapping("/timeout")
    void timeout() {
      throw new AsyncRequestTimeoutException();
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

    @GetMapping("/service-error/{code}")
    void serviceError(@PathVariable("code") int code) {
      throw new ServiceException(HttpStatusCode.valueOf(code), UnknownMessageError.INSTANCE);
    }

    @GetMapping("/error-response")
    void errorResponse() {
      throw new TooManyRequestsException();
    }

    @GetMapping("/teapot")
    void teapot() {
      throw new TeapotException();
    }

    @GetMapping("/disconnected")
    void disconnected() throws IOException {
      throw new IOException("Broken pipe");
    }

    @GetMapping(value = "/json", produces = MediaType.APPLICATION_JSON_VALUE)
    String json() {
      return "{}";
    }

    @GetMapping("/status/{code}")
    void status(@PathVariable("code") int code) {
      throw new ResponseStatusException(HttpStatusCode.valueOf(code), "Secret reason");
    }

    private static <T> void throwParameterViolations(T target, String methodName, Object... args)
        throws NoSuchMethodException {
      Method method = findMethod(target.getClass(), methodName);
      Set<ConstraintViolation<T>> violations =
          VALIDATOR.forExecutables().validateParameters(target, method, args);
      throw new ConstraintViolationException(violations);
    }

    private static Method findMethod(Class<?> type, String methodName)
        throws NoSuchMethodException {
      for (Method method : type.getDeclaredMethods()) {
        if (method.getName().equals(methodName)) {
          return method;
        }
      }

      throw new NoSuchMethodException(methodName);
    }
  }

  record Item(@NotBlank String title) {}

  @DifferentValues
  record Pair(String first, String second) {}

  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.RUNTIME)
  @Constraint(validatedBy = DifferentValuesValidator.class)
  @interface DifferentValues {
    String message() default "values must be different";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
  }

  public static class DifferentValuesValidator
      implements ConstraintValidator<DifferentValues, Pair> {
    @Override
    public boolean isValid(Pair pair, ConstraintValidatorContext context) {
      return !pair.first().equals(pair.second());
    }
  }

  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.RUNTIME)
  @Constraint(validatedBy = OrderedParamsValidator.class)
  @interface OrderedParams {
    String message() default "from must not be greater than to";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
  }

  @SupportedValidationTarget(ValidationTarget.PARAMETERS)
  public static class OrderedParamsValidator
      implements ConstraintValidator<OrderedParams, Object[]> {
    @Override
    public boolean isValid(Object[] params, ConstraintValidatorContext context) {
      return (int) params[0] <= (int) params[1];
    }
  }

  record Order(List<@Valid Item> items, List<@NotBlank String> tags) {}

  @Controller
  static class ValidatedController {
    void create(@RequestParam("user_name") @NotBlank String name) {}

    void update(@Valid Order order) {}

    void pair(@Valid Pair pair) {}

    @OrderedParams
    void range(@RequestParam("from_value") int from, @RequestParam("to_value") int to) {}

    @NotBlank
    String get() {
      return " ";
    }
  }

  static class ValidatedService {
    void create(@NotBlank String name) {}
  }

  static class TestAuthenticationException extends AuthenticationException {
    TestAuthenticationException() {
      super("Bad credentials");
    }
  }

  @ResponseStatus(HttpStatus.I_AM_A_TEAPOT)
  static class TeapotException extends RuntimeException {}

  static class TooManyRequestsException extends RuntimeException implements ErrorResponse {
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

  enum UnknownMessageError implements ServiceError {
    INSTANCE;

    @Override
    public String getCode() {
      return "999.0001";
    }

    @Override
    public String getMessageKey() {
      return "test.unknownMessage";
    }
  }

  // endregion
  // region Tests

  @Test
  @DisplayName("Некорректный JSON в теле запроса возвращает ошибку формата запроса")
  void handleHttpMessageNotReadable_bodyIsMalformed_returnsIncorrectFormat() throws Exception {
    JsonNode body =
        performAndReadBody(
            post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0003");
    assertThat(body.has("errorData")).isFalse();
  }

  @Test
  @DisplayName("Невалидное тело запроса возвращает названия некорректных полей")
  void handleMethodArgumentNotValid_bodyIsInvalid_returnsFieldNames() throws Exception {
    JsonNode body =
        performAndReadBody(
            post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").get(0).asString())
        .isEqualTo("name");
  }

  @Test
  @DisplayName("Параметр неверного типа возвращает его название")
  void handleTypeMismatch_paramHasWrongType_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(get("/type").param("count", "abc"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").get(0).asString())
        .isEqualTo("count");
  }

  @Test
  @DisplayName("Нарушение ограничения на параметре контроллера возвращает его название")
  void handleHandlerMethodValidation_paramViolatesConstraint_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(get("/constraint").param("size", "0"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").get(0).asString())
        .isEqualTo("size");
  }

  @Test
  @DisplayName("Отсутствующий заголовок возвращает его название")
  void handleServletRequestBinding_headerIsMissing_returnsHeaderName() throws Exception {
    JsonNode body = performAndReadBody(get("/header"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0004");
    assertThat(body.path("errorData").path("requestParameterName").asString())
        .isEqualTo("X-Request-Id");
  }

  @Test
  @DisplayName("Отсутствующая часть multipart запроса возвращает её название")
  void handleMissingServletRequestPart_partIsMissing_returnsPartName() throws Exception {
    JsonNode body = performAndReadBody(multipart("/part"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0004");
    assertThat(body.path("errorData").path("requestParameterName").asString()).isEqualTo("file");
  }

  @Test
  @DisplayName("Переменная пути, которой нет в шаблоне, возвращает внутреннюю ошибку")
  void handleMissingPathVariable_variableIsNotInTemplate_returnsInternalError() throws Exception {
    JsonNode body = performAndReadBody(get("/broken"), 500);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0001");
  }

  @Test
  @DisplayName("Сервисная ошибка без сообщения в бандле возвращает свой код и ключ вместо текста")
  void handleBusinessLogicException_messageIsMissing_returnsServiceError() throws Exception {
    JsonNode body = performAndReadBody(get("/unknown-message"), 422);

    assertThat(body.path("errorCode").asString()).isEqualTo("999.0001");
    assertThat(body.path("errorMessage").asString()).isEqualTo("test.unknownMessage");
  }

  @Test
  @DisplayName("Нарушение ограничения на параметре метода возвращает название параметра без метода")
  void handleConstraintViolation_paramIsInvalid_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/param"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"user_name\"]");
    assertThat(body.path("errorData").has("errorMessage")).isFalse();
  }

  @Test
  @DisplayName("Нарушения во вложенных объектах возвращают пути до полей без метода и параметра")
  void handleConstraintViolation_nestedValuesAreInvalid_returnsFieldPaths() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/nested"), 400);

    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"items[0].title\",\"tags[1]\"]");
  }

  @Test
  @DisplayName("Нарушение ограничения вне контроллера возвращает внутреннюю ошибку")
  void handleConstraintViolation_violationIsNotInController_returnsInternalError()
      throws Exception {
    JsonNode body = performAndReadBody(get("/violation/service"), 500);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0001");
    assertThat(body.has("errorData")).isFalse();
  }

  @Test
  @DisplayName(
      "Нарушение ограничения на возвращаемом значении контроллера возвращает внутреннюю ошибку")
  void handleConstraintViolation_returnValueIsInvalid_returnsInternalError() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/return-value"), 500);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0001");
  }

  @Test
  @DisplayName("Исключение без нарушений возвращает внутреннюю ошибку и не раскрывает сообщение")
  void handleConstraintViolation_violationsAreNull_returnsInternalError() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/empty"), 500);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0001");
    assertThat(body.toString()).doesNotContain("ValidatedService");
  }

  @Test
  @DisplayName("Неподдерживаемый HTTP метод возвращает свой код и заголовок Allow")
  void handleHttpRequestMethodNotSupported_methodIsWrong_returnsMethodNotSupported()
      throws Exception {
    MockHttpServletResponse response = perform(post("/type"), 405);

    assertThat(jsonMapper.readTree(response.getContentAsString()).path("errorCode").asString())
        .isEqualTo("001.0007");
    assertThat(response.getHeader(HttpHeaders.ALLOW)).contains("GET");
  }

  @Test
  @DisplayName("Неподдерживаемый тип содержимого запроса возвращает свой код")
  void handleHttpMediaTypeNotSupported_contentTypeIsWrong_returnsMediaTypeNotSupported()
      throws Exception {
    JsonNode body =
        performAndReadBody(post("/body").contentType(MediaType.TEXT_PLAIN).content("text"), 415);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0008");
  }

  @Test
  @DisplayName("Запрос к несуществующему пути возвращает ошибку ненайденного ресурса")
  void handleNoHandlerFound_pathIsUnknown_returnsResourceNotFound() throws Exception {
    JsonNode body = performAndReadBody(get("/unknown"), 404);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0010");
  }

  @Test
  @DisplayName("Превышение размера загрузки возвращает свой код")
  void handleMaxUploadSizeExceeded_uploadIsTooLarge_returnsPayloadTooLarge() throws Exception {
    JsonNode body = performAndReadBody(get("/too-large"), 413);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0011");
  }

  @Test
  @DisplayName("Таймаут асинхронного запроса возвращает недоступность сервиса")
  void handleAsyncRequestTimeout_requestTimedOut_returnsServiceUnavailable() throws Exception {
    JsonNode body = performAndReadBody(get("/timeout"), 503);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0012");
  }

  @ParameterizedTest
  @CsvSource({"404, 001.0010", "409, 001.0013", "502, 001.0001", "503, 001.0012"})
  @DisplayName("ResponseStatusException сохраняет код ответа и не раскрывает причину")
  void handleErrorResponseException_statusIsSet_returnsServiceErrorByStatus(
      int status, String errorCode) throws Exception {
    JsonNode body = performAndReadBody(get("/status/" + status), status);

    assertThat(body.path("errorCode").asString()).isEqualTo(errorCode);
    assertThat(body.toString()).doesNotContain("Secret reason");
  }

  @Test
  @DisplayName("Ограничение уровня класса в теле запроса возвращает название параметра")
  void handleMethodArgumentNotValid_classConstraintIsViolated_returnsParamName() throws Exception {
    JsonNode body =
        performAndReadBody(
            post("/pair")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"first\":\"a\",\"second\":\"a\"}"),
            400);

    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"pair\"]");
  }

  @Test
  @DisplayName("Ограничение на несколько параметров контроллера добавляет названия всех параметров")
  void handleHandlerMethodValidation_crossParamConstraintIsViolated_returnsParamNames()
      throws Exception {
    // Spring проверяет такие ограничения, только если нарушено и ограничение отдельного параметра.
    JsonNode body =
        performAndReadBody(get("/range").param("from_value", "-1").param("to_value", "-5"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"from_value\",\"to_value\"]");
  }

  @Test
  @DisplayName("Ограничение уровня класса на параметре метода возвращает название параметра")
  void handleConstraintViolation_classConstraintIsViolated_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/pair"), 400);

    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"pair\"]");
  }

  @Test
  @DisplayName("Ограничение на несколько параметров метода возвращает названия из аннотаций")
  void handleConstraintViolation_crossParamConstraintIsViolated_returnsParamNames()
      throws Exception {
    JsonNode body = performAndReadBody(get("/violation/range"), 400);

    assertThat(body.path("errorData").path("requestParameterNames").toString())
        .isEqualTo("[\"from_value\",\"to_value\"]");
  }

  @Test
  @DisplayName("Устаревшая версия данных возвращает 409 и код устаревшей версии")
  void handleOutdatedDataException_versionIsOutdated_returnsConflict() throws Exception {
    JsonNode body = performAndReadBody(get("/outdated"), 409);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0002");
  }

  @Test
  @DisplayName("Непредвиденное исключение возвращает внутреннюю ошибку без деталей исключения")
  void handleUnexpectedException_exceptionIsUnexpected_returnsInternalError() throws Exception {
    MockHttpServletResponse response = perform(get("/unexpected"), 500);

    assertThat(jsonMapper.readTree(response.getContentAsString()).path("errorCode").asString())
        .isEqualTo("001.0001");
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
  @DisplayName("Исключение с @ResponseStatus возвращает тело с ошибкой и статус из аннотации")
  void handleUnexpectedException_exceptionHasResponseStatus_returnsServiceErrorByStatus()
      throws Exception {
    JsonNode body = performAndReadBody(get("/teapot"), 418);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0013");
  }

  @Test
  @DisplayName("Реализация ErrorResponse возвращает свой статус и заголовки без деталей ошибки")
  void handleUnexpectedException_exceptionIsErrorResponse_usesItsStatusAndHeaders()
      throws Exception {
    MockHttpServletResponse response = perform(get("/error-response"), 429);

    assertThat(jsonMapper.readTree(response.getContentAsString()).path("errorCode").asString())
        .isEqualTo("001.0013");
    assertThat(response.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("10");
    assertThat(response.getContentAsString()).doesNotContain("Secret detail");
  }

  @Test
  @DisplayName("ServiceException с кодом внутренней ошибки логируется")
  void handleBusinessLogicException_statusIsServerError_logsError(CapturedOutput output)
      throws Exception {
    perform(get("/service-error/500"), 500);

    assertThat(output).contains("Http request handling failed with unexpected exception");
  }

  @ParameterizedTest
  @ValueSource(ints = {400, 503})
  @DisplayName("ServiceException с кодом ошибки клиента или недоступности сервиса не логируется")
  void handleBusinessLogicException_statusIsNotInternalError_doesNotLogError(
      int status, CapturedOutput output) throws Exception {
    perform(get("/service-error/" + status), status);

    assertThat(output).doesNotContain("Http request handling failed with unexpected exception");
  }

  @Test
  @DisplayName("Отключение клиента не логируется как ошибка и не формирует тело ответа")
  void handleUnexpectedException_clientDisconnected_returnsEmptyResponse() throws Exception {
    MockHttpServletResponse response = perform(get("/disconnected"), 200);

    assertThat(response.getContentAsString()).isEmpty();
  }

  @Test
  @DisplayName("Если клиент не принимает JSON, возвращается 406 без тела")
  void handleHttpMediaTypeNotAcceptable_acceptIsNotJson_returnsNotAcceptable() throws Exception {
    MockHttpServletResponse response = perform(get("/json").accept("text/csv"), 406);

    assertThat(response.getContentAsString()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"text/csv", "not a media type"})
  @DisplayName("Если клиент не принимает JSON, ошибка возвращается со своим статусом без тела")
  void handleBusinessLogicException_acceptIsNotJson_returnsStatusWithoutBody(String accept)
      throws Exception {
    MockHttpServletResponse response =
        perform(get("/service-error/422").header(HttpHeaders.ACCEPT, accept), 422);

    assertThat(response.getContentAsString()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"application/json", "*/*", "text/html, */*;q=0.8"})
  @DisplayName("Если клиент принимает JSON, ошибка возвращается с телом")
  void handleBusinessLogicException_acceptAllowsJson_returnsBody(String accept) throws Exception {
    JsonNode body =
        performAndReadBody(get("/service-error/422").header(HttpHeaders.ACCEPT, accept), 422);

    assertThat(body.path("errorCode").asString()).isEqualTo("999.0001");
  }

  // endregion
}
