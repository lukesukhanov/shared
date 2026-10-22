package ru.lukesv.shared.starters.service.codes;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ServiceErrorsTest {
  // region Test sources

  private static Properties loadMessages(String language) throws IOException {
    Properties messages = new Properties();
    String path = "shared_messages/messages_%s.properties".formatted(language);

    try (InputStream stream = ServiceErrorsTest.class.getClassLoader().getResourceAsStream(path)) {
      assertThat(stream).as(path).isNotNull();
      messages.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    return messages;
  }

  // endregion
  // region Tests
  // region getCode()

  @Test
  @DisplayName("Коды ошибок уникальны и имеют формат 000.0000")
  void getCode_allErrors_areUniqueAndWellFormed() {
    assertThat(Arrays.stream(ServiceErrors.values()).map(ServiceErrors::getCode))
        .doesNotHaveDuplicates()
        .allMatch(code -> code.matches("\\d{3}\\.\\d{4}"));
  }

  // endregion
  // region getMessageKey()

  @ParameterizedTest
  @ValueSource(strings = {"ru", "en"})
  @DisplayName("Для каждой ошибки есть непустое сообщение в бандле")
  void getMessageKey_allErrors_haveMessagesInBundle(String language) throws IOException {
    Properties messages = loadMessages(language);

    assertThat(ServiceErrors.values())
        .allSatisfy(
            error ->
                assertThat(messages.getProperty(error.getMessageKey()))
                    .as(error.name())
                    .isNotBlank());
  }

  @Test
  @DisplayName("Бандлы ru и en содержат одинаковые ключи")
  void getMessageKey_bundlesOfAllLanguages_haveSameKeys() throws IOException {
    assertThat(loadMessages("en").stringPropertyNames())
        .isEqualTo(loadMessages("ru").stringPropertyNames());
  }

  // endregion
  // endregion
}
