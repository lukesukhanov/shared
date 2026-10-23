package ru.lukesv.shared.starters.s3.properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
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

class S3ClientPropertiesTest {
  // region Constants

  private static final String PREFIX = "ru.lukesv.s3.";

  private static final Pattern KEBAB_CASE_SEPARATOR = Pattern.compile("-(\\w)");

  private static final Map<String, String> VALID_PROPERTIES =
      Map.of(
          "server-url", "http://127.0.0.1:9000",
          "access-key", "admin",
          "secret-key", "12345678",
          "region", "ru-1",
          "connection-timeout", "5s",
          "max-connections", "100",
          "connection-acquisition-timeout", "10s",
          "api-call-timeout", "5m",
          "api-call-attempt-timeout", "1m",
          "socket-timeout", "1m");

  // endregion
  // region Test sources

  private static Stream<Arguments> invalidPropertyValues() {
    return Stream.of(
        arguments("server-url", ""),
        arguments("server-url", " "),
        arguments("server-url", "127.0.0.1:9000"),
        arguments("server-url", "not a url"),
        arguments("access-key", ""),
        arguments("access-key", " "),
        arguments("secret-key", ""),
        arguments("secret-key", " "),
        arguments("region", ""),
        arguments("region", " "),
        arguments("max-connections", "0"),
        arguments("max-connections", "-1"),
        arguments("connection-timeout", "0s"),
        arguments("connection-timeout", "-1s"),
        arguments("connection-acquisition-timeout", "0s"),
        arguments("connection-acquisition-timeout", "-1s"),
        arguments("api-call-timeout", "0s"),
        arguments("api-call-timeout", "-1s"),
        arguments("api-call-attempt-timeout", "0s"),
        arguments("api-call-attempt-timeout", "-1s"),
        arguments("socket-timeout", "0s"),
        arguments("socket-timeout", "-1s"));
  }

  private static Stream<Arguments> boundaryPropertyValues() {
    return Stream.of(
        arguments("server-url", "https://s3.example.com"),
        arguments("max-connections", "1"),
        arguments("connection-timeout", "1ms"),
        arguments("connection-acquisition-timeout", "1ms"),
        arguments("api-call-attempt-timeout", "1ms"),
        arguments("socket-timeout", "1ms"));
  }

  // endregion
  // region Helpers

  private static ApplicationContextRunner contextRunner(Map<String, String> properties) {
    return new ApplicationContextRunner()
        .withUserConfiguration(S3ClientPropertiesTestConfig.class)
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

  /** Возвращает имя поля, к которому привязывается свойство в kebab-case. */
  private static String fieldName(String property) {
    return KEBAB_CASE_SEPARATOR
        .matcher(property)
        .replaceAll(match -> match.group(1).toUpperCase(Locale.ROOT));
  }

  // endregion
  // region Tests

  @Test
  @DisplayName("Свойства с префиксом ru.lukesv.s3 привязываются к полям S3ClientProperties")
  void bind_propertiesAreValid_bindsAllFields() {
    contextRunner(VALID_PROPERTIES)
        .run(
            context -> {
              assertThat(context).hasNotFailed();
              S3ClientProperties s3ClientProperties = context.getBean(S3ClientProperties.class);
              assertThat(s3ClientProperties.getServerUrl()).isEqualTo("http://127.0.0.1:9000");
              assertThat(s3ClientProperties.getAccessKey()).isEqualTo("admin");
              assertThat(s3ClientProperties.getSecretKey()).isEqualTo("12345678");
              assertThat(s3ClientProperties.getRegion()).isEqualTo("ru-1");
              assertThat(s3ClientProperties.getConnectionTimeout())
                  .isEqualTo(Duration.ofSeconds(5));
              assertThat(s3ClientProperties.getMaxConnections()).isEqualTo(100);
              assertThat(s3ClientProperties.getConnectionAcquisitionTimeout())
                  .isEqualTo(Duration.ofSeconds(10));
              assertThat(s3ClientProperties.getApiCallTimeout()).isEqualTo(Duration.ofMinutes(5));
              assertThat(s3ClientProperties.getApiCallAttemptTimeout())
                  .isEqualTo(Duration.ofMinutes(1));
              assertThat(s3ClientProperties.getSocketTimeout()).isEqualTo(Duration.ofMinutes(1));
            });
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "server-url",
        "access-key",
        "secret-key",
        "region",
        "connection-timeout",
        "max-connections",
        "connection-acquisition-timeout",
        "api-call-timeout",
        "api-call-attempt-timeout",
        "socket-timeout"
      })
  @DisplayName("Контекст не поднимается, если не задано обязательное свойство")
  void bind_requiredPropertyIsMissing_failsWithValidationError(String property) {
    contextRunner(without(property))
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .rootCause()
                  .isInstanceOf(BindValidationException.class)
                  .hasMessageContaining("on field '" + fieldName(property) + "'");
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
                  .hasMessageContaining("on field '" + fieldName(property) + "'");
            });
  }

  @ParameterizedTest
  @MethodSource("boundaryPropertyValues")
  @DisplayName("Граничные допустимые значения проходят валидацию")
  void bind_propertyValueIsOnBoundary_bindsSuccessfully(String property, String value) {
    contextRunner(with(property, value)).run(context -> assertThat(context).hasNotFailed());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "connection-timeout",
        "max-connections",
        "connection-acquisition-timeout",
        "api-call-timeout",
        "api-call-attempt-timeout",
        "socket-timeout"
      })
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

  @Test
  @DisplayName("Контекст не поднимается, если время одной попытки больше времени запроса")
  void bind_apiCallAttemptTimeoutExceedsApiCallTimeout_failsWithValidationError() {
    Map<String, String> properties = with("api-call-timeout", "1m");
    properties.put("api-call-attempt-timeout", "61s");

    contextRunner(properties)
        .run(
            context -> {
              assertThat(context).hasFailed();
              assertThat(context.getStartupFailure())
                  .rootCause()
                  .isInstanceOf(BindValidationException.class)
                  .hasMessageContaining(
                      "api-call-attempt-timeout must be less than or equal to api-call-timeout");
            });
  }

  @Test
  @DisplayName("Время одной попытки может быть равно времени запроса")
  void bind_apiCallAttemptTimeoutEqualsApiCallTimeout_bindsSuccessfully() {
    Map<String, String> properties = with("api-call-timeout", "1m");
    properties.put("api-call-attempt-timeout", "60s");

    contextRunner(properties).run(context -> assertThat(context).hasNotFailed());
  }

  // endregion
  // region Configs

  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties(S3ClientProperties.class)
  static class S3ClientPropertiesTestConfig {}

  // endregion
}
