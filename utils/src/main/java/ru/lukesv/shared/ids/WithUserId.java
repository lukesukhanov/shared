package ru.lukesv.shared.ids;

import java.util.UUID;

/**
 * Модель с ID пользователя.
 */
public interface WithUserId {
    //region Public

    /**
     * Возвращает ID пользователя.
     *
     * @return ID пользователя.
     */
    UUID getUserId();

    //endregion
}
