package ru.lukesv.shared.exceptions;

import java.io.Serial;

/** Исключение, связанное с тем, что файл слишком большой. */
public final class FileTooLargeException extends Exception {
  // region Constants

  @Serial private static final long serialVersionUID = 1L;

  // endregion
}
