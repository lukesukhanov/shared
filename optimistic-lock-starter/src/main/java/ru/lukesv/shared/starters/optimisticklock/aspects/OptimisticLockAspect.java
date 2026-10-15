package ru.lukesv.shared.starters.optimisticklock.aspects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.optimisticklock.annotations.OptimisticLock;

import java.util.Set;

/**
 * Аспект для использования оптимистического лока через аннотацию.
 */
@Aspect
@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class OptimisticLockAspect {
    //region Pointcuts

    /**
     * Перехватывает public int методы, помеченные аннотацией {@link OptimisticLock}.
     */
    @Pointcut("@annotation(ru.lukesv.shared.starters.optimisticklock.annotations.OptimisticLock)")
    private void optimisticLockAnnotatedMethodPointcut() {}

    //endregion
    //region Advices

    /**
     * Проверяет оптимистический лок для перехваченного метода.
     *
     * @param joinPoint Перехваченный метод.
     *
     * @return Возвращаемое значение метода.
     *
     * @throws IllegalStateException Если аннотация {@link OptimisticLock} применена к неподходящему методу.
     * @throws OutdatedDataVersionException Если аннотированный метод вернул 0.
     */
    @Around("optimisticLockAnnotatedMethodPointcut()")
    private Object checkOptimisticLockAdvice(ProceedingJoinPoint joinPoint) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Class<?> returnType = methodSignature.getReturnType();

        if (!Set.of(int.class, long.class).contains(returnType)) {

            throw new IllegalStateException(
                "Annotation @OptimisticLock is applied to method %s with unsupported return type %s"
                    .formatted(methodSignature, returnType)
            );
        }

        Object returnedValue = joinPoint.proceed();

        boolean returnedValueEqualsToZero =
            (returnType == int.class && (int) returnedValue == 0)
            || (returnType == long.class && (long) returnedValue == 0L);

        if (returnedValueEqualsToZero) {

            throw new OutdatedDataVersionException();
        }

        return returnedValue;
    }

    //endregion
}
