package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.lukesv.shared.starters.service.codes.ServiceError;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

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

  private JsonNode performAndReadBody(RequestBuilder request, int expectedStatus) throws Exception {
    MockHttpServletResponse response = mockMvc.perform(request).andReturn().getResponse();
    assertThat(response.getStatus()).isEqualTo(expectedStatus);
    return jsonMapper.readTree(response.getContentAsString());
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
      throwParameterViolations("create", new Object[] {" "}, String.class);
    }

    @GetMapping("/violation/nested")
    void violationNested() throws NoSuchMethodException {
      Order order = new Order(List.of(new Item(" ")), List.of("ok", " "));
      throwParameterViolations("update", new Object[] {order}, Order.class);
    }

    @GetMapping("/violation/empty")
    void violationEmpty() {
      throw new ConstraintViolationException(
          "ValidatedService.create.name: must not be blank", null);
    }

    private static void throwParameterViolations(
        String methodName, Object[] args, Class<?>... parameterTypes) throws NoSuchMethodException {
      Method method = ValidatedService.class.getDeclaredMethod(methodName, parameterTypes);
      Set<ConstraintViolation<ValidatedService>> violations =
          VALIDATOR.forExecutables().validateParameters(new ValidatedService(), method, args);
      throw new ConstraintViolationException(violations);
    }
  }

  record Item(@NotBlank String title) {}

  record Order(List<@Valid Item> items, List<@NotBlank String> tags) {}

  static class ValidatedService {
    void create(@NotBlank String name) {}

    void update(@Valid Order order) {}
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
        .isEqualTo("[\"name\"]");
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
  @DisplayName("Исключение без нарушений возвращает пустой список и не раскрывает сообщение")
  void handleConstraintViolation_violationsAreNull_returnsEmptyNames() throws Exception {
    JsonNode body = performAndReadBody(get("/violation/empty"), 400);

    assertThat(body.path("errorCode").asString()).isEqualTo("001.0005");
    assertThat(body.path("errorData").path("requestParameterNames").isEmpty()).isTrue();
    assertThat(body.toString()).doesNotContain("ValidatedService");
  }

  // endregion
}
