package ru.lukesv.shared.exceptions;

import java.io.Serial;

/** Исключение, связанное с некорректным ответом внешнего сервера на запрос http клиента. */
public final class HttpClientResponseValidationException extends Exception {
  // region Constants

  @Serial private static final long serialVersionUID = 1L;

  // endregion
  // region Constructors

  public HttpClientResponseValidationException(String message) {
    super(message);
  }

  // endregion
}
