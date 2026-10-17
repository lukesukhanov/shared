package ru.lukesv.shared.starters.service.configs;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.service.aspects.ServiceAspectComponentScan;
import ru.lukesv.shared.starters.service.controlleradvices.ServiceControllerAdviceComponentScan;
import ru.lukesv.shared.starters.service.validations.ServiceValidationComponentScan;

/**
 * Конфигурация сервиса.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(
    basePackageClasses = {
        ServiceAspectComponentScan.class,
        ServiceControllerAdviceComponentScan.class,
        ServiceValidationComponentScan.class
    }
)
class ServiceConfig { }
