package ru.lukesv.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Вспомогательные методы для работы с SQL запросами.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SqlUtils {
    //region Constants

    /**
     * Шаблон допустимого формата названия поля.
     */
    private static final Pattern ALLOWED_FIELD_NAME_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    //endregion
    //region Public static

    /**
     * Подготавливает для SQL запроса строку с полями, которых надо обновить.
     *
     * @param fieldsToUpdate Коллекция полей, которых надо обновить.
     *
     * @return Строка для SQL запроса с полями, которых надо обновить.
     *
     * @throws IllegalArgumentException Если передано некорректное название поля.
     * @throws IllegalArgumentException Если среди переданных полей есть null.
     * @throws IllegalArgumentException Если среди переданных полей есть дубликаты.
     */
    public static String prepareFieldsToUpdate(Collection<String> fieldsToUpdate) {

        if (fieldsToUpdate == null || fieldsToUpdate.isEmpty()) {

            throw new IllegalArgumentException("Collection 'fieldsToUpdate' is empty");
        }

        if (fieldsToUpdate.stream().anyMatch(Objects::isNull)) {

            throw new IllegalArgumentException("Collection 'fieldsToUpdate' contains null");
        }

        if (Set.copyOf(fieldsToUpdate).size() != fieldsToUpdate.size()) {

            throw new IllegalArgumentException("Collection 'fieldsToUpdate' contains duplicates");
        }

        StringBuilder fieldsToUpdateString = new StringBuilder();
        for (String fieldToUpdate : fieldsToUpdate) {

            if (fieldToUpdate == null || !ALLOWED_FIELD_NAME_PATTERN.matcher(fieldToUpdate).matches()) {

                throw new IllegalArgumentException(
                    "Field name '%s' is not a valid field name".formatted(fieldToUpdate)
                );
            }

            fieldsToUpdateString.append(fieldToUpdate);
            fieldsToUpdateString.append(" = :");
            fieldsToUpdateString.append(fieldToUpdate);
            fieldsToUpdateString.append(", ");
        }

        fieldsToUpdateString.delete(fieldsToUpdateString.length() - 2, fieldsToUpdateString.length());

        return fieldsToUpdateString.toString();
    }

    //endregion
}
