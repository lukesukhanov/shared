package ru.lukesv.shared.starters.service.aspects;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

/** Конфигурация оптимистического лока через аннотацию {@link OptimisticLock}. */
@AutoConfiguration
class OptimisticLockConfig {
  // region Configs

  /**
   * Настраивает аспект оптимистического лока.
   *
   * @return Аспект оптимистического лока.
   */
  @Bean
  OptimisticLockAspect optimisticLockAspect() {
    return new OptimisticLockAspect();
  }

  /**
   * Настраивает проверку методов, помеченных аннотацией {@link OptimisticLock}. Метод статический,
   * чтобы создание {@link org.springframework.beans.factory.config.BeanPostProcessor} не требовало
   * раннего создания конфигурации.
   *
   * @return Проверка методов.
   */
  @Bean
  static OptimisticLockMethodsValidator optimisticLockMethodsValidator() {
    return new OptimisticLockMethodsValidator();
  }

  // endregion
}
