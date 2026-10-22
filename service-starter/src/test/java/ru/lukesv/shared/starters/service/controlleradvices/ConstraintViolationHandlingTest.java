package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.errorCode;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.performAndReadBody;
import static ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerTestSupport.requestParameterNames;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.lukesv.shared.starters.service.controlleradvices.TestConstraints.OrderedParams;
import ru.lukesv.shared.starters.service.controlleradvices.TestConstraints.Pair;
import tools.jackson.databind.JsonNode;

/**
 * Обработка {@link ConstraintViolationException}. Нарушения строятся валидатором для методов
 * тестовых классов, как это делает проверка методов бинов с {@code @Validated}.
 */
class ConstraintViolationHandlingTest {
  // region Constants

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  // endregion
  // region Fields

  private final MockMvc mockMvc = ExceptionHandlerTestSupport.createMockMvc(new TestController());

  // endregion
  // region Test sources

  record Item(@NotBlank String title) {}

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

  @RestController
  static class TestController {
    @GetMapping("/param")
    void param() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "create", " ");
    }

    @GetMapping("/nested")
    void nested() throws NoSuchMethodException {
      throwParameterViolations(
          new ValidatedController(),
          "update",
          new Order(List.of(new Item(" ")), List.of("ok", " ")));
    }

    @GetMapping("/pair")
    void pair() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "pair", new Pair("a", "a"));
    }

    @GetMapping("/range")
    void range() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedController(), "range", 5, 1);
    }

    @GetMapping("/service")
    void service() throws NoSuchMethodException {
      throwParameterViolations(new ValidatedService(), "create", " ");
    }

    @GetMapping("/return-value")
    void returnValue() throws NoSuchMethodException {
      ValidatedController controller = new ValidatedController();
      Method method = ValidatedController.class.getDeclaredMethod("get");
      throw new ConstraintViolationException(
          VALIDATOR.forExecutables().validateReturnValue(controller, method, " "));
    }

    @GetMapping("/empty")
    void empty() {
      throw new ConstraintViolationException(
          "ValidatedService.create.name: must not be blank", null);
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

  // endregion
  // region Tests
  // region handleConstraintViolationException(ConstraintViolationException, WebRequest)

  @Test
  @DisplayName("Нарушение ограничения на параметре метода возвращает название из аннотации")
  void handleConstraintViolationException_paramIsInvalid_returnsParamName() throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/param"), 400);

    assertThat(errorCode(body)).isEqualTo("001.0005");
    assertThat(requestParameterNames(body)).containsExactly("user_name");
    assertThat(body.path("errorData").has("errorMessage")).isFalse();
  }

  @Test
  @DisplayName("Нарушения во вложенных объектах возвращают пути до полей без метода и параметра")
  void handleConstraintViolationException_nestedValuesAreInvalid_returnsFieldPaths()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/nested"), 400);

    assertThat(requestParameterNames(body)).containsExactly("items[0].title", "tags[1]");
  }

  @Test
  @DisplayName("Ограничение уровня класса на параметре метода возвращает название параметра")
  void handleConstraintViolationException_classConstraintIsViolated_returnsParamName()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/pair"), 400);

    assertThat(requestParameterNames(body)).containsExactly("pair");
  }

  @Test
  @DisplayName("Ограничение на несколько параметров метода возвращает названия из аннотаций")
  void handleConstraintViolationException_crossParamConstraintIsViolated_returnsParamNames()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/range"), 400);

    assertThat(requestParameterNames(body)).containsExactly("from_value", "to_value");
  }

  @Test
  @DisplayName("Нарушение ограничения вне контроллера возвращает внутреннюю ошибку")
  void handleConstraintViolationException_violationIsNotInController_returnsInternalError()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/service"), 500);

    assertThat(errorCode(body)).isEqualTo("001.0001");
    assertThat(body.has("errorData")).isFalse();
  }

  @Test
  @DisplayName(
      "Нарушение ограничения на возвращаемом значении контроллера возвращает внутреннюю ошибку")
  void handleConstraintViolationException_returnValueIsInvalid_returnsInternalError()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/return-value"), 500);

    assertThat(errorCode(body)).isEqualTo("001.0001");
  }

  @Test
  @DisplayName("Исключение без нарушений возвращает внутреннюю ошибку и не раскрывает сообщение")
  void handleConstraintViolationException_violationsAreNull_returnsInternalError()
      throws Exception {
    JsonNode body = performAndReadBody(mockMvc, get("/empty"), 500);

    assertThat(errorCode(body)).isEqualTo("001.0001");
    assertThat(body.toString()).doesNotContain("ValidatedService");
  }

  // endregion
  // endregion
}
