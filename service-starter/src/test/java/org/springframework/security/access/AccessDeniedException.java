package org.springframework.security.access;

/** Заглушка исключения Spring Security: перехватчик распознаёт его по названию класса. */
public class AccessDeniedException extends RuntimeException {
  public AccessDeniedException(String message) {
    super(message);
  }
}
