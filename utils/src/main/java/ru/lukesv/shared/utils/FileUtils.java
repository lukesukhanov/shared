package ru.lukesv.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Вспомогательные методы для работы с файлами.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FileUtils {
    //region Constants

    /**
     * Невидимый символ, который может находиться в начале текстового файла.
     */
    public static final String BOM = "\uFEFF";

    /**
     * Имя файла, используемое, если после очистки от имени ничего не осталось.
     */
    private static final String DEFAULT_FILE_NAME = "file";

    /**
     * Шаблон имён файлов, зарезервированных в Windows.
     */
    private static final Pattern FILE_NAMES_RESERVED_IN_WINDOWS_PATTERN =
        Pattern.compile(
            "^(CON|PRN|AUX|NUL|COM[0-9]|LPT[0-9])(\\..*)?$",
            Pattern.CASE_INSENSITIVE
        );

    /**
     * Шаблон символов, недопустимых в имени файла.
     */
    private static final Pattern NOT_ALLOWED_FILE_NAME_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9а-яА-ЯёЁ._\\- ]");

    /**
     * Шаблон точек и пробелов в начале и в конце имени файла.
     */
    private static final Pattern LEADING_AND_TRAILING_DOTS_AND_SPACES_PATTERN = Pattern.compile("^[. ]+|[. ]+$");

    /**
     * Максимальная допустимая длина имени файла в байтах UTF-8.
     */
    private static final int MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES = 200;

    /**
     * Максимальная длина расширения файла (вместе с точкой) в байтах UTF-8, которое сохраняется при обрезке имени
     * файла.
     */
    private static final int MAX_PRESERVED_EXTENSION_LENGTH_IN_BYTES = 20;

    //endregion
    //region Public static

    /**
     * Очищает имя файла.
     * <p>
     * Отбрасывает путь (разделители {@code /} и {@code \} учитываются независимо от ОС), заменяет недопустимые
     * символы на {@code _}, убирает точки и пробелы в начале и в конце имени, экранирует имена, зарезервированные
     * в Windows, и обрезает имя до {@value #MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES} байт UTF-8 с сохранением
     * расширения.
     *
     * @param rawFileName Сырое имя файла. Может быть {@code null}.
     *
     * @return Очищенное непустое имя файла.
     */
    public static String sanitizeFileName(String rawFileName) {

        if (rawFileName == null) {

            return DEFAULT_FILE_NAME;
        }

        String fileName = rawFileName.replace("\0", "");
        fileName = fileName.substring(Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\')) + 1);
        fileName = NOT_ALLOWED_FILE_NAME_CHARS_PATTERN.matcher(fileName).replaceAll("_");
        fileName = LEADING_AND_TRAILING_DOTS_AND_SPACES_PATTERN.matcher(fileName).replaceAll("");

        if (FILE_NAMES_RESERVED_IN_WINDOWS_PATTERN.matcher(fileName).matches()) {

            fileName = "_" + fileName;
        }

        fileName = FileUtils.truncateFileName(fileName);
        fileName = LEADING_AND_TRAILING_DOTS_AND_SPACES_PATTERN.matcher(fileName).replaceAll("");

        return fileName.isEmpty() ? DEFAULT_FILE_NAME : fileName;
    }

    //endregion
    //region Private static

    /**
     * Обрезает имя файла до максимальной допустимой длины в байтах UTF-8, по возможности сохраняя расширение.
     *
     * @param fileName Имя файла.
     *
     * @return Обрезанное имя файла.
     */
    private static String truncateFileName(String fileName) {

        if (FileUtils.getUtf8Length(fileName) <= MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES) {

            return fileName;
        }

        int extensionIndex = fileName.lastIndexOf('.');
        String extension = extensionIndex > 0 ? fileName.substring(extensionIndex) : "";
        if (FileUtils.getUtf8Length(extension) > MAX_PRESERVED_EXTENSION_LENGTH_IN_BYTES) {

            extension = "";
        }

        String baseName = fileName.substring(0, fileName.length() - extension.length());
        int maxBaseNameLength = MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES - FileUtils.getUtf8Length(extension);

        return FileUtils.truncateToUtf8Length(baseName, maxBaseNameLength) + extension;
    }

    /**
     * Обрезает строку до указанной длины в байтах UTF-8, не разрывая символы.
     *
     * @param string Строка.
     * @param maxLength Максимальная длина в байтах UTF-8.
     *
     * @return Обрезанная строка.
     */
    private static String truncateToUtf8Length(String string, int maxLength) {

        int length = 0;
        int end = 0;
        while (end < string.length()) {

            int codePoint = string.codePointAt(end);
            int codePointLength = FileUtils.getUtf8Length(Character.toString(codePoint));
            if (length + codePointLength > maxLength) {

                break;
            }

            length += codePointLength;
            end += Character.charCount(codePoint);
        }

        return string.substring(0, end);
    }

    /**
     * @return Длина строки в байтах UTF-8.
     */
    private static int getUtf8Length(String string) {

        return string.getBytes(StandardCharsets.UTF_8).length;
    }

    //endregion
}
