package ru.lukesv.shared.starters.web.configs;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.web.controlleradvices.ControllerAdviceComponentScan;
import ru.lukesv.shared.starters.web.validations.ValidationComponentScan;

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
