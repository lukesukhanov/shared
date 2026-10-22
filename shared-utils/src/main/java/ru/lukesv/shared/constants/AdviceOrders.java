package ru.lukesv.shared.constants;

/**
 * Порядок применения AOP advice. Чем меньше значение, тем раньше advice применяется, то есть тем
 * дальше он от вызываемого метода.
 */
public interface AdviceOrders {
  // region Constants

  /**
   * Транзакции. Должны оборачивать {@link #OPTIMISTIC_LOCK}, чтобы его исключение их откатывало.
   */
  int TRANSACTION = Integer.MAX_VALUE - 100;

  /** Проверка оптимистического лока. Выполняется внутри транзакции. */
  int OPTIMISTIC_LOCK = Integer.MAX_VALUE;

  // endregion
}
