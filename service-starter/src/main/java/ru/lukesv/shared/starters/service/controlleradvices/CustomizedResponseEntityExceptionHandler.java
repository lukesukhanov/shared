package ru.lukesv.shared.starters.service.controlleradvices;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.stereotype.Controller;
import org.springframework.util.ClassUtils;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.MethodValidationException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingMatrixVariableException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.MatrixVariable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.util.DisconnectedClientHelper;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.codes.ServiceError;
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

  /** Аннотации параметров контроллера, задающие название значения в запросе. */
  private static final List<Class<? extends Annotation>> REQUEST_VALUE_ANNOTATIONS =
      List.of(
          RequestParam.class,
          PathVariable.class,
          RequestHeader.class,
          CookieValue.class,
          MatrixVariable.class,
          RequestPart.class);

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

  /**
   * Возвращает название значения в запросе, к которому привязан параметр метода контроллера.
   *
   * @param parameter Параметр метода контроллера.
   * @return Название из аннотации параметра, иначе название параметра в коде.
   */
  private static String getRequestValueName(MethodParameter parameter) {
    MergedAnnotations annotations = MergedAnnotations.from(parameter.getParameterAnnotations());

    for (Class<? extends Annotation> annotationType : REQUEST_VALUE_ANNOTATIONS) {
      MergedAnnotation<? extends Annotation> annotation = annotations.get(annotationType);

      if (annotation.isPresent() && !annotation.getString("name").isEmpty()) {
        return annotation.getString("name");
      }
    }

    String parameterName = parameter.getParameterName();
    return parameterName != null ? parameterName : "arg" + parameter.getParameterIndex();
  }

  /**
   * Возвращает названия некорректных значений из результата валидации параметра.
   *
   * @param result Результат валидации параметра метода контроллера.
   * @return Названия полей для объектов, иначе название значения в запросе.
   */
  private static Stream<String> getIncorrectValueNames(ParameterValidationResult result) {
    if (result instanceof ParameterErrors errors && errors.hasFieldErrors()) {
      return errors.getFieldErrors().stream().map(FieldError::getField);
    }

    return Stream.of(getRequestValueName(result.getMethodParameter()));
  }

  /**
   * Возвращает путь до некорректного значения без названий методов, чтобы не раскрывать их клиенту.
   *
   * @param violation Нарушение ограничения.
   * @return Путь до значения или пустая строка, если ограничение относится к объекту целиком.
   */
  private static String getViolationPath(ConstraintViolation<?> violation) {
    List<Path.Node> nodes = new ArrayList<>();
    violation.getPropertyPath().forEach(nodes::add);
    StringBuilder path = new StringBuilder();

    for (int i = 0; i < nodes.size(); i++) {
      Path.Node node = nodes.get(i);

      if (node.isInIterable()) {
        Object position = node.getIndex() != null ? node.getIndex() : node.getKey();
        path.append('[').append(position != null ? position : "").append(']');
      }

      boolean hidden =
          switch (node.getKind()) {
            case METHOD, CONSTRUCTOR, RETURN_VALUE, CROSS_PARAMETER, CONTAINER_ELEMENT, BEAN ->
                true;
            case PARAMETER -> i < nodes.size() - 1;
            case PROPERTY -> false;
          };

      if (hidden || node.getName() == null) {
        continue;
      }

      if (!path.isEmpty()) {
        path.append('.');
      }

      path.append(node.getName());
    }

    return path.toString();
  }

  /**
   * Относится ли нарушение к параметру метода контроллера, то есть к данным запроса?
   *
   * @param violation Нарушение ограничения.
   * @return Относится ли нарушение к параметру метода контроллера?
   */
  private static boolean isControllerParameterViolation(ConstraintViolation<?> violation) {
    Iterator<Path.Node> nodes = violation.getPropertyPath().iterator();
    return nodes.hasNext()
        && nodes.next().getKind() == ElementKind.METHOD
        && nodes.hasNext()
        && nodes.next().getKind() == ElementKind.PARAMETER
        && AnnotatedElementUtils.hasAnnotation(
            ClassUtils.getUserClass(violation.getRootBeanClass()), Controller.class);
  }

  /**
   * Возвращает сервисную ошибку, соответствующую коду ответа.
   *
   * @param status Код ответа.
   * @return Сервисная ошибка.
   */
  private static ServiceErrors getServiceErrorByStatus(HttpStatusCode status) {
    return switch (status.value()) {
      case 400 -> ServiceErrors.INCORRECT_REQUEST_PARAMETERS;
      case 404 -> ServiceErrors.RESOURCE_NOT_FOUND;
      case 405 -> ServiceErrors.METHOD_NOT_SUPPORTED;
      case 406 -> ServiceErrors.MEDIA_TYPE_NOT_ACCEPTABLE;
      case 413 -> ServiceErrors.PAYLOAD_TOO_LARGE;
      case 415 -> ServiceErrors.MEDIA_TYPE_NOT_SUPPORTED;
      case 503 -> ServiceErrors.SERVICE_UNAVAILABLE;
      default ->
          status.is5xxServerError()
              ? ServiceErrors.INTERNAL_SERVICE_ERROR
              : ServiceErrors.REQUEST_REJECTED;
    };
  }

  /**
   * Возвращает название отсутствующего значения запроса.
   *
   * @param e Исключение об отсутствующем значении.
   * @return Название значения или {@code null}, если оно неизвестно.
   */
  private static @Nullable String getMissingValueName(ServletRequestBindingException e) {
    return switch (e) {
      case MissingRequestHeaderException headerException -> headerException.getHeaderName();
      case MissingRequestCookieException cookieException -> cookieException.getCookieName();
      case MissingMatrixVariableException matrixException -> matrixException.getVariableName();
      default -> null;
    };
  }

  // endregion
  // region Private

  /**
   * Возвращает текст сервисной ошибки для локали запроса.
   *
   * @param serviceError Сервисная ошибка.
   * @return Текст ошибки или ключ текста, если для него нет сообщения.
   */
  private String getErrorMessage(ServiceError serviceError) {
    String messageKey = serviceError.getMessageKey();

    try {
      return this.messageSource.getMessage(messageKey, null, LocaleContextHolder.getLocale());
    } catch (NoSuchMessageException e) {
      LOGGER.warn("Message for service error {} is not found", serviceError.getCode(), e);
      return messageKey;
    }
  }

  /**
   * Создаёт ответ с сервисной ошибкой.
   *
   * @param e Перехваченное исключение.
   * @param serviceError Сервисная ошибка.
   * @param errorData Данные ошибки.
   * @param headers Заголовки ответа.
   * @param status Код ответа.
   * @param request Запрос.
   * @return Ответ.
   */
  private @Nullable ResponseEntity<Object> createServiceErrorResponse(
      Exception e,
      ServiceErrors serviceError,
      @Nullable Map<String, Object> errorData,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(
            serviceError.getCode(), getErrorMessage(serviceError), errorData);
    return handleExceptionInternal(e, responseBody, headers, status, request);
  }

  /**
   * Логирует непредвиденное исключение и создаёт ответ с внутренней ошибкой сервиса.
   *
   * @param e Перехваченное исключение.
   * @param headers Заголовки ответа.
   * @param request Запрос.
   * @return Ответ.
   */
  private @Nullable ResponseEntity<Object> createInternalServiceErrorResponse(
      Exception e, HttpHeaders headers, WebRequest request) {
    LOGGER.error("Http request handling failed with unexpected exception", e);
    return createServiceErrorResponse(
        e,
        ServiceErrors.INTERNAL_SERVICE_ERROR,
        null,
        headers,
        HttpStatus.INTERNAL_SERVER_ERROR,
        request);
  }

  /**
   * Создаёт ответ с сервисной ошибкой, соответствующей коду ответа. Внутренние ошибки, кроме
   * временной недоступности сервиса, логируются.
   *
   * @param e Перехваченное исключение.
   * @param headers Заголовки ответа.
   * @param status Код ответа.
   * @param request Запрос.
   * @return Ответ.
   */
  private @Nullable ResponseEntity<Object> createServiceErrorResponseByStatus(
      Exception e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    if (status.is5xxServerError() && status.value() != HttpStatus.SERVICE_UNAVAILABLE.value()) {
      LOGGER.error("Http request handling failed with unexpected exception", e);
    }

    return createServiceErrorResponse(
        e, getServiceErrorByStatus(status), null, headers, status, request);
  }

  // endregion
  // region Protected

  @Override
  protected @Nullable ResponseEntity<Object> handleHttpRequestMethodNotSupported(
      HttpRequestMethodNotSupportedException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMediaTypeNotSupported(
      HttpMediaTypeNotSupportedException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMediaTypeNotAcceptable(
      HttpMediaTypeNotAcceptableException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleNoHandlerFoundException(
      NoHandlerFoundException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleNoResourceFoundException(
      NoResourceFoundException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleAsyncRequestTimeoutException(
      AsyncRequestTimeoutException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleErrorResponseException(
      ErrorResponseException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMaxUploadSizeExceededException(
      MaxUploadSizeExceededException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponseByStatus(e, headers, status, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleConversionNotSupported(
      ConversionNotSupportedException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createInternalServiceErrorResponse(e, headers, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMessageNotWritable(
      HttpMessageNotWritableException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createInternalServiceErrorResponse(e, headers, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMethodValidationException(
      MethodValidationException e, HttpHeaders headers, HttpStatus status, WebRequest request) {
    return createInternalServiceErrorResponse(e, headers, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMissingServletRequestParameter(
      MissingServletRequestParameterException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponse(
        e,
        ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, e.getParameterName()),
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMissingServletRequestPart(
      MissingServletRequestPartException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponse(
        e,
        ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, e.getRequestPartName()),
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMissingPathVariable(
      MissingPathVariableException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    if (!e.isMissingAfterConversion()) {
      return createInternalServiceErrorResponse(e, headers, request);
    }

    return createServiceErrorResponse(
        e,
        ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, e.getVariableName()),
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleServletRequestBindingException(
      ServletRequestBindingException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    if (!(e instanceof MissingRequestValueException)) {
      return createServiceErrorResponse(
          e,
          ServiceErrors.INCORRECT_REQUEST_PARAMETERS,
          null,
          headers,
          HttpStatus.BAD_REQUEST,
          request);
    }

    String missingValueName = getMissingValueName(e);
    return createServiceErrorResponse(
        e,
        ServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED,
        missingValueName != null
            ? Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAME, missingValueName)
            : null,
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleTypeMismatch(
      TypeMismatchException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    String parameterName =
        e instanceof MethodArgumentTypeMismatchException argumentException
            ? argumentException.getName()
            : e.getPropertyName();
    return createServiceErrorResponse(
        e,
        ServiceErrors.INCORRECT_REQUEST_PARAMETERS,
        parameterName != null
            ? Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, List.of(parameterName))
            : null,
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return createServiceErrorResponse(
        e, ServiceErrors.INCORRECT_REQUEST_FORMAT, null, headers, HttpStatus.BAD_REQUEST, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    List<String> incorrectFields =
        e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getField)
            .distinct()
            .toList();
    return createServiceErrorResponse(
        e,
        ServiceErrors.INCORRECT_REQUEST_PARAMETERS,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, incorrectFields),
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    List<String> incorrectValueNames =
        e.getParameterValidationResults().stream()
            .flatMap(CustomizedResponseEntityExceptionHandler::getIncorrectValueNames)
            .distinct()
            .toList();
    return createServiceErrorResponse(
        e,
        ServiceErrors.INCORRECT_REQUEST_PARAMETERS,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, incorrectValueNames),
        headers,
        HttpStatus.BAD_REQUEST,
        request);
  }

  // endregion
  // region Exception handlers

  /**
   * Перехватывает исключения, связанные с нарушением ограничений. Нарушения в параметрах методов
   * контроллеров считаются ошибкой запроса, остальные - внутренней ошибкой сервиса.
   *
   * @param e Перехваченное исключение.
   * @param request Запрос.
   * @return Тело ответа.
   */
  @ExceptionHandler(ConstraintViolationException.class)
  @Nullable ResponseEntity<Object> handleConstraintViolationException(
      ConstraintViolationException e, WebRequest request) {
    Set<ConstraintViolation<?>> violations = e.getConstraintViolations();

    if (violations == null
        || violations.isEmpty()
        || !violations.stream()
            .allMatch(CustomizedResponseEntityExceptionHandler::isControllerParameterViolation)) {
      return createInternalServiceErrorResponse(e, new HttpHeaders(), request);
    }

    List<String> incorrectValueNames =
        violations.stream()
            .map(CustomizedResponseEntityExceptionHandler::getViolationPath)
            .filter(path -> !path.isEmpty())
            .distinct()
            .sorted()
            .toList();
    return createServiceErrorResponse(
        e,
        ServiceErrors.INCORRECT_REQUEST_PARAMETERS,
        Map.of(ServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, incorrectValueNames),
        new HttpHeaders(),
        HttpStatus.BAD_REQUEST,
        request);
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
    return createServiceErrorResponse(
        e,
        ServiceErrors.OUTDATED_DATA_VERSION,
        null,
        new HttpHeaders(),
        HttpStatus.CONFLICT,
        request);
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
    ServiceErrorResponseBodyDTO responseBody =
        ServiceErrorResponseBodyDTO.of(e, getErrorMessage(e.getServiceError()));
    return handleExceptionInternal(
        e, responseBody, new HttpHeaders(), e.getHttpStatusCode(), request);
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

    return createInternalServiceErrorResponse(e, new HttpHeaders(), request);
  }

  // endregion
}
