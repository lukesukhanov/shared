package ru.lukesv.shared.utils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.text.StringEscapeUtils;
import org.jspecify.annotations.Nullable;

/** Вспомогательные методы для работы с редиректами. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RedirectUtils {
  // region Constants

  /** Множество допустимых схем URI для редиректа пользователя. */
  private static final Set<String> ALLOWED_REDIRECT_URI_SCHEMES = Set.of("https");

  // endregion
  // region Public static

  /**
   * Возвращает HTML для редиректа пользователя.
   *
   * <p>Проверяются схема URI и наличие хоста, сам хост не проверяется.<br>
   * Метод не защищает от open redirect, поэтому передавать в него можно только URI, сформированный
   * на сервере из доверенных данных.<br>
   * URI, полученный от пользователя (например, из параметра запроса), перед вызовом нужно сверить с
   * белым списком хостов.
   *
   * @param redirectUri URI для редиректа пользователя.
   * @return HTML для редиректа пользователя.
   * @throws NullPointerException Если в качестве {@code redirectUri} передан {@code null}.
   * @throws IllegalArgumentException Если URI для редиректа пользователя не корректен.
   */
  public static String getHtmlForRedirect(@Nullable String redirectUri) {
    Objects.requireNonNull(redirectUri, "redirectUri");
    RedirectUtils.requireAllowedRedirectUri(redirectUri);
    String escapedRedirectUri = StringEscapeUtils.escapeHtml4(redirectUri);
    return """
            <!DOCTYPE HTML>
            <html lang="ru" dir="ltr">
                <head>
                    <meta charset="utf-8" />
                    <meta name="robots" content="noindex, nofollow" />
                    <meta name="viewport" content="width=device-width, initial-scale=1" />
                    <meta http-equiv="refresh" content="0; url=%1$s" />
                    <title>Перенаправление</title>
                </head>
                <body>
                    Если перенаправление не произошло, перейдите по <a href="%1$s">ссылке</a>.
                </body>
            </html>"""
        .formatted(escapedRedirectUri);
  }

  // endregion
  // region Private static

  /**
   * Проверяет корректность указанного URI для редиректа пользователя.
   *
   * @param redirectUriString URI для редиректа пользователя.
   * @throws IllegalArgumentException Если URI для редиректа пользователя не корректен.
   */
  private static void requireAllowedRedirectUri(String redirectUriString) {
    URI redirectUri;
    try {
      redirectUri = new URI(redirectUriString);
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException("Incorrect format of redirect URI", e);
    }
    String scheme = redirectUri.getScheme();
    if (scheme == null || !ALLOWED_REDIRECT_URI_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT))) {
      throw new IllegalArgumentException(
          "Scheme '%s' is not allowed for redirect URI".formatted(scheme));
    }
    if (redirectUri.isOpaque() || redirectUri.getHost() == null) {
      throw new IllegalArgumentException("Redirect URI must be hierarchical and contain a host");
    }
  }

  // endregion
}
