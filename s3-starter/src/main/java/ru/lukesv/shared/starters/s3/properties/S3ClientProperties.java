package ru.lukesv.shared.starters.s3.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Настройки клиента S3.
 */
@ConfigurationProperties("ru.lukesv.shared.s3")
@Validated
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public class S3ClientProperties {
    //region Fields

    /**
     * URL сервера S3.
     */
    @NotBlank
    private final String serverUrl;

    /**
     * Access key.
     */
    @NotBlank
    private final String accessKey;

    /**
     * Secret key.
     */
    @NotBlank
    private final String secretKey;

    /**
     * Регион.
     */
    @NotBlank
    private final String region;

    /**
     * ???
     */
    private final boolean pathStyleAccess;

    /**
     * Максимальное время ожидания установки соединения.
     */
    @NotNull
    private final Duration connectionTimeout;

    /**
     * Максимальное число соединений.
     */
    @Positive
    private final int maxConnections;

    /**
     * Максимальное время ожидания получения соединения из пула.
     */
    @NotNull
    private final Duration connectionAcquisitionTimeout;

    /**
     * Максимальное время выполнения запроса (со всеми попытками).
     */
    @NotNull
    private final Duration apiCallTimeout;

    /**
     * Максимальное время ожидания передачи данных по открытому каналу, после чего соединение будет закрыто.
     */
    @NotNull
    private final Duration socketTimeout;

    /**
     * Максимальное время выполнения одной попытки запроса.
     */
    @NotNull
    private final Duration apiCallAttemptTimeout;

    //endregion
}
