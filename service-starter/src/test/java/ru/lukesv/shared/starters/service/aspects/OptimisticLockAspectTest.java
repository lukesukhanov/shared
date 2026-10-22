package ru.lukesv.shared.starters.service.aspects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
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
          .withConfiguration(
              AutoConfigurations.of(AopAutoConfiguration.class, OptimisticLockConfig.class))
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

  static class BaseRepository {
    @OptimisticLock
    public int update(int updatedRows) {
      return updatedRows;
    }
  }

  static class InheritingRepository extends BaseRepository {}

  /** Интерфейс бина, который сам является JDK прокси, как репозитории Spring Data. */
  public interface ProxyRepositoryApi {
    @OptimisticLock
    int update(int updatedRows);
  }

  static ProxyRepositoryApi createJdkProxyRepository() {
    return (ProxyRepositoryApi)
        Proxy.newProxyInstance(
            ProxyRepositoryApi.class.getClassLoader(),
            new Class<?>[] {ProxyRepositoryApi.class},
            (proxy, method, args) ->
                switch (method.getName()) {
                  case "update" -> args[0];
                  case "hashCode" -> System.identityHashCode(proxy);
                  case "equals" -> proxy == args[0];
                  default -> "ProxyRepositoryApi";
                });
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

  @Test
  @DisplayName("Аннотированный метод родителя, который не переопределён, перехватывается")
  void checkOptimisticLockAdvice_annotatedMethodIsInherited_throwsOutdatedDataVersion() {
    contextRunner
        .withBean(InheritingRepository.class)
        .run(
            context ->
                assertThatThrownBy(() -> context.getBean(InheritingRepository.class).update(0))
                    .isInstanceOf(OutdatedDataVersionException.class));
  }

  @Test
  @DisplayName("Метод интерфейса бина, который сам является JDK прокси, перехватывается")
  void checkOptimisticLockAdvice_beanIsJdkProxy_throwsOutdatedDataVersion() {
    contextRunner
        .withBean(
            "jdkProxyRepository",
            ProxyRepositoryApi.class,
            OptimisticLockAspectTest::createJdkProxyRepository)
        .run(
            context -> {
              ProxyRepositoryApi repository = context.getBean(ProxyRepositoryApi.class);

              assertThat(repository.update(1)).isEqualTo(1);
              assertThatThrownBy(() -> repository.update(0))
                  .isInstanceOf(OutdatedDataVersionException.class);
            });
  }

  // endregion
}
