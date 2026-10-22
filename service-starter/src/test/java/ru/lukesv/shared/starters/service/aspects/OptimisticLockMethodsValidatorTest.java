package ru.lukesv.shared.starters.service.aspects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

class OptimisticLockMethodsValidatorTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(AopAutoConfiguration.class))
          .withBean(OptimisticLockAspect.class)
          .withBean(OptimisticLockMethodsValidator.class);

  // endregion
  // region Test sources

  static class SupportedRepository {
    @OptimisticLock
    public int updateInt() {
      return 1;
    }

    @OptimisticLock
    public long updateLong() {
      return 1L;
    }

    @OptimisticLock
    public Integer updateInteger() {
      return 1;
    }

    @OptimisticLock
    public Long updateBoxedLong() {
      return 1L;
    }
  }

  static class UnsupportedRepository {
    @OptimisticLock
    public void update() {}
  }

  interface UnsupportedRepositoryApi {
    @OptimisticLock
    String update();
  }

  static class UnsupportedRepositoryImpl implements UnsupportedRepositoryApi {
    @Override
    public String update() {
      return "1";
    }
  }

  // endregion
  // region Tests

  @Test
  @DisplayName("Методы с типами возврата int, long, Integer и Long не мешают старту контекста")
  void postProcessAfterInitialization_returnTypesAreSupported_contextStarts() {
    contextRunner
        .withBean(SupportedRepository.class)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  @DisplayName("Метод класса с неподдерживаемым типом возврата не даёт контексту подняться")
  void postProcessAfterInitialization_classMethodReturnTypeIsUnsupported_contextFails() {
    contextRunner
        .withBean(UnsupportedRepository.class)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("UnsupportedRepository.update()"));
  }

  @Test
  @DisplayName("Метод интерфейса с неподдерживаемым типом возврата не даёт контексту подняться")
  void postProcessAfterInitialization_interfaceMethodReturnTypeIsUnsupported_contextFails() {
    contextRunner
        .withBean(UnsupportedRepositoryImpl.class)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("UnsupportedRepositoryImpl.update()"));
  }

  // endregion
}
