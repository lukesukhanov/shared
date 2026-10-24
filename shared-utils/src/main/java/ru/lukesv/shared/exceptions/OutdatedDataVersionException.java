package ru.lukesv.shared.exceptions;

import java.io.Serial;

/** Исключение, связанное с устаревшей версией данных. */
public final class OutdatedDataVersionException extends RuntimeException {
  // region Constants

  @Serial private static final long serialVersionUID = 1L;

  // endregion
  // region Public

  @Override
  public OutdatedDataVersionException fillInStackTrace() {
    return this;
  }

  // endregion
}
