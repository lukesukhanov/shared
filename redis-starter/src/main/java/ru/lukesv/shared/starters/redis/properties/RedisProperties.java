package ru.lukesv.shared.starters.redis.properties;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import redis.clients.jedis.JedisClientConfig;
import redis.clients.jedis.RedisProtocol;

/**
 * Настройки redis.
 */
@ConfigurationProperties("ru.lukesv.shared.redis")
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public class RedisProperties implements JedisClientConfig {
    //region Fields

    /**
     * Хост БД.
     */
    @NotBlank
    private final String host;

    /**
     * Порт БД.
     */
    @Positive
    private final int port;

    /**
     * Название БД.
     */
    @PositiveOrZero
    private final int database;

    /**
     * Логин.
     */
    @NotBlank
    private final String user;

    /**
     * Пароль.
     */
    @Nullable
    private final String password;

    /**
     * Версия протокола RESP.
     */
    @NotNull
    private final RedisProtocol redisProtocol;

    //endregion
}
