package ru.lukesv.shared.starters.service.configs;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.ClassUtils;

class AutoConfigurationImportsTest {
  // region Tests
  // region AutoConfiguration.imports

  @Test
  @DisplayName("Все классы из AutoConfiguration.imports существуют и помечены @AutoConfiguration")
  void autoConfigurationImports_areLoaded_pointToAutoConfigurations() throws Exception {
    ClassLoader classLoader = getClass().getClassLoader();
    List<String> candidates =
        ImportCandidates.load(AutoConfiguration.class, classLoader).getCandidates().stream()
            .filter(name -> name.startsWith("ru.lukesv.shared.starters.service."))
            .toList();

    assertThat(candidates)
        .containsExactlyInAnyOrder(
            "ru.lukesv.shared.starters.service.aspects.OptimisticLockConfig",
            "ru.lukesv.shared.starters.service.configs.LocaleResolverConfig",
            "ru.lukesv.shared.starters.service.configs.MessageSourceConfig",
            "ru.lukesv.shared.starters.service.configs.RestTemplateConfig",
            "ru.lukesv.shared.starters.service.controlleradvices.ExceptionHandlerConfig",
            "ru.lukesv.shared.starters.service.validations.ServiceValidationsConfig");

    for (String candidate : candidates) {
      assertThat(
              AnnotatedElementUtils.hasAnnotation(
                  ClassUtils.forName(candidate, classLoader), AutoConfiguration.class))
          .as(candidate)
          .isTrue();
    }
  }

  // endregion
  // endregion
}
