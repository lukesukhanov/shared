package ru.lukesv.shared.starters.service.configs;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import ru.lukesv.shared.starters.service.aspects.ServiceAspectComponentScan;
import ru.lukesv.shared.starters.service.controlleradvices.ServiceControllerAdviceComponentScan;
import ru.lukesv.shared.starters.service.validations.ServiceValidationComponentScan;

/** Конфигурация сервиса. */
@AutoConfiguration
@ComponentScan(
    basePackageClasses = {
      ServiceAspectComponentScan.class,
      ServiceControllerAdviceComponentScan.class,
      ServiceValidationComponentScan.class
    })
class ServiceConfig {}
