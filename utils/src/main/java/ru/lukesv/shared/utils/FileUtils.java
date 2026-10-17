package ru.lukesv.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Objects;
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
            "^(CON|CONIN\\$|CONOUT\\$|PRN|AUX|NUL|COM[0-9¹²³]|LPT[0-9¹²³])( *\\..*)?$",
            Pattern.CASE_INSENSITIVE
        );

    /**
     * Шаблон символов, недопустимых в имени файла.
     */
    private static final Pattern DISALLOWED_FILE_NAME_CHARS_PATTERN =
        Pattern.compile("[<>:\"/\\\\|?*\\p{Cc}\\p{Cf}\\p{Cs}]+|^[. ]+");

    /**
     * Шаблон последовательности точек и пробелов в конце строки.
     */
    private static final Pattern TRAILING_DOTS_AND_SPACES_PATTERN = Pattern.compile("[. ]+$");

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
     *
     * <ul>
     *     <li>Приводит имя к нормализованной форме Unicode NFC.</li>
     *     <li>Отбрасывает путь (разделители {@code /} и {@code \} учитываются независимо от ОС).</li>
     *     <li>Заменяет последовательности недопустимых символов на {@code _}.</li>
     *     <li>Заменяет последовательности точек и пробелов в начале имени на {@code _}.</li>
     *     <li>Убирает точки и пробелы в конце имени.</li>
     *     <li>Экранирует имена, зарезервированные в Windows.</li>
     *     <li>Обрезает имя до максимально допустимой длины с сохранением расширения.</li>
     * </ul>
     *
     * @param rawFileName Сырое имя файла.
     *
     * @return Очищенное имя файла.
     *
     * @throws NullPointerException Если в качестве {@code rawFileName} передан {@code null}.
     */
    public static String sanitizeFileName(String rawFileName) {

        Objects.requireNonNull(rawFileName, "rawFileName");

        String fileName = Normalizer.normalize(rawFileName, Normalizer.Form.NFC);
        fileName = fileName.substring(
            Math.max(
                fileName.lastIndexOf('/'),
                fileName.lastIndexOf('\\')
            ) + 1
        );

        fileName = DISALLOWED_FILE_NAME_CHARS_PATTERN.matcher(fileName).replaceAll("_");
        fileName = TRAILING_DOTS_AND_SPACES_PATTERN.matcher(fileName).replaceAll("");

        if (FILE_NAMES_RESERVED_IN_WINDOWS_PATTERN.matcher(fileName).matches()) {

            fileName = "_" + fileName;
        }

        fileName = truncateFileName(fileName);
        fileName = TRAILING_DOTS_AND_SPACES_PATTERN.matcher(fileName).replaceAll("");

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

        if (getUtf8Length(fileName) <= MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES) {

            return fileName;
        }

        int extensionIndex = fileName.lastIndexOf('.');
        String extension = extensionIndex >= 0 ? fileName.substring(extensionIndex) : "";
        if (getUtf8Length(extension) > MAX_PRESERVED_EXTENSION_LENGTH_IN_BYTES) {

            extension = "";
        }

        String baseName = fileName.substring(0, fileName.length() - extension.length());
        int maxBaseNameLength = MAX_ALLOWED_FILE_NAME_LENGTH_IN_BYTES - getUtf8Length(extension);

        return truncateToUtf8Length(baseName, maxBaseNameLength) + extension;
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
            int codePointLength = codePoint < 0x80 ? 1 : codePoint < 0x800 ? 2 : codePoint < 0x10000 ? 3 : 4;
            if (length + codePointLength > maxLength) {

                break;
            }

            length += codePointLength;
            end += Character.charCount(codePoint);
        }

        return string.substring(0, end);
    }

    /**
     * Возвращает длину строки в байтах UTF-8.
     *
     * @param string Строка.
     *
     * @return Длина строки в байтах UTF-8.
     */
    private static int getUtf8Length(String string) {

        return string.getBytes(StandardCharsets.UTF_8).length;
    }

    //endregion
}
