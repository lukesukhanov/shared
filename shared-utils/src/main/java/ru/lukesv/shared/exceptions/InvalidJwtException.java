package ru.lukesv.shared.exceptions;

/** Исключение, вылетающее, если JWT не прошёл проверку. */
public final class InvalidJwtException extends Exception {
  // region Constructors

  public InvalidJwtException(Throwable cause) {
    super(cause);
  }

  // endregion
}
