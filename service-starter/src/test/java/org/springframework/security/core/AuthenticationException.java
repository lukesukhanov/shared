package org.springframework.security.core;

/** Заглушка исключения Spring Security: перехватчик распознаёт его по названию класса. */
public abstract class AuthenticationException extends RuntimeException {
  protected AuthenticationException(String message) {
    super(message);
  }
}
