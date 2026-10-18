package ru.lukesv.shared.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class FileUtilsTest {
    //region Test sources

    private static Stream<String> validFileNames() {

        return Stream.of(
            "report.pdf",
            "file name-1_2.tar.gz",
            "Отчёт (1).pdf",
            "Ґрунт її.docx",
            "a, b + c & d #1 'e'.txt",
            "😀.png",
            "x".repeat(200)
        );
    }

    private static Stream<Arguments> fileNamesWithPath() {

        return Stream.of(
            arguments("../../etc/passwd", "passwd"),
            arguments("C:\\Users\\user\\report.pdf", "report.pdf"),
            arguments("dir/sub\\file.txt", "file.txt"),
            arguments("dir\\sub/file.txt", "file.txt")
        );
    }

    private static Stream<Arguments> fileNamesWithDisallowedChars() {

        return Stream.of(
            arguments("a<b>c.txt", "a_b_c.txt"),
            arguments("a<<>>b.txt", "a_b.txt"),
            arguments("a:\"|?*b.txt", "a_b.txt"),
            arguments("a\0b.txt", "a_b.txt"),
            arguments("a\tb.txt", "a_b.txt"),
            arguments("a\u0085b.txt", "a_b.txt"),
            arguments("invoice\u202Efdp.exe", "invoice_fdp.exe"),
            arguments("a\u200Bb.txt", "a_b.txt"),
            arguments("a\uD800b.txt", "a_b.txt")
        );
    }

    private static Stream<Arguments> fileNamesWithLeadingDotsAndSpaces() {

        return Stream.of(
            arguments(".env", "_env"),
            arguments("..hidden", "_hidden"),
            arguments("  a.txt", "_a.txt"),
            arguments(". .a.txt", "_a.txt"),
            arguments("...", "_"),
            arguments("   ", "_")
        );
    }

    private static Stream<Arguments> fileNamesWithTrailingDotsAndSpaces() {

        return Stream.of(
            arguments("report.pdf ", "report.pdf"),
            arguments("report.pdf.", "report.pdf"),
            arguments("report.pdf. . ", "report.pdf")
        );
    }

    private static Stream<Arguments> fileNamesReservedInWindows() {

        return Stream.of(
            arguments("CON", "_CON"),
            arguments("con.txt", "_con.txt"),
            arguments("CON .txt", "_CON .txt"),
            arguments("CON.", "_CON"),
            arguments("con  ", "_con"),
            arguments("PRN.log", "_PRN.log"),
            arguments("aux", "_aux"),
            arguments("NUL.tar.gz", "_NUL.tar.gz"),
            arguments("COM1", "_COM1"),
            arguments("COM¹.txt", "_COM¹.txt"),
            arguments("LPT9.log", "_LPT9.log"),
            arguments("lpt³", "_lpt³"),
            arguments("CONIN$", "_CONIN$"),
            arguments("CONOUT$.txt", "_CONOUT$.txt")
        );
    }

    private static Stream<String> fileNamesSimilarToReservedInWindows() {

        return Stream.of(
            "CONSOLE.txt",
            "COM10.txt",
            "LPT.txt",
            "NUL_.txt",
            "my CON.txt"
        );
    }

    private static Stream<String> fileNamesEmptyAfterSanitizing() {

        return Stream.of(
            "",
            "/",
            "\\",
            "dir/",
            "C:\\dir\\"
        );
    }

    private static Stream<Arguments> longFileNames() {

        return Stream.of(
            arguments("x".repeat(250) + ".pdf", "x".repeat(196) + ".pdf"),
            arguments("x".repeat(201), "x".repeat(200)),
            arguments("ё".repeat(150), "ё".repeat(100)),
            arguments("a" + "ё".repeat(150), "a" + "ё".repeat(99)),
            arguments("😀".repeat(60), "😀".repeat(50)),
            arguments("ё".repeat(150) + ".pdf", "ё".repeat(98) + ".pdf"),
            arguments("x".repeat(190) + "." + "y".repeat(30), "x".repeat(190) + "." + "y".repeat(9)),
            arguments("x".repeat(199) + " y", "x".repeat(199)),
            arguments("x".repeat(198) + ". .pdf", "x".repeat(196) + ".pdf")
        );
    }

    //endregion
    //region Tests
    //region sanitizeFileName(String)

    @ParameterizedTest
    @MethodSource("validFileNames")
    @DisplayName("sanitizeFileName(String) не изменяет допустимое имя файла")
    void sanitizeFileName_fileNameIsValid_returnsSameFileName(String rawFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(rawFileName);
    }

    @Test
    @DisplayName("sanitizeFileName(String) приводит имя файла к нормализованной форме Unicode NFC")
    void sanitizeFileName_fileNameIsInNfd_returnsFileNameInNfc() {

        String fileName = "Отчёт й.pdf";

        assertThat(FileUtils.sanitizeFileName(Normalizer.normalize(fileName, Normalizer.Form.NFD)))
            .isEqualTo(Normalizer.normalize(fileName, Normalizer.Form.NFC));
    }

    @ParameterizedTest
    @MethodSource("fileNamesWithPath")
    @DisplayName("sanitizeFileName(String) отбрасывает путь")
    void sanitizeFileName_fileNameContainsPath_returnsFileNameWithoutPath(String rawFileName, String expectedFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(expectedFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesWithDisallowedChars")
    @DisplayName("sanitizeFileName(String) заменяет последовательности недопустимых символов на _")
    void sanitizeFileName_fileNameContainsDisallowedChars_replacesThemWithUnderscore(
        String rawFileName,
        String expectedFileName
    ) {
        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(expectedFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesWithLeadingDotsAndSpaces")
    @DisplayName("sanitizeFileName(String) заменяет последовательности точек и пробелов в начале имени на _")
    void sanitizeFileName_fileNameStartsWithDotsOrSpaces_replacesThemWithUnderscore(
        String rawFileName,
        String expectedFileName
    ) {
        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(expectedFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesWithTrailingDotsAndSpaces")
    @DisplayName("sanitizeFileName(String) убирает точки и пробелы в конце имени")
    void sanitizeFileName_fileNameEndsWithDotsOrSpaces_removesThem(String rawFileName, String expectedFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(expectedFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesReservedInWindows")
    @DisplayName("sanitizeFileName(String) экранирует имена, зарезервированные в Windows")
    void sanitizeFileName_fileNameIsReservedInWindows_escapesIt(String rawFileName, String expectedFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(expectedFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesSimilarToReservedInWindows")
    @DisplayName("sanitizeFileName(String) не экранирует имена, похожие на зарезервированные в Windows")
    void sanitizeFileName_fileNameIsSimilarToReservedInWindows_returnsSameFileName(String rawFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo(rawFileName);
    }

    @ParameterizedTest
    @MethodSource("fileNamesEmptyAfterSanitizing")
    @DisplayName("sanitizeFileName(String) возвращает имя по умолчанию, если после очистки от имени ничего не осталось")
    void sanitizeFileName_fileNameIsEmptyAfterSanitizing_returnsDefaultFileName(String rawFileName) {

        assertThat(FileUtils.sanitizeFileName(rawFileName))
            .isEqualTo("file");
    }

    @ParameterizedTest
    @MethodSource("longFileNames")
    @DisplayName("sanitizeFileName(String) обрезает имя до 200 байт UTF-8, по возможности сохраняя расширение")
    void sanitizeFileName_fileNameIsTooLong_truncatesIt(String rawFileName, String expectedFileName) {

        String fileName = FileUtils.sanitizeFileName(rawFileName);

        assertThat(fileName)
            .isEqualTo(expectedFileName);

        assertThat(fileName.getBytes(StandardCharsets.UTF_8))
            .hasSizeLessThanOrEqualTo(200);
    }

    @Test
    @DisplayName("sanitizeFileName(String) бросает NullPointerException, если в качестве rawFileName передан null")
    void sanitizeFileName_rawFileNameIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> FileUtils.sanitizeFileName(null))
            .withMessage("rawFileName");
    }

    //endregion
    //endregion
}
