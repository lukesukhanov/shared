package ru.lukesv.shared.starters.service.codes;

import java.io.Serializable;

/** Сервисная ошибка. */
public interface ServiceError extends Serializable {
  // region Public

  /**
   * Возвращает код ошибки.
   *
   * @return Код ошибки.
   */
  String getCode();

  /**
   * Возвращает ключ для текста ошибки в бандле сообщений.
   *
   * @return Ключ для текста ошибки.
   */
  String getMessageKey();

  // endregion
}
