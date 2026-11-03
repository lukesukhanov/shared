package ru.lukesv.shared.starters.service.codes;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Сервисные ошибки. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ServiceErrors implements ServiceError {
  // region Enum constants
  // region 001.0000 Http request

  /** Внутренняя ошибка сервиса. */
  INTERNAL_SERVICE_ERROR("001.0001", "http.request.internalServiceError"),

  /** Устаревшая версия данных. */
  OUTDATED_DATA_VERSION("001.0002", "http.request.outdatedDataVersion"),

  /** Некорректный формат запроса. */
  INCORRECT_REQUEST_FORMAT("001.0003", "http.request.incorrectFormat"),

  /** Отсутствует обязательный параметр запроса. */
  REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED("001.0004", "http.request.requiredParamNotSpecified"),

  /** Параметры запроса заданы некорректно. */
  INCORRECT_REQUEST_PARAMETERS("001.0005", "http.request.incorrectParams"),

  /** В параметре запроса передана строка, состоящая из одних пробельных символов. */
  BLANK_STRING_PARAMETER("001.0006", "http.request.blankParam"),

  /** HTTP метод не поддерживается. */
  METHOD_NOT_SUPPORTED("001.0007", "http.request.methodNotSupported"),

  /** Тип содержимого запроса не поддерживается. */
  MEDIA_TYPE_NOT_SUPPORTED("001.0008", "http.request.mediaTypeNotSupported"),

  /** Ответ не может быть сформирован в запрошенном типе содержимого. */
  MEDIA_TYPE_NOT_ACCEPTABLE("001.0009", "http.request.mediaTypeNotAcceptable"),

  /** Запрошенный ресурс не найден. */
  RESOURCE_NOT_FOUND("001.0010", "http.request.resourceNotFound"),

  /** Размер запроса превышает допустимый. */
  PAYLOAD_TOO_LARGE("001.0011", "http.request.payloadTooLarge"),

  /** Сервис временно недоступен. */
  SERVICE_UNAVAILABLE("001.0012", "http.request.serviceUnavailable"),

  /** Запрос отклонён. */
  REQUEST_REJECTED("001.0013", "http.request.rejected"),

  // endregion
  // region 001.0100 User

  /** Пользователь принадлежит другому пользователю на стороне OAuth провайдера. */
  USER_DOESNT_BELONG_TO_OAUTH_USER("001.0101", "user.doesntBelongToOAuthUser");

  // endregion
  // endregion
  // region Fields

  /** Код ошибки. */
  private final String code;

  /** Ключ для текста ошибки. */
  private final String messageKey;

  // endregion
}
