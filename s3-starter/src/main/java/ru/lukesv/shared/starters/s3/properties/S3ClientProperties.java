package ru.lukesv.shared.starters.s3.properties;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Настройки клиента S3. */
@ConfigurationProperties("shared.s3")
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public class S3ClientProperties {
  // region Fields

  /** URL сервера S3. */
  @URL @NotBlank private final String serverUrl;

  /** Access key. */
  @NotBlank private final String accessKey;

  /** Secret key. */
  @NotBlank private final String secretKey;

  /** Регион. */
  @NotBlank private final String region;

  /** Максимальное время ожидания установки соединения. */
  @DurationMin(millis = 1)
  @NotNull
  private final Duration connectionTimeout;

  /** Максимальное число соединений. */
  @Positive private final int maxConnections;

  /** Максимальное время ожидания получения соединения из пула. */
  @DurationMin(millis = 1)
  @NotNull
  private final Duration connectionAcquisitionTimeout;

  /** Максимальное время выполнения запроса (со всеми попытками). */
  @DurationMin(millis = 1)
  @NotNull
  private final Duration apiCallTimeout;

  /** Максимальное время выполнения одной попытки запроса. */
  @DurationMin(millis = 1)
  @NotNull
  private final Duration apiCallAttemptTimeout;

  /**
   * Максимальное время ожидания передачи данных по открытому каналу, после чего соединение будет
   * закрыто.
   */
  @DurationMin(millis = 1)
  @NotNull
  private final Duration socketTimeout;

  // endregion
  // region Assertions

  /**
   * Максимальное время одной попытки не превышает максимальное время запроса?
   *
   * @return Максимальное время одной попытки не превышает максимальное время запроса?
   */
  @AssertTrue(message = "api-call-attempt-timeout must be less than or equal to api-call-timeout")
  boolean isApiCallAttemptTimeoutWithinApiCallTimeout() {
    if (apiCallTimeout == null || apiCallAttemptTimeout == null) {
      return true;
    }

    return apiCallAttemptTimeout.compareTo(apiCallTimeout) <= 0;
  }

  // endregion
}
