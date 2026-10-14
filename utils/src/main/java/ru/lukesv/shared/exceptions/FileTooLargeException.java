package ru.lukesv.shared.exceptions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Исключение, связанное с тем, что файл слишком большой.
 */
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class FileTooLargeException extends Exception { }
