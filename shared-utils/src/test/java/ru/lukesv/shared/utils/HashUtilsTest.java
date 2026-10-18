package ru.lukesv.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.security.MessageDigest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HashUtilsTest {
  // region Tests
  // region getSha256Hash(String)

  @ParameterizedTest
  @CsvSource({
    "'', e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
    "'test', 9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08"
  })
  @DisplayName("getSha256Hash(String) возвращает корректный хеш")
  void getSha256Hash_inputIsValid_returnsCorrectHash(String string, String expectedHash) {
    assertThat(HashUtils.getSha256Hash(string)).isEqualTo(expectedHash);
  }

  @Test
  @DisplayName(
      "getSha256Hash(String) бросает NullPointerException, если в качестве string передан null")
  void getSha256Hash_stringIsNull_throwsNullPointerException() {
    assertThatNullPointerException()
        .isThrownBy(() -> HashUtils.getSha256Hash(null))
        .withMessage("string");
  }

  // endregion
  // region getSha256HashBase64UrlWithoutPadding(String)

  @ParameterizedTest
  @CsvSource({
    "'', 47DEQpj8HBSa-_TImW-5JCeuQeRkm5NMpJWZG3hSuFU",
    "'test', n4bQgYhMfWWaL-qgxVrQFaO_TxsrC4Is0V1sFbDwCgg"
  })
  @DisplayName("getSha256HashBase64UrlWithoutPadding(String) возвращает корректный хеш")
  void getSha256HashBase64UrlWithoutPadding_inputIsValid_returnsCorrectHash(
      String string, String expectedHash) {
    assertThat(HashUtils.getSha256HashBase64UrlWithoutPadding(string)).isEqualTo(expectedHash);
  }

  @Test
  @DisplayName(
      "getSha256HashBase64UrlWithoutPadding(String) бросает NullPointerException, "
          + "если в качестве string передан null")
  void getSha256HashBase64UrlWithoutPadding_stringIsNull_throwsNullPointerException() {
    assertThatNullPointerException()
        .isThrownBy(() -> HashUtils.getSha256HashBase64UrlWithoutPadding(null))
        .withMessage("string");
  }

  // endregion
  // region createSha256MessageDigest()

  @Test
  @DisplayName("createSha256MessageDigest() возвращает корректный SHA-256 дайджест сообщения")
  void createSha256MessageDigest_returnsCorrectDigest() {
    MessageDigest messageDigest = HashUtils.createSha256MessageDigest();
    assertThat(messageDigest.getAlgorithm()).isEqualTo("SHA-256");
    assertThat(messageDigest.getDigestLength()).isEqualTo(32);
  }

  @Test
  @DisplayName("createSha256MessageDigest() при каждом вызове возвращает новый экземпляр")
  void createSha256MessageDigest_returnsNewInstanceEachTime() {
    assertThat(HashUtils.createSha256MessageDigest())
        .isNotSameAs(HashUtils.createSha256MessageDigest());
  }

  // endregion
  // endregion
}
