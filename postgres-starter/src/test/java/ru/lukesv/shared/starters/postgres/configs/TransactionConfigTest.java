package ru.lukesv.shared.starters.postgres.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.Serial;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.BeanFactoryTransactionAttributeSourceAdvisor;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import ru.lukesv.shared.constants.AdviceOrders;

class TransactionConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  AopAutoConfiguration.class,
                  TransactionConfig.class,
                  TransactionAutoConfiguration.class))
          .withUserConfiguration(TestConfig.class);

  // endregion
  // region Tests

  @Test
  @DisplayName("Транзакционный advisor получает порядок AdviceOrders.TRANSACTION")
  void transactionAdvisor_transactionManagerExists_hasConfiguredOrder() {
    contextRunner.run(
        context -> {
          assertThat(context).hasNotFailed();
          assertThat(context.getBean(BeanFactoryTransactionAttributeSourceAdvisor.class).getOrder())
              .isEqualTo(AdviceOrders.TRANSACTION);
        });
  }

  @Test
  @DisplayName("Исключение аспекта с порядком OPTIMISTIC_LOCK откатывает транзакцию метода")
  void transactionalMethod_innerAspectThrows_rollsBack() {
    contextRunner.run(
        context -> {
          RecordingTransactionManager transactionManager =
              context.getBean(RecordingTransactionManager.class);

          assertThatThrownBy(() -> context.getBean(TestService.class).update())
              .isInstanceOf(IllegalStateException.class);
          assertThat(transactionManager.commits).isZero();
          assertThat(transactionManager.rollbacks).isEqualTo(1);
        });
  }

  @Test
  @DisplayName("Без TransactionManager конфигурация транзакций не применяется")
  void transactionConfig_transactionManagerIsMissing_backsOff() {
    new ApplicationContextRunner()
        .withConfiguration(
            AutoConfigurations.of(TransactionConfig.class, TransactionAutoConfiguration.class))
        .run(
            context ->
                assertThat(context)
                    .doesNotHaveBean(BeanFactoryTransactionAttributeSourceAdvisor.class));
  }

  // endregion
  // region Test sources

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @interface FailOnZero {}

  @Aspect
  @Order(AdviceOrders.OPTIMISTIC_LOCK)
  static class FailOnZeroAspect {
    @Around(
        "@annotation(ru.lukesv.shared.starters.postgres.configs.TransactionConfigTest.FailOnZero)")
    Object failOnZero(ProceedingJoinPoint joinPoint) throws Throwable {
      Object returnedValue = joinPoint.proceed();

      if ((int) returnedValue == 0) {
        throw new IllegalStateException("Zero rows updated");
      }

      return returnedValue;
    }
  }

  static class TestService {
    @Transactional
    @FailOnZero
    public int update() {
      return 0;
    }
  }

  static class RecordingTransactionManager extends AbstractPlatformTransactionManager {
    @Serial private static final long serialVersionUID = 1L;

    int commits;
    int rollbacks;

    @Override
    protected Object doGetTransaction() {
      return new Object();
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {}

    @Override
    protected void doCommit(DefaultTransactionStatus status) {
      commits++;
    }

    @Override
    protected void doRollback(DefaultTransactionStatus status) {
      rollbacks++;
    }
  }

  @Configuration(proxyBeanMethods = false)
  static class TestConfig {
    @Bean
    RecordingTransactionManager transactionManager() {
      return new RecordingTransactionManager();
    }

    @Bean
    FailOnZeroAspect failOnZeroAspect() {
      return new FailOnZeroAspect();
    }

    @Bean
    TestService testService() {
      return new TestService();
    }
  }

  // endregion
}
