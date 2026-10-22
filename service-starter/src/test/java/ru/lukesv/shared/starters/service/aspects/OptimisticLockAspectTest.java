package ru.lukesv.shared.starters.service.aspects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

class OptimisticLockAspectTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(AopAutoConfiguration.class))
          .withBean(OptimisticLockAspect.class)
          .withBean(TestRepository.class);

  // endregion
  // region Test sources

  static class TestRepository {
    @OptimisticLock
    public int updateInt(int updatedRows) {
      return updatedRows;
    }

    @OptimisticLock
    public @Nullable Long updateLong(@Nullable Long updatedRows) {
      return updatedRows;
    }
  }

  // endregion
  // region Tests

  @Test
  @DisplayName("Ненулевое количество изменённых строк возвращается без изменений")
  void checkOptimisticLockAdvice_rowsAreUpdated_returnsValue() {
    contextRunner.run(
        context -> {
          TestRepository repository = context.getBean(TestRepository.class);

          assertThat(repository.updateInt(1)).isEqualTo(1);
          assertThat(repository.updateLong(2L)).isEqualTo(2L);
        });
  }

  @Test
  @DisplayName("Ноль изменённых строк приводит к OutdatedDataVersionException")
  void checkOptimisticLockAdvice_noRowsAreUpdated_throwsOutdatedDataVersion() {
    contextRunner.run(
        context -> {
          TestRepository repository = context.getBean(TestRepository.class);

          assertThatThrownBy(() -> repository.updateInt(0))
              .isInstanceOf(OutdatedDataVersionException.class);
          assertThatThrownBy(() -> repository.updateLong(0L))
              .isInstanceOf(OutdatedDataVersionException.class);
        });
  }

  @Test
  @DisplayName("Возврат null приводит к IllegalStateException")
  void checkOptimisticLockAdvice_methodReturnsNull_throwsIllegalState() {
    contextRunner.run(
        context ->
            assertThatThrownBy(() -> context.getBean(TestRepository.class).updateLong(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("updateLong"));
  }

  // endregion
}
