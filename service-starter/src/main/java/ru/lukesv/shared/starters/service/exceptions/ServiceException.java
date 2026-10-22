package ru.lukesv.shared.starters.service.exceptions;

import java.util.Map;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import ru.lukesv.shared.starters.service.codes.ServiceError;

/** Исключение, связанное с сервисной ошибкой. */
@Getter
public final class ServiceException extends RuntimeException {
  // region Fields

  /** Код http запроса. */
  private final int httpStatus;

  /** Сервисная ошибка. */
  private final ServiceError serviceError;

  /** Данные ошибки. */
  private final @Nullable Map<String, Object> errorData;

  // endregion
  // region Constructors

  public ServiceException(int httpStatus, ServiceError serviceError) {

    this(httpStatus, serviceError, null);
  }

  public ServiceException(
      int httpStatus, ServiceError serviceError, @Nullable Map<String, Object> errorData) {
    super(serviceError.getMessageKey());

    this.httpStatus = httpStatus;
    this.serviceError = serviceError;
    this.errorData = errorData;
  }

  // endregion
}
