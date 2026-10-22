package ru.lukesv.shared.starters.service.aspects;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;
import ru.lukesv.shared.starters.service.aspects.TestRepositories.BaseRepository;
import ru.lukesv.shared.starters.service.aspects.TestRepositories.InheritingRepository;
import ru.lukesv.shared.starters.service.aspects.TestRepositories.ProxyRepositoryApi;

class OptimisticLockMethodsValidatorTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(AopAutoConfiguration.class, OptimisticLockConfig.class));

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

  static class PrivateMethodRepository {
    public int update() {
      return doUpdate();
    }

    @OptimisticLock
    private int doUpdate() {
      return 1;
    }
  }

  static class FinalMethodRepository {
    @OptimisticLock
    public final int update() {
      return 1;
    }
  }

  static class StaticMethodRepository {
    @OptimisticLock
    public static int update() {
      return 1;
    }
  }

  static class OverridingRepository extends BaseRepository {
    @Override
    public int update(int updatedRows) {
      return updatedRows;
    }
  }

  interface UnsupportedRepositoryApi {
    @OptimisticLock
    int update();
  }

  static class UnsupportedRepositoryImpl implements UnsupportedRepositoryApi {
    @Override
    public int update() {
      return 1;
    }
  }

  static Stream<Arguments> notInterceptedMethods() {
    return Stream.of(
        Arguments.of(PrivateMethodRepository.class, "private and static methods"),
        Arguments.of(FinalMethodRepository.class, "final methods"),
        Arguments.of(StaticMethodRepository.class, "private and static methods"));
  }

  // endregion
  // region Tests
  // region postProcessAfterInitialization(Object, String)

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
  @DisplayName("Аннотация на методе интерфейса не даёт контексту подняться")
  void postProcessAfterInitialization_annotationIsOnInterfaceMethod_contextFails() {
    contextRunner
        .withBean(UnsupportedRepositoryImpl.class)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("UnsupportedRepositoryImpl.update()")
                    .hasMessageContaining("annotation must be declared on this method"));
  }

  @Test
  @DisplayName("Аннотация на переопределённом методе родителя не даёт контексту подняться")
  void postProcessAfterInitialization_annotatedMethodIsOverridden_contextFails() {
    contextRunner
        .withBean(OverridingRepository.class)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("OverridingRepository.update(int)")
                    .hasMessageContaining("annotation must be declared on this method"));
  }

  @Test
  @DisplayName("Аннотированный метод родителя, который не переопределён, не мешает старту")
  void postProcessAfterInitialization_annotatedMethodIsInherited_contextStarts() {
    contextRunner
        .withBean(InheritingRepository.class)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @Test
  @DisplayName("Аннотация на методе интерфейса JDK прокси не мешает старту")
  void postProcessAfterInitialization_beanIsJdkProxy_contextStarts() {
    contextRunner
        .withBean(
            "jdkProxyRepository",
            ProxyRepositoryApi.class,
            TestRepositories::createJdkProxyRepository)
        .run(context -> assertThat(context).hasNotFailed());
  }

  @ParameterizedTest
  @MethodSource("notInterceptedMethods")
  @DisplayName("Метод, который AOP прокси не перехватывает, не даёт контексту подняться")
  void postProcessAfterInitialization_methodIsNotIntercepted_contextFails(
      Class<?> repositoryType, String expectedMessage) {
    contextRunner
        .withBean(repositoryType)
        .run(
            context ->
                assertThat(context)
                    .getFailure()
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining(repositoryType.getSimpleName())
                    .hasMessageContaining(expectedMessage));
  }

  // endregion
  // endregion
}
