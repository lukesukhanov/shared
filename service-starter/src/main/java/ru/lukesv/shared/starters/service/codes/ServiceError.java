package ru.lukesv.shared.starters.service.codes;

/**
 * Сервисная ошибка.
 */
public interface ServiceError {
    //region Public

    /**
     * @return Код ошибки.
     */
    String getCode();

    /**
     * @return Ключ для текста ошибки.
     */
    String getMessageKey();

    //endregion
}
