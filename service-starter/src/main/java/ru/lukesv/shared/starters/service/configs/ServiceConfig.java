package ru.lukesv.shared.starters.service.configs;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.service.controlleradvices.ServiceControllerAdviceComponentScan;
import ru.lukesv.shared.starters.service.validations.ValidationComponentScan;

/**
 * Конфигурация сервиса.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(
    basePackageClasses = {
        ServiceControllerAdviceComponentScan.class,
        ValidationComponentScan.class
    }
)
class ServiceConfig { }
