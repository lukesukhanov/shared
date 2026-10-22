package ru.lukesv.shared.starters.service.configs;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.client.RestTemplate;

class RestTemplateConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(RestTemplateConfig.class))
          .withBean(RestTemplateBuilder.class, RestTemplateBuilder::new);

  // endregion
  // region Tests
  // region restTemplate(RestTemplateBuilder)

  @Test
  @DisplayName("RestTemplate создаётся из RestTemplateBuilder")
  void restTemplate_builderExists_createsBean() {
    contextRunner.run(context -> assertThat(context).hasSingleBean(RestTemplate.class));
  }

  @Test
  @DisplayName("Если в контексте уже есть RestTemplate, автоконфигурация свой не создаёт")
  void restTemplate_userBeanExists_backsOff() {
    RestTemplate userRestTemplate = new RestTemplate();

    contextRunner
        .withBean(RestTemplate.class, () -> userRestTemplate)
        .run(
            context -> {
              assertThat(context).hasSingleBean(RestTemplate.class);
              assertThat(context.getBean(RestTemplate.class)).isSameAs(userRestTemplate);
            });
  }

  @Test
  @DisplayName(
      "Без RestTemplateBuilder автоконфигурация не создаёт RestTemplate и не ломает контекст")
  void restTemplate_builderIsMissing_backsOff() {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(RestTemplateConfig.class))
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              assertThat(context).doesNotHaveBean(RestTemplate.class);
            });
  }

  // endregion
  // endregion
}
