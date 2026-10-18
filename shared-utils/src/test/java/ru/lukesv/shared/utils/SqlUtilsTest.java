package ru.lukesv.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SqlUtilsTest {
  // region Test sources

  private static Stream<Arguments> fieldsToUpdateWithExpectedString() {
    return Stream.of(
        arguments(List.of("name"), "name = :name"),
        arguments(List.of("firstName"), "firstName = :firstName"),
        arguments(List.of("_field1"), "_field1 = :_field1"),
        arguments(List.of("name", "type", "value"), "name = :name, type = :type, value = :value"),
        arguments(List.of("a".repeat(63)), "a".repeat(63) + " = :" + "a".repeat(63)),
        arguments(
            List.of("last_name", "firstName", "age"),
            "last_name = :last_name, firstName = :firstName, age = :age"),
        arguments(new LinkedHashSet<>(List.of("b", "a")), "b = :b, a = :a"));
  }

  private static Stream<List<String>> fieldsToUpdateWithDuplicates() {
    return Stream.of(
        List.of("name", "name"),
        List.of("name", "age", "name"),
        List.of("firstName", "firstname"),
        List.of("NAME", "name"));
  }

  // endregion
  // region Tests
  // region prepareFieldsToUpdate(Collection<String>)

  @ParameterizedTest
  @MethodSource("fieldsToUpdateWithExpectedString")
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) возвращает строку с полями в порядке итерации "
          + "коллекции")
  void prepareFieldsToUpdate_fieldsAreValid_returnsFieldsToUpdateString(
      Collection<String> fieldsToUpdate, String expectedString) {
    assertThat(SqlUtils.prepareFieldsToUpdate(fieldsToUpdate)).isEqualTo(expectedString);
  }

  @Test
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает NullPointerException, если в качестве "
          + "fieldsToUpdate передан null")
  void prepareFieldsToUpdate_fieldsToUpdateIsNull_throwsNullPointerException() {
    assertThatNullPointerException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(null))
        .withMessage("fieldsToUpdate");
  }

  @Test
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если передана "
          + "пустая коллекция полей")
  void prepareFieldsToUpdate_fieldsToUpdateAreEmpty_throwsIllegalArgumentException() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(List.of()))
        .withMessage("Collection 'fieldsToUpdate' is empty");
  }

  @Test
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если коллекция "
          + "полей содержит null")
  void prepareFieldsToUpdate_fieldsToUpdateContainsNull_throwsIllegalArgumentException() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(Arrays.asList("name", null)))
        .withMessage("Collection 'fieldsToUpdate' contains null");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "1name",
        "first-name",
        "first name",
        "name;",
        "name = 1",
        "name\n",
        "\"name\"",
        "имя",
        "Key"
      })
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если передано "
          + "некорректное название поля")
  void prepareFieldsToUpdate_fieldNameIsInvalid_throwsIllegalArgumentException(String fieldName) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(List.of("valid_name", fieldName)))
        .withMessage("Field name '%s' is not a valid field name", fieldName);
  }

  @Test
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если название "
          + "поля длиннее 63 символов")
  void prepareFieldsToUpdate_fieldNameIsTooLong_throwsIllegalArgumentException() {
    String fieldName = "a".repeat(64);
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(List.of(fieldName)))
        .withMessage("Field name '%s' is not a valid field name", fieldName);
  }

  @ParameterizedTest
  @ValueSource(strings = {"order", "user", "group", "ORDER", "User", "left", "current_user"})
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если название "
          + "поля является зарезервированным ключевым словом postgres")
  void prepareFieldsToUpdate_keywordIsReserved_throwsIllegalArgumentException(String fieldName) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(List.of("valid_name", fieldName)))
        .withMessage("Field name '%s' is a reserved postgres keyword", fieldName);
  }

  @ParameterizedTest
  @MethodSource("fieldsToUpdateWithDuplicates")
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) бросает IllegalArgumentException, если среди "
          + "полей есть дубликаты без учёта регистра")
  void prepareFieldsToUpdate_fieldsAreDuplicated_throwsIllegalArgumentException(
      List<String> fieldsToUpdate) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(fieldsToUpdate))
        .withMessage("Collection 'fieldsToUpdate' contains duplicates");
  }

  @Test
  @DisplayName(
      "prepareFieldsToUpdate(Collection<String>) проверяет формат названий полей раньше, чем "
          + "наличие дубликатов")
  void prepareFieldsToUpdate_invalidFieldsAreDuplicated_reportsInvalidFieldName() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> SqlUtils.prepareFieldsToUpdate(List.of("bad-name", "bad-name")))
        .withMessage("Field name 'bad-name' is not a valid field name");
  }

  // endregion
  // endregion
}
