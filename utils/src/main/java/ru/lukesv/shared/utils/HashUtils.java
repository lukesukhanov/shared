package ru.lukesv.shared.utils;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Objects;

/**
 * Вспомогательные методы для работы с хешированием.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HashUtils {
    //region Constants

    /**
     * Base64URL кодировщик, кодирующий без паддинга.
     */
    private static final Base64.Encoder BASE_64_URL_ENCODER_WITHOUT_PADDING = Base64.getUrlEncoder().withoutPadding();

    /**
     * Алгоритм хеширования SHA-256.
     */
    private static final String SHA_256_ALGORITHM = "SHA-256";

    //endregion
    //region Public static

    /**
     * Возвращает хеш SHA-256 для указанной строки в виде hex строки из 64 символов в нижнем регистре.
     *
     * @param string Строка.
     *
     * @return Хеш SHA-256 для указанной строки в виде hex строки из 64 символов в нижнем регистре.
     *
     * @throws NullPointerException Если в качестве {@code string} передан {@code null}.
     */
    public static String getSha256Hash(String string) {

        Objects.requireNonNull(string, "string");

        return getSha256HashCode(string).toString();
    }

    /**
     * Возвращает SHA-256 хеш указанной строки, закодированный в Base64URL без паддинга.
     *
     * @param string Строка.
     *
     * @return SHA-256 хеш указанной строки, закодированный в Base64URL без паддинга.
     *
     * @throws NullPointerException Если в качестве {@code string} передан {@code null}.
     */
    public static String getSha256HashBase64UrlWithoutPadding(String string) {

        Objects.requireNonNull(string, "string");

        byte[] sha256Hash = getSha256HashCode(string).asBytes();
        return BASE_64_URL_ENCODER_WITHOUT_PADDING.encodeToString(sha256Hash);
    }

    /**
     * Создаёт SHA-256 дайджест сообщения.
     * <p>
     * Дайджест не является потокобезопасным.
     *
     * @return SHA-256 дайджест сообщения.
     *
     * @throws IllegalStateException Если алгоритм хеширования SHA-256 не поддерживается JVM.
     */
    public static MessageDigest createSha256MessageDigest() {

        try {

            return MessageDigest.getInstance(SHA_256_ALGORITHM);
        }
        catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException("SHA-256 is not supported", e);
        }
    }

    //endregion
    //region Private static

    /**
     * Возвращает SHA-256 хеш-код указанной строки.
     *
     * @param string Строка.
     *
     * @return SHA-256 хеш-код указанной строки.
     */
    private static HashCode getSha256HashCode(String string) {

        return Hashing.sha256().hashString(string, StandardCharsets.UTF_8);
    }

    //endregion
}
