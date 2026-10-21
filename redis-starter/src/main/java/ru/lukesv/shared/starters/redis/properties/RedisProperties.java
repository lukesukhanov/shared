package ru.lukesv.shared.starters.redis.properties;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Настройки redis. */
@ConfigurationProperties("ru.lukesv.shared.redis")
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public class RedisProperties {
  // region Fields

  /** Хост БД. */
  @NotBlank private final String host;

  /** Порт БД. */
  @Max(65535)
  @Positive
  private final int port;

  /** Номер БД. */
  @Max(15)
  @PositiveOrZero
  private final int database;

  /** Логин. */
  @NotBlank private final String user;

  /** Пароль. */
  @NotBlank private final String password;

  // endregion
}
