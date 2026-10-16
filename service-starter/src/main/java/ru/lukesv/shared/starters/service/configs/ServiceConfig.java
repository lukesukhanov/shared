package ru.lukesv.shared.starters.service.configs;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.service.controlleradvices.ControllerAdviceComponentScan;
import ru.lukesv.shared.starters.service.validations.ValidationComponentScan;

/**
 * Конфигурация сервиса.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(
    basePackageClasses = {
        ControllerAdviceComponentScan.class,
        ValidationComponentScan.class
    }
)
class ServiceConfig { }
