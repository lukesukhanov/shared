package ru.lukesv.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Вспомогательные методы для работы с секретами.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecretUtils {
    //region Constants

    private static final Base64.Encoder BASE_64_ENCODER_WITHOUT_PADDING = Base64.getUrlEncoder().withoutPadding();

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    //endregion
    //region Public static

    /**
     * Создаёт секрет.
     *
     * @return Секрет.
     */
    public static String createSecret() {

        byte[] secretInBytes = new byte[32];
        SECURE_RANDOM.nextBytes(secretInBytes);

        return BASE_64_ENCODER_WITHOUT_PADDING.encodeToString(secretInBytes);
    }

    //endregion
}
