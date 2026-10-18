package ru.lukesv.shared.utils;

import java.security.SecureRandom;
import java.util.Base64;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Вспомогательные методы для работы с секретами. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecretUtils {
  // region Constants

  /** Base64URL кодировщик, кодирующий без паддинга. */
  private static final Base64.Encoder BASE_64_URL_ENCODER_WITHOUT_PADDING =
      Base64.getUrlEncoder().withoutPadding();

  /** Длина секрета в байтах. */
  private static final int SECRET_LENGTH_IN_BYTES = 32;

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  // endregion
  // region Public static

  /**
   * Создаёт криптографически стойкий секрет с энтропией 32 байта.
   *
   * @return Секрет в формате Base64URL без паддинга (43 символа из алфавита {@code [A-Za-z0-9_-]}).
   */
  public static String createSecret() {
    byte[] secretBytes = new byte[SECRET_LENGTH_IN_BYTES];
    SECURE_RANDOM.nextBytes(secretBytes);
    return BASE_64_URL_ENCODER_WITHOUT_PADDING.encodeToString(secretBytes);
  }

  // endregion
}
