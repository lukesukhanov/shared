package ru.lukesv.shared.starters.service.controlleradvices;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.DisconnectedClientHelper;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.codes.ServiceErrors;
import ru.lukesv.shared.starters.service.constants.ServiceErrorDataKeys;
import ru.lukesv.shared.starters.service.dtos.ServiceErrorResponseBodyDTO;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

/** Перехватчик исключений, вылетающих в методах контроллеров. */
@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomizedResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
  // region Constants

  /** Исключения, которые должны обрабатываться Spring Security. */
  private static final Set<String> SECURITY_EXCEPTION_CLASS_NAMES =
      Set.of(
          "org.springframework.security.access.AccessDeniedException",
          "org.springframework.security.core.AuthenticationException");

  // endregion
  // region Dependencies

  private final MessageSource messageSource;

  // endregion
  // region Private static

  /**
   * Относится ли указанное исключение к Spring Security?
   *
   * @param e Исключение.
   * @return Относится ли указанное исключение к Spring Security?
   */
  private static boolean isSecurityException(Throwable e) {
    for (Class<?> cls = e.getClass(); cls != null; cls = cls.getSuperclass()) {
      if (SECURITY_EXCEPTION_CLASS_NAMES.contains(cls.getName())) {
        return true;
      }
    }

    return false;
  }

  // endregion
  // region Protected

  @Override
  protected @Nullable ResponseEntity<Object> handleMissingServletRequestParameter(
      MissingServletRequestParameterException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String errorCode = ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED.getCode();
    String errorMessageKey = ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED.getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(
            errorCode,
            errorMessage,
            Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, e.getParameterName()));
    return handleExceptionInternal(e, responseBody, headers, HttpStatus.BAD_REQUEST, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String errorCode = ServiceErrors.INCORRECT_REQUEST_PARAMETERS.getCode();
    String errorMessageKey = ServiceErrors.INCORRECT_REQUEST_PARAMETERS.getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    List<String> incorrectFields =
        e.getBindingResult().getFieldErrors().stream().map(FieldError::getField).toList();
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(
            errorCode,
            errorMessage,
            Map.of(
                ServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, StringUtils.join(incorrectFields)));
    return handleExceptionInternal(e, responseBody, headers, HttpStatus.BAD_REQUEST, request);
  }

  // endregion
  // region Exception handlers

  /**
   * Перехватывает исключения, связанные с некорректным форматом данных запроса.
   *
   * @param e Перехваченное исключение.
   * @param request Запрос.
   * @return Тело ответа.
   */
  @ExceptionHandler(ConstraintViolationException.class)
  @Nullable ResponseEntity<Object> handleConstraintViolationException(
      ConstraintViolationException e, WebRequest request) {
    String errorCode = ServiceErrors.INCORRECT_REQUEST_FORMAT.getCode();
    String errorMessageKey = ServiceErrors.INCORRECT_REQUEST_FORMAT.getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(
            errorCode, errorMessage, Map.of(ServiceErrorDataKeys.ERROR_MESSAGE, e.getMessage()));
    return handleExceptionInternal(
        e, responseBody, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
  }

  /**
   * Перехватывает исключения, связанные с устаревшей версией данных.
   *
   * @param e Перехваченное исключение.
   * @param request Запрос.
   * @return Тело ответа.
   */
  @ExceptionHandler(OutdatedDataVersionException.class)
  @Nullable ResponseEntity<Object> handleOutdatedDataException(
      OutdatedDataVersionException e, WebRequest request) {
    String errorCode = ServiceErrors.OUTDATED_DATA_VERSION.getCode();
    String errorMessageKey = ServiceErrors.OUTDATED_DATA_VERSION.getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(errorCode, errorMessage);
    return handleExceptionInternal(
        e, responseBody, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
  }

  /**
   * Перехватывает исключения, связанные с бизнес логикой.
   *
   * @param e Перехваченное исключение.
   * @param request Запрос.
   * @return Тело ответа.
   */
  @ExceptionHandler(ServiceException.class)
  @Nullable ResponseEntity<Object> handleBusinessLogicException(
      ServiceException e, WebRequest request) {
    String errorMessageKey = e.getServiceError().getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    ServiceErrorResponseBodyDTO responseBody = ServiceErrorResponseBodyDTO.of(e, errorMessage);
    return handleExceptionInternal(
        e, responseBody, new HttpHeaders(), HttpStatus.valueOf(e.getHttpStatus()), request);
  }

  /**
   * Перехватывает остальные исключения.
   *
   * @param e Перехваченное исключение.
   * @param request Запрос.
   * @return Тело ответа.
   * @throws Exception Исключения, которые должны обработать другие механизмы.
   */
  @ExceptionHandler(Exception.class)
  @Nullable ResponseEntity<Object> handleUnexpectedException(Exception e, WebRequest request)
      throws Exception {
    if (isSecurityException(e)
        || AnnotatedElementUtils.hasAnnotation(e.getClass(), ResponseStatus.class)) {
      throw e;
    }

    if (DisconnectedClientHelper.isClientDisconnectedException(e)) {
      return null;
    }

    LOGGER.error("Http request handling failed with unexpected exception", e);
    String errorCode = ServiceErrors.INTERNAL_SERVICE_ERROR.getCode();
    String errorMessageKey = ServiceErrors.INTERNAL_SERVICE_ERROR.getMessageKey();
    String errorMessage =
        this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(errorCode, errorMessage);
    return handleExceptionInternal(
        e, responseBody, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
  }

  // endregion
}
