package ru.lukesv.shared.starters.service.exceptions;

import java.io.Serial;
import java.util.Map;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import ru.lukesv.shared.starters.service.codes.ServiceError;

/** Исключение, связанное с сервисной ошибкой. */
@Getter
public final class ServiceException extends RuntimeException {
  // region Constants

  @Serial private static final long serialVersionUID = 1L;

  // endregion
  // region Fields

  /** Код http ответа. */
  private final HttpStatusCode httpStatusCode;

  /** Сервисная ошибка. */
  private final ServiceError serviceError;

  /** Данные ошибки. */
  private final transient @Nullable Map<String, Object> errorData;

  // endregion
  // region Constructors

  public ServiceException(HttpStatusCode httpStatusCode, ServiceError serviceError) {
    this(httpStatusCode, serviceError, null);
  }

  public ServiceException(
      HttpStatusCode httpStatusCode,
      ServiceError serviceError,
      @Nullable Map<String, Object> errorData) {
    super(serviceError.getMessageKey());
    this.httpStatusCode = httpStatusCode;
    this.serviceError = serviceError;
    this.errorData = errorData;
  }

  // endregion
}
