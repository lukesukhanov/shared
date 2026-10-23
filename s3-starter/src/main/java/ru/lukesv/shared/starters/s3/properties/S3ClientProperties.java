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
@ConfigurationProperties("ru.lukesv.s3")
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public class S3ClientProperties {
  // region Fields

  /** URL сервера S3. */
  @URL @NotBlank private final String serverUrl;

  /** Ключ доступа. */
  @NotBlank private final String accessKey;

  /** Секретный ключ. */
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

  /** Максимальное время простоя открытого соединения. */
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
