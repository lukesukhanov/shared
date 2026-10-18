package ru.lukesv.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SecretUtilsTest {
  // region Tests
  // region createSecret()

  @Test
  @DisplayName("createSecret() возвращает строку длиной 43 символа")
  void createSecret_returnsStringOf43Characters() {
    assertThat(SecretUtils.createSecret()).hasSize(43);
  }

  @Test
  @DisplayName("createSecret() возвращает строку из алфавита Base64URL без паддинга")
  void createSecret_returnsBase64UrlStringWithoutPadding() {
    assertThat(SecretUtils.createSecret()).matches("^[A-Za-z0-9_-]+$");
  }

  @Test
  @DisplayName("createSecret() возвращает строку, которая декодируется в 32 байта")
  void createSecret_returnsStringDecodableTo32Bytes() {
    assertThat(Base64.getUrlDecoder().decode(SecretUtils.createSecret())).hasSize(32);
  }

  @Test
  @DisplayName("createSecret() при каждом вызове возвращает новый секрет")
  void createSecret_returnsUniqueSecretEachTime() {
    Set<String> secrets = new HashSet<>();
    for (int i = 0; i < 1000; i++) {
      secrets.add(SecretUtils.createSecret());
    }
    assertThat(secrets).hasSize(1000);
  }

  // endregion
  // endregion
}
