package ru.lukesv.shared.starters.service.aspects;

import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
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

  /** Перехватывает public int методы, помеченные аннотацией {@link OptimisticLock}. */
  @Pointcut("@annotation(ru.lukesv.shared.starters.service.annotations.OptimisticLock)")
  private void optimisticLockAnnotatedMethodPointcut() {}

  // endregion
  // region Advices

  /**
   * Проверяет оптимистический лок для перехваченного метода.
   *
   * @param joinPoint Перехваченный метод.
   * @return Возвращаемое значение метода.
   * @throws IllegalStateException Если аннотация {@link OptimisticLock} применена к неподходящему
   *     методу.
   * @throws OutdatedDataVersionException Если аннотированный метод вернул 0.
   */
  @Around("optimisticLockAnnotatedMethodPointcut()")
  private Object checkOptimisticLockAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
    MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
    Class<?> returnType = methodSignature.getReturnType();

    if (!Set.of(int.class, Integer.class, long.class, Long.class).contains(returnType)) {
      throw new IllegalStateException(
          "Annotation @OptimisticLock is applied to method %s with unsupported return type %s"
              .formatted(methodSignature, returnType));
    }

    Object returnedValue = joinPoint.proceed();
    boolean returnedValueEqualsToZero =
        (Set.of(int.class, Integer.class).contains(returnType) && (int) returnedValue == 0)
            || (Set.of(long.class, Long.class).contains(returnType) && (long) returnedValue == 0L);

    if (returnedValueEqualsToZero) {
      throw new OutdatedDataVersionException();
    }

    return returnedValue;
  }

  // endregion
}
