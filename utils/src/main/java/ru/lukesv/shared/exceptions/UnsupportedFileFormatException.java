package ru.lukesv.shared.exceptions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Исключение, связанное с тем, что формат файла не поддерживается.
 */
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class UnsupportedFileFormatException extends Exception { }
