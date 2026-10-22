package ru.lukesv.shared.starters.service.validations;

import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;
import ru.lukesv.shared.starters.service.constants.ServiceErrorDataKeys;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Сервисные валидации. */
@Service
public class ServiceValidations {
  // region Request params

  /**
   * Проверяет, что переданная версия данных не устарела.
   *
   * @param actualVersion Актуальная версия данных.
   * @param specifiedVersion Переданная версия данных.
   * @throws ServiceException В случае ошибки валидации.
   */
  public void requireNotOutdatedVersion(long actualVersion, long specifiedVersion) {
    if (specifiedVersion != actualVersion) {
      throw new ServiceException(HttpStatus.CONFLICT, ServiceErrors.OUTDATED_DATA_VERSION);
    }
  }

  /**
   * Проверяет, что значение указанного параметра задано и не является строкой из одних пробельных
   * символов.
   *
   * @param paramName Название параметра.
   * @param paramValue Значение параметра.
   * @throws ServiceException С ошибкой {@link
   *     ServiceErrors#REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED}, если значение не задано, и {@link
   *     ServiceErrors#BLANK_STRING_PARAMETER}, если оно состоит из одних пробельных символов.
   */
  public void requireNotBlankRequestParam(String paramName, @Nullable String paramValue) {
    if (paramValue == null) {
      throw new ServiceException(
          HttpStatus.BAD_REQUEST,
          ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED,
          Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, paramName));
    }

    if (paramValue.isBlank()) {
      throw new ServiceException(
          HttpStatus.BAD_REQUEST,
          ServiceErrors.BLANK_STRING_PARAMETER,
          Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, paramName));
    }
  }

  // endregion
}
