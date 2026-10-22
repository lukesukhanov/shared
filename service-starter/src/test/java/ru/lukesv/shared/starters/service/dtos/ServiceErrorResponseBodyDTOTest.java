package ru.lukesv.shared.starters.service.dtos;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class ServiceErrorResponseBodyDTOTest {
  // region Fields

  private final JsonMapper jsonMapper = JsonMapper.builder().build();

  // endregion
  // region Tests
  // region of(...)

  @Test
  @DisplayName("Тело ответа из ServiceException берёт код и данные ошибки из исключения")
  void of_serviceExceptionIsSpecified_copiesCodeAndData() {
    ServiceException exception =
        new ServiceException(
            HttpStatus.BAD_REQUEST, ServiceErrors.BLANK_STRING_PARAMETER, Map.of("key", "value"));

    ServiceErrorResponseBodyDTO body = ServiceErrorResponseBodyDTO.of(exception, "Текст");

    assertThat(body.getErrorCode()).isEqualTo("001.0006");
    assertThat(body.getErrorMessage()).isEqualTo("Текст");
    assertThat(body.getErrorData()).isEqualTo(Map.of("key", "value"));
  }

  @Test
  @DisplayName("Без данных ошибки поле errorData не попадает в JSON")
  void of_errorDataIsNotSpecified_omitsErrorDataInJson() {
    JsonNode json = jsonMapper.valueToTree(ServiceErrorResponseBodyDTO.of("001.0001", "Текст"));

    assertThat(json.path("errorCode").asString()).isEqualTo("001.0001");
    assertThat(json.path("errorMessage").asString()).isEqualTo("Текст");
    assertThat(json.has("errorData")).isFalse();
  }

  @Test
  @DisplayName("Данные ошибки попадают в JSON")
  void of_errorDataIsSpecified_writesErrorDataToJson() {
    JsonNode json =
        jsonMapper.valueToTree(
            ServiceErrorResponseBodyDTO.of("001.0001", "Текст", Map.of("key", "value")));

    assertThat(json.path("errorData").path("key").asString()).isEqualTo("value");
  }

  // endregion
  // endregion
}
