package ru.lukesv.shared.exceptions;

/** Исключение, связанное с тем, что JWT не прошёл проверку. */
public final class InvalidJwtException extends Exception {
  // region Constructors

  public InvalidJwtException(Throwable cause) {
    super(cause);
  }

  // endregion
}
