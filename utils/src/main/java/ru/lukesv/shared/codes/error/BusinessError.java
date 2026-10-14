package ru.lukesv.shared.codes.error;

/**
 * Ошибка бизнес-логики.
 */
public interface BusinessError {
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
