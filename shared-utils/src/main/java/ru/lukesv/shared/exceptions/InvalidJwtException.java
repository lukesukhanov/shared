package ru.lukesv.shared.exceptions;

import java.io.Serial;

/** Исключение, связанное с тем, что JWT не прошёл проверку. */
public final class InvalidJwtException extends Exception {
  // region Constants

  @Serial private static final long serialVersionUID = 1L;

  // endregion
  // region Constructors

  public InvalidJwtException(Throwable cause) {
    super(cause);
  }

  // endregion
}
