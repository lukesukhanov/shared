package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.errorCode;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.performAndReadBody;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.requestParameterName;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.requestParameterNames;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.lukesv.shared.starters.service.controlleradvices.TestConstraints.OrderedParams;
import ru.lukesv.shared.starters.service.controlleradvices.TestConstraints.Pair;
import tools.jackson.databind.JsonNode;

/** Обработка ошибок разбора и валидации данных запроса. */
class RequestValidationHandlingTest {
  // region Fields

  private final MockMvc mockMvc = ExceptionHandlerTestSupport.createMockMvc(new TestController());

  // endregion
  // region Test sources

  record TestBody(@NotBlank String name) {}

  @RestController
  static class TestController {
    @PostMapping("/body")
    void body(@RequestBody @Valid TestBody body) {}

    @PostMapping("/pair")
    void pair(@RequestBody @Valid Pair pair) {}

    @GetMapping("/type")
    void type(@RequestParam("count") int count) {}

    @GetMapping("/constraint")
    void constraint(@RequestParam("size") @Min(1) int size) {}

    @GetMapping("/range")
    @OrderedParams
    void range(@RequestParam("from_value") @Min(0) int from, @RequestParam("to_value") int to) {}

    @GetMapping("/header")
    void header(@RequestHeader("X-Request-Id") String requestId) {}

    @PostMapping("/part")
    void part(@RequestPart("file") MultipartFile file) {}

    @GetMapping("/broken")
    void broken(@PathVariable("id") String id) {}
  }

  // endregion
  // region Tests
  // region handleHttpMessageNotReadable(...)

  @Test
  @DisplayName("Некорректный JSON в теле запроса возвращает ошибку формата запроса")
  void handleHttpMessageNotReadable_bodyIsMalformed_returnsIncorrectFormat() throws Exception {
    JsonNode body =
        performAndReadBody(
            mockMvc,
            post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"),
            400);

    assertThat(errorCode(body)).isEqualTo("001.0003");
    assertThat(body.has("errorData")).isFalse();
  }

  // endregion
  // region handleMethodArgumentNotValid(...)

  @Test
  @DisplayName("Невалидное тело запроса возвращает названия некорректных полей")
  void handleMethodArgumentNotValid_bodyIsInvalid_returnsFieldNames() throws Exception {
    JsonNode body =
        performAndReadBody(
            mockMvc,
            post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"),
            400);

    assertThat(errorCode(body)).isEqualTo("001.0005");
    assertThat(requestParameterNames(body)).containsExactly("name");
  }

  @Test
  @DisplayName("Ограничение уровня класса в теле запроса возвращает название параметра")
  void handleMethodArgumentNotValid_classConstraintIsViolated_returnsParamName() throws Exception {
    JsonNode body =
        performAndReadBody(
            mockMvc,
            post("/pair")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"first\":\"a\",\"second\":\"a\"}"),
            400);

    assertThat(requestParameterNames(body)).containsExactly("pair");
  }

  // endregion
  // region handleTypeMismatch(...)

  @Test
  @DisplayName("Параметр неверного типа возвращает его название")
  void handleTypeMismatch_paramHasWrongType_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/type").param("count", "abc"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0005");
    assertThat(requestParameterNames(body)).containsExactly("count");
  }

  // endregion
  // region handleHandlerMethodValidationException(...)

  @Test
  @DisplayName("Нарушение ограничения на параметре контроллера возвращает его название")
  void handleHandlerMethodValidationException_paramViolatesConstraint_returnsParamName()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/constraint").param("size", "0"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0005");
    assertThat(requestParameterNames(body)).containsExactly("size");
  }

  @Test
  @DisplayName("Ограничение на несколько параметров контроллера добавляет названия всех параметров")
  void handleHandlerMethodValidationException_crossParamConstraintIsViolated_returnsParamNames()
      throws Exception {
    // Spring проверяет такие ограничения, только если нарушено и ограничение отдельного параметра.
    JsonNode body =
        performAndReadBody(
            mockMvc, get("/range").param("from_value", "-1").param("to_value", "-5"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0005");
    assertThat(requestParameterNames(body)).containsExactly("from_value", "to_value");
  }

  // endregion
  // region handleServletRequestBindingException(...)

  @Test
  @DisplayName("Отсутствующий заголовок возвращает его название")
  void handleServletRequestBindingException_headerIsMissing_returnsHeaderName() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/header"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0004");
    assertThat(requestParameterName(body)).isEqualTo("X-Request-Id");
  }

  // endregion
  // region handleMissingServletRequestPart(...)

  @Test
  @DisplayName("Отсутствующая часть multipart запроса возвращает её название")
  void handleMissingServletRequestPart_partIsMissing_returnsPartName() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, multipart("/part"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0004");
    assertThat(requestParameterName(body)).isEqualTo("file");
  }

  // endregion
  // region handleMissingPathVariable(...)

  @Test
  @DisplayName("Переменная пути, которой нет в шаблоне, возвращает внутреннюю ошибку")
  void handleMissingPathVariable_variableIsNotInTemplate_returnsInternalError() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/broken"), 500);

    assertThat(errorCode(body)).isEqualTo("001.0001");
  }

  // endregion
  // endregion
}
