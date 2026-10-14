package ru.lukesv.shared.exceptions;

/**
 * Исключение, связанное с некорректным ответом внешнего сервера на запрос http клиента.
 */
public final class HttpClientResponseValidationException extends Exception {
    //region Constructors

    public HttpClientResponseValidationException(String message) {

        super(message);
    }

    //endregion
}
