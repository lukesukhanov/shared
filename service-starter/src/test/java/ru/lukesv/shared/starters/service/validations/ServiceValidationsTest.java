package ru.lukesv.shared.starters.service.validations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;
import ru.lukesv.shared.starters.service.constants.ServiceErrorDataKeys;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

class ServiceValidationsTest {
  // region Fields

  private final ServiceValidations serviceValidations = new ServiceValidations();

  // endregion
  // region Tests
  // region requireNotOutdatedVersion

  @Test
  @DisplayName("Совпадающая версия данных проходит проверку")
  void requireNotOutdatedVersion_versionsAreEqual_doesNotThrow() {
    assertThatCode(() -> serviceValidations.requireNotOutdatedVersion(3L, 3L))
        .doesNotThrowAnyException();
  }

  @ParameterizedTest
  @ValueSource(longs = {2L, 4L})
  @DisplayName("Несовпадающая версия данных приводит к ошибке устаревшей версии")
  void requireNotOutdatedVersion_versionsDiffer_throwsOutdatedDataVersion(long specifiedVersion) {
    assertThatThrownBy(() -> serviceValidations.requireNotOutdatedVersion(3L, specifiedVersion))
        .isInstanceOfSatisfying(
            ServiceException.class,
            e -> assertThat(e.getServiceError()).isEqualTo(ServiceErrors.OUTDATED_DATA_VERSION));
  }

  // endregion
  // region requireNotBlankRequestParam

  @Test
  @DisplayName("Незаданное значение параметра приводит к ошибке отсутствующего параметра")
  void requireNotBlankRequestParam_valueIsNull_throwsRequiredParamNotSpecified() {
    assertThatThrownBy(() -> serviceValidations.requireNotBlankRequestParam("name", null))
        .isInstanceOfSatisfying(
            ServiceException.class,
            e -> {
              assertThat(e.getHttpStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
              assertThat(e.getServiceError())
                  .isEqualTo(ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED);
              assertThat(e.getErrorData())
                  .isEqualTo(Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, "name"));
            });
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "\t\n"})
  @DisplayName("Значение из одних пробельных символов приводит к ошибке пустого параметра")
  void requireNotBlankRequestParam_valueIsBlank_throwsBlankStringParameter(String value) {
    assertThatThrownBy(() -> serviceValidations.requireNotBlankRequestParam("name", value))
        .isInstanceOfSatisfying(
            ServiceException.class,
            e -> assertThat(e.getServiceError()).isEqualTo(ServiceErrors.BLANK_STRING_PARAMETER));
  }

  @Test
  @DisplayName("Непустое значение параметра проходит проверку")
  void requireNotBlankRequestParam_valueIsNotBlank_doesNotThrow() {
    assertThatCode(() -> serviceValidations.requireNotBlankRequestParam("name", " a "))
        .doesNotThrowAnyException();
  }

  // endregion
  // endregion
}
