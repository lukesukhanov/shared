package ru.lukesv.shared.starters.service.validations;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ServiceValidationsConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(ServiceValidationsConfig.class));

  // endregion
  // region Tests
  // region serviceValidations()

  @Test
  @DisplayName("Автоконфигурация создаёт бин ServiceValidations")
  void serviceValidations_userBeanIsMissing_createsBean() {
    contextRunner.run(context -> assertThat(context).hasSingleBean(ServiceValidations.class));
  }

  @Test
  @DisplayName("Если в контексте уже есть ServiceValidations, автоконфигурация свой не создаёт")
  void serviceValidations_userBeanExists_backsOff() {
    ServiceValidations userServiceValidations = new ServiceValidations();

    contextRunner
        .withBean(ServiceValidations.class, () -> userServiceValidations)
        .run(
            context -> {
              assertThat(context).hasSingleBean(ServiceValidations.class);
              assertThat(context.getBean(ServiceValidations.class))
                  .isSameAs(userServiceValidations);
            });
  }

  // endregion
  // endregion
}
