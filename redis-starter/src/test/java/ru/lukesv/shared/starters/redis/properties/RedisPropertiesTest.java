package ru.lukesv.shared.starters.redis.properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

class RedisPropertiesTest {
  // region Constants

  private static final String PREFIX = "ru.lukesv.shared.redis.";

  private static final Map<String, String> VALID_PROPERTIES =
      Map.of(
          "host", "127.0.0.1",
          "port", "6379",
          "database", "3",
          "user", "test",
          "password", "12345678");

  // endregion
  // region Test sources

  private static Stream<Arguments> invalidPropertyValues() {
    return Stream.of(
        arguments("host", ""),
        arguments("host", " "),
        arguments("port", "0"),
        arguments("port", "-1"),
        arguments("port", "65536"),
        arguments("database", "-1"),
        arguments("user", ""),
        arguments("user", " "),
        arguments("password", ""),
        arguments("password", " "));
  }

  private static Stream<Arguments> boundaryPropertyValues() {
    return Stream.of(
        arguments("port", "1"),
        arguments("port", "65535"),
        arguments("database", "0"),
        arguments("database", "100"));
  }

  // endregion
  // region Helpers

  private static ApplicationContextRunner contextRunner(Map<String, String> properties) {
    return new ApplicationContextRunner()
        .withUserConfiguration(RedisPropertiesTestConfig.class)
        .withPropertyValues(
            properties.entrySet().stream()
                .map(entry -> PREFIX + entry.getKey() + "=" + entry.getValue())
                .toArray(String[]::new));
  }

  private static Map<String, String> with(String property, String value) {
    Map<String, String> properties = new HashMap<>(VALID_PROPERTIES);
    properties.put(property, value);
    return properties;
  }

  private static Map<String, String> without(String property) {
    Map<String, String> properties = new HashMap<>(VALID_PROPERTIES);
    properties.remove(property);
    return properties;
  }

  // endregion
  // region Tests

  @Test
  @DisplayName("Свойства с префиксом ru.lukesv.shared.redis привязываются к полям RedisProperties")
  void bind_propertiesAreValid_bindsAllFields() {
    contextRunner(VALID_PROPERTIES)
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              RedisProperties redisProperties = context.getBean(RedisProperties.class);
              assertThat(redisProperties.getHost()).isEqualTo("127.0.0.1");
              assertThat(redisProperties.getPort()).isEqualTo(6379);
              assertThat(redisProperties.getDatabase()).isEqualTo(3);
              assertThat(redisProperties.getUser()).isEqualTo("test");
              assertThat(redisProperties.getPassword()).isEqualTo("12345678");
            });
  }

  @Test
  @DisplayName("Если номер БД не задан, используется БД 0")
  void bind_databaseIsMissing_databaseIsZero() {
    contextRunner(without("database"))
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              assertThat(context.getBean(RedisProperties.class).getDatabase()).isZero();
            });
  }

  @ParameterizedTest
  @ValueSource(strings = {"host", "port", "user", "password"})
  @DisplayName("Контекст не поднимается, если не задано обязательное свойство")
  void bind_requiredPropertyIsMissing_failsWithValidationError(String property) {
    contextRunner(without(property))
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .rootCause()
                  .isInstanceOf(BindValidationException.class)
                  .hasMessageContaining(PREFIX + property);
            });
  }

  @ParameterizedTest
  @MethodSource("invalidPropertyValues")
  @DisplayName("Контекст не поднимается, если значение свойства не проходит валидацию")
  void bind_propertyValueIsInvalid_failsWithValidationError(String property, String value) {
    contextRunner(with(property, value))
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .rootCause()
                  .isInstanceOf(BindValidationException.class)
                  .hasMessageContaining(PREFIX + property);
            });
  }

  @ParameterizedTest
  @MethodSource("boundaryPropertyValues")
  @DisplayName("Граничные допустимые значения проходят валидацию")
  void bind_propertyValueIsOnBoundary_bindsSuccessfully(String property, String value) {
    contextRunner(with(property, value)).run(context -> assertThat(context).hasNotFailed());
  }

  @ParameterizedTest
  @ValueSource(strings = {"port", "database"})
  @DisplayName("Контекст не поднимается, если числовое свойство задано не числом")
  void bind_numericPropertyIsNotNumber_failsWithBindError(String property) {
    contextRunner(with(property, "abc"))
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .cause()
                  .isInstanceOf(BindException.class)
                  .hasMessageContaining(PREFIX + property);
            });
  }

  // endregion
  // region Configs

  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties(RedisProperties.class)
  static class RedisPropertiesTestConfig {}

  // endregion
}
