package org.springframework.security.access;

import java.io.Serial;

/** Заглушка исключения Spring Security: перехватчик распознаёт его по названию класса. */
public class AccessDeniedException extends RuntimeException {
  @Serial private static final long serialVersionUID = 1L;

  public AccessDeniedException(String message) {
    super(message);
  }
}
