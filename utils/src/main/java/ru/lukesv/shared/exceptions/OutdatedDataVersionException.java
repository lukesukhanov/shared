package ru.lukesv.shared.exceptions;

/**
 * Исключение, связанное с устаревшей версией данных.
 */
public final class OutdatedDataVersionException extends RuntimeException {
    //region Public

    @Override
    public OutdatedDataVersionException fillInStackTrace() {

        return this;
    }

    //endregion
}
