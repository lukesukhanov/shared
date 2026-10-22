package ru.lukesv.shared.starters.service.aspects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ru.lukesv.shared.constants.AdviceOrders;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

/**
 * Аспект для использования оптимистического лока через аннотацию. Выполняется внутри транзакции,
 * чтобы {@link OutdatedDataVersionException} откатывал её.
 */
@Aspect
@Order(AdviceOrders.OPTIMISTIC_LOCK)
@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class OptimisticLockAspect {
  // region Pointcuts

  /** Перехватывает методы, помеченные аннотацией {@link OptimisticLock}. */
  @Pointcut("@annotation(ru.lukesv.shared.starters.service.annotations.OptimisticLock)")
  private void optimisticLockAnnotatedMethodPointcut() {}

  // endregion
  // region Advices

  /**
   * Проверяет оптимистический лок для перехваченного метода. Тип возврата аннотированных методов
   * проверяется при старте в {@link OptimisticLockMethodsValidator}.
   *
   * @param joinPoint Перехваченный метод.
   * @return Возвращаемое значение метода.
   * @throws IllegalStateException Если метод вернул {@code null}.
   * @throws OutdatedDataVersionException Если аннотированный метод вернул 0.
   */
  @Around("optimisticLockAnnotatedMethodPointcut()")
  private Object checkOptimisticLockAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
    Object returnedValue = joinPoint.proceed();

    if (!(returnedValue instanceof Number number)) {
      throw new IllegalStateException(
          "Method %s annotated with @OptimisticLock returned %s"
              .formatted(joinPoint.getSignature(), returnedValue));
    }

    if (number.longValue() == 0L) {
      throw new OutdatedDataVersionException();
    }

    return returnedValue;
  }

  // endregion
}
