package ru.lukesv.shared.utils;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Вспомогательные методы для работы с SQL запросами. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SqlUtils {
  // region Constants

  /** Шаблон допустимого формата названия поля. */
  private static final Pattern ALLOWED_FIELD_NAME_PATTERN =
      Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]{0,62}");

  // endregion
  // region Public static

  /**
   * Подготавливает для SQL запроса строку с полями, которые надо обновить.
   *
   * @param fieldsToUpdate Коллекция полей, которые надо обновить.
   * @return Строка для SQL запроса с полями, которые надо обновить.
   * @throws NullPointerException Если в качестве {@code fieldsToUpdate} передан {@code null}.
   * @throws IllegalArgumentException Если передана пустая коллекция полей.
   * @throws IllegalArgumentException Если переданная коллекция полей содержит {@code null}.
   * @throws IllegalArgumentException Если передано некорректное название поля.
   * @throws IllegalArgumentException Если среди переданных полей есть дубликаты (без учёта
   *     регистра).
   */
  public static String prepareFieldsToUpdate(@Nullable Collection<String> fieldsToUpdate) {
    Objects.requireNonNull(fieldsToUpdate, "fieldsToUpdate");
    if (fieldsToUpdate.isEmpty()) {
      throw new IllegalArgumentException("Collection 'fieldsToUpdate' is empty");
    }
    if (fieldsToUpdate.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException("Collection 'fieldsToUpdate' contains null");
    }
    for (String fieldToUpdate : fieldsToUpdate) {
      if (!ALLOWED_FIELD_NAME_PATTERN.matcher(fieldToUpdate).matches()) {
        throw new IllegalArgumentException(
            "Field name '%s' is not a valid field name".formatted(fieldToUpdate));
      }
    }
    List<String> fieldsToUpdateInLowerCase =
        fieldsToUpdate.stream().map((String field) -> field.toLowerCase(Locale.ROOT)).toList();
    if (Set.copyOf(fieldsToUpdateInLowerCase).size() != fieldsToUpdateInLowerCase.size()) {
      throw new IllegalArgumentException("Collection 'fieldsToUpdate' contains duplicates");
    }
    StringBuilder fieldsToUpdateString = new StringBuilder();
    for (String fieldToUpdate : fieldsToUpdate) {
      fieldsToUpdateString.append(fieldToUpdate);
      fieldsToUpdateString.append(" = :");
      fieldsToUpdateString.append(fieldToUpdate);
      fieldsToUpdateString.append(", ");
    }
    fieldsToUpdateString.delete(fieldsToUpdateString.length() - 2, fieldsToUpdateString.length());
    return fieldsToUpdateString.toString();
  }

  // endregion
}
