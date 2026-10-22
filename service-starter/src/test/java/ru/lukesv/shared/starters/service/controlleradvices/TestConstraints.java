package ru.lukesv.shared.starters.service.controlleradvices;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import jakarta.validation.constraintvalidation.SupportedValidationTarget;
import jakarta.validation.constraintvalidation.ValidationTarget;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Ограничения уровня класса и на несколько параметров для тестов перехватчика исключений. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class TestConstraints {
  // region Test sources

  /** Пара значений, которые должны различаться. */
  @DifferentValues
  record Pair(String first, String second) {}

  /** Ограничение уровня класса: значения пары различаются. */
  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.RUNTIME)
  @Constraint(validatedBy = DifferentValuesValidator.class)
  @interface DifferentValues {
    String message() default "values must be different";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
  }

  public static class DifferentValuesValidator
      implements ConstraintValidator<DifferentValues, Pair> {
    @Override
    public boolean isValid(Pair pair, ConstraintValidatorContext context) {
      return !pair.first().equals(pair.second());
    }
  }

  /** Ограничение на несколько параметров: первый параметр не больше второго. */
  @Target(ElementType.METHOD)
  @Retention(RetentionPolicy.RUNTIME)
  @Constraint(validatedBy = OrderedParamsValidator.class)
  @interface OrderedParams {
    String message() default "from must not be greater than to";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
  }

  @SupportedValidationTarget(ValidationTarget.PARAMETERS)
  public static class OrderedParamsValidator
      implements ConstraintValidator<OrderedParams, Object[]> {
    @Override
    public boolean isValid(Object[] params, ConstraintValidatorContext context) {
      return (int) params[0] <= (int) params[1];
    }
  }

  // endregion
}
