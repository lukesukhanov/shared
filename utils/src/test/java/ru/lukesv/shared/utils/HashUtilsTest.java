package ru.lukesv.shared.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.security.MessageDigest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class HashUtilsTest {
    //region Tests
    //region getSha256Hash(String)

    @ParameterizedTest
    @CsvSource(
        {
            "'', e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            "test', b16aed4574ac050d68317a657cfad5f89c4c3c4df0612deb0a2c736928d5860a"
        }
    )
    @DisplayName("getSha256Hash(String) возвращает корректный хеш")
    void getSha256Hash_returnsCorrectHash(String string, String expectedHash) {

        assertThat(HashUtils.getSha256Hash(string))
            .isEqualTo(expectedHash);
    }

    @Test
    @DisplayName("getSha256Hash(String) бросает NullPointerException, если в качестве string передан null")
    void getSha256Hash_stringIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> HashUtils.getSha256Hash(null))
            .withMessage("string");
    }

    //endregion
    //region getSha256HashBase64UrlWithoutPadding(String)

    @ParameterizedTest
    @CsvSource({
        "'', 47DEQpj8HBSa-_TImW-5JCeuQeRkm5NMpJWZG3hSuFU",
        "test', sWrtRXSsBQ1oMXplfPrV-JxMPE3wYS3rCixzaSjVhgo"
    })
    @DisplayName("getSha256HashBase64UrlWithoutPadding(String) возвращает корректный хеш")
    void getSha256HashBase64UrlWithoutPadding_returnsCorrectHash(String string, String expectedHash) {

        assertThat(HashUtils.getSha256HashBase64UrlWithoutPadding(string))
            .isEqualTo(expectedHash);
    }

    @Test
    @DisplayName(
        "getSha256HashBase64UrlWithoutPadding(String) бросает NullPointerException, если в качестве string"
            + " передан null"
    )
    void getSha256HashBase64UrlWithoutPadding_stringIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> HashUtils.getSha256HashBase64UrlWithoutPadding(null))
            .withMessage("string");
    }

    //endregion
    //region createSha256MessageDigest()

    @Test
    @DisplayName("createSha256MessageDigest() возвращает корректный SHA-256 дайджест сообщения")
    void createSha256MessageDigest_returnsCorrectDigest() {

        MessageDigest messageDigest = HashUtils.createSha256MessageDigest();

        assertThat(messageDigest.getAlgorithm())
            .isEqualTo("SHA-256");

        assertThat(messageDigest.getDigestLength())
            .isEqualTo(32);
    }

    @Test
    @DisplayName("createSha256MessageDigest() при каждом вызове возвращает новый экземпляр")
    void createSha256MessageDigest_returnsNewInstanceEachTime() {

        assertThat(HashUtils.createSha256MessageDigest())
            .isNotSameAs(HashUtils.createSha256MessageDigest());
    }

    //endregion
    //endregion
}
