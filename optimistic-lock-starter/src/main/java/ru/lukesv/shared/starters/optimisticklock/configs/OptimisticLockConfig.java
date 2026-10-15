package ru.lukesv.shared.starters.optimisticklock.configs;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.optimisticklock.aspects.OptimisticLockAspectComponentScan;

/**
 * Конфигурация для работы с оптимистическим локом.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(
    basePackageClasses = {
        OptimisticLockAspectComponentScan.class,
    }
)
class OptimisticLockConfig { }
