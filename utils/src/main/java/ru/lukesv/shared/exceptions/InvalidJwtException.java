package ru.lukesv.shared.exceptions;

/**
 * Исключение, связанное с некорректным форматом JWT.
 */
public final class InvalidJwtException extends Exception {
    //region Constructors

    public InvalidJwtException(Throwable cause) {

        super(cause);
    }

    //endregion
}
