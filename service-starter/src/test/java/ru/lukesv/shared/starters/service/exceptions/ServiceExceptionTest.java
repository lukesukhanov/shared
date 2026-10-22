package ru.lukesv.shared.starters.service.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;

class ServiceExceptionTest {
  // region Tests
  // region ServiceException(...)

  @Test
  @DisplayName("Исключение без данных хранит статус, ошибку и ключ сообщения")
  void constructor_errorDataIsNotSpecified_hasNullErrorData() {
    ServiceException exception =
        new ServiceException(HttpStatus.CONFLICT, ServiceErrors.OUTDATED_DATA_VERSION);

    assertThat(exception.getHttpStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(exception.getServiceError()).isEqualTo(ServiceErrors.OUTDATED_DATA_VERSION);
    assertThat(exception.getErrorData()).isNull();
    assertThat(exception.getMessage()).isEqualTo("http.request.outdatedDataVersion");
  }

  @Test
  @DisplayName("Исключение с данными хранит переданные данные")
  void constructor_errorDataIsSpecified_keepsErrorData() {
    ServiceException exception =
        new ServiceException(
            HttpStatus.BAD_REQUEST, ServiceErrors.BLANK_STRING_PARAMETER, Map.of("key", 1));

    assertThat(exception.getErrorData()).isEqualTo(Map.of("key", 1));
  }

  // endregion
  // endregion
}
