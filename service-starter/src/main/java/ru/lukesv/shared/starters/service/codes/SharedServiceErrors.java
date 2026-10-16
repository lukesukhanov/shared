package ru.lukesv.shared.starters.service.codes;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Общие сервисные ошибки.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum SharedServiceErrors implements ServiceError {
    //region Enum constants
    //region 001.0000 Http request

    /**
     * Устаревшая версия данных.
     */
    OUTDATED_DATA_VERSION("001.0001", "http.request.outdatedDataVersion"),

    /**
     * Некорректный формат запроса.
     */
    INCORRECT_REQUEST_FORMAT("001.0002", "http.request.incorrectFormat"),

    /**
     * Отсутствует обязательный параметр запроса.
     */
    REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED("001.0003", "http.request.requiredParamNotSpecified"),

    /**
     * Параметры запроса заданы некорректно.
     */
    INCORRECT_REQUEST_PARAMETERS("001.0004", "http.request.incorrectParams"),

    /**
     * В параметре запроса передана строка, состоящая из одних пробельных символов.
     */
    BLANK_STRING_PARAMETER("001.0005", "http.request.blankParam");

    //endregion
    //endregion
    //region Fields

    /**
     * Код ошибки.
     */
    private final String code;

    /**
     * Ключ для текста ошибки.
     */
    private final String messageKey;

    //endregion
}
