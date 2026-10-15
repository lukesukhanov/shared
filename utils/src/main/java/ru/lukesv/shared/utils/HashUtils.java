package ru.lukesv.shared.utils;

import com.google.common.hash.Hashing;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Вспомогательные методы для работы с хешированием.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HashUtils {
    //region Constants

    private static final Base64.Encoder BASE_64_ENCODER_WITHOUT_PADDING = Base64.getUrlEncoder().withoutPadding();

    private static final String SHA_256_ALGORITHM = "SHA-256";

    //endregion
    //region Public static

    /**
     * Получает хеш SHA-256 для указанной строки.
     *
     * @return Хеш SHA-256 для указанной строки.
     */
    public static String getSha256(String string) {

        return Hashing
            .sha256()
            .hashString(string, StandardCharsets.UTF_8)
            .toString();
    }

    /**
     * Получает хеш SHA-256 для указанной строки и кодирует в Base64 без паддинга.
     *
     * @return Хеш SHA-256 для указанной строки, закодированный в Base64 без паддинга.
     */
    public static String getSha256AndBase64WithoutPadding(String string) {

        byte[] bytes = string.getBytes(StandardCharsets.UTF_8);
        byte[] digest = HashUtils.getSha256MessageDigest().digest(bytes);

        return BASE_64_ENCODER_WITHOUT_PADDING.encodeToString(digest);
    }

    /**
     * Получает базовый SHA-256 дайджест сообщения.
     *
     * @return Базовый SHA-256 дайджест сообщения.
     *
     * @throws RuntimeException Если не удалось получить базовый SHA-256 дайджест сообщения.
     */
    public static MessageDigest getSha256MessageDigest() {

        try {

            return MessageDigest.getInstance(SHA_256_ALGORITHM);
        }
        catch (NoSuchAlgorithmException e) {

            LOGGER.error("Failed to get instance of MessageDigest", e);
            throw new RuntimeException(e);
        }
    }

    //endregion
}
