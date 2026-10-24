package org.springframework.security.core;

import java.io.Serial;

/** Заглушка исключения Spring Security: перехватчик распознаёт его по названию класса. */
public abstract class AuthenticationException extends RuntimeException {
  @Serial private static final long serialVersionUID = 1L;

  protected AuthenticationException(String message) {
    super(message);
  }
}
