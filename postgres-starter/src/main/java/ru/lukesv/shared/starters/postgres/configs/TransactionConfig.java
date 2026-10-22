package ru.lukesv.shared.starters.postgres.configs;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.AbstractTransactionManagementConfiguration;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import ru.lukesv.shared.constants.AdviceOrders;

/**
 * Конфигурация транзакций. Повторяет конфигурацию Spring Boot, но задаёт порядок транзакционного
 * advice {@link AdviceOrders#TRANSACTION}, чтобы транзакции оборачивали остальные аспекты.
 */
@AutoConfiguration(
    after = DataSourceTransactionManagerAutoConfiguration.class,
    before = TransactionAutoConfiguration.class)
@ConditionalOnBean(TransactionManager.class)
@ConditionalOnMissingBean(AbstractTransactionManagementConfiguration.class)
class TransactionConfig {
  // region Configs

  /** Транзакции через JDK прокси. */
  @Configuration(proxyBeanMethods = false)
  @EnableTransactionManagement(proxyTargetClass = false, order = AdviceOrders.TRANSACTION)
  @ConditionalOnBooleanProperty(name = "spring.aop.proxy-target-class", havingValue = false)
  static class JdkDynamicAutoProxyConfig {}

  /** Транзакции через CGLIB прокси. */
  @Configuration(proxyBeanMethods = false)
  @EnableTransactionManagement(proxyTargetClass = true, order = AdviceOrders.TRANSACTION)
  @ConditionalOnBooleanProperty(name = "spring.aop.proxy-target-class", matchIfMissing = true)
  static class CglibAutoProxyConfig {}

  // endregion
}
