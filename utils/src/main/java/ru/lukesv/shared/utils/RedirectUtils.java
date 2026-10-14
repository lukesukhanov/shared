package ru.lukesv.shared.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Set;

/**
 * Вспомогательные методы для работы с редиректами.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RedirectUtils {
    //region Constants

    /**
     * Множество допустимых схем URI для редиректа пользователя.
     */
    private static final Set<String> ALLOWED_REDIRECT_URI_SCHEMES = Set.of("https");

    /**
     * Шаблон HTML для редиректа пользователя.
     */
    private static final String HTML_FOR_REDIRECT_TEMPLATE = """
        <!DOCTYPE HTML>
        <html lang="ru" dir="ltr">
            <head>
                <title>Перенаправление</title>
                <base href="/" />
                <meta charset="utf-8" />
                <meta name="robots" content="noindex, nofollow" />
                <meta name="viewport" content="width=device-width, initial-scale=1" />
                <meta http-equiv="refresh" content="0; url=%s">
            </head>
            <body>
                Если перенаправление не произошло, перейдите по <a href="%s">ссылке</a>.
            </body>
        </html>""";

    //endregion
    //region Public static

    /**
     * Возвращает HTML для редиректа пользователя.
     *
     * @param redirectUri URI для редиректа пользователя.
     *
     * @return HTML для редиректа пользователя.
     *
     * @throws IllegalArgumentException Если URI для редиректа пользователя не корректен.
     */
    public static String getHtmlForRedirect(String redirectUri) {

        RedirectUtils.requireAllowedRedirectUri(redirectUri);
        String escapedRedirectUri = StringEscapeUtils.escapeHtml4(redirectUri);

        return HTML_FOR_REDIRECT_TEMPLATE.formatted(escapedRedirectUri, escapedRedirectUri);
    }

    //endregion
    //region Private static

    /**
     * Проверяет корректность указанного URI для редиректа пользователя.
     *
     * @param redirectUriString URI для редиректа пользователя.
     *
     * @throws IllegalArgumentException Если URI для редиректа пользователя не корректен.
     */
    private static void requireAllowedRedirectUri(String redirectUriString) {

        URI redirectUri;
        try {

            redirectUri = new URI(redirectUriString);
        }
        catch (URISyntaxException e) {

            LOGGER.error("Incorrect format of redirect URI");
            throw new IllegalArgumentException("Incorrect format of redirect URI");
        }

        String scheme = redirectUri.getScheme();
        if (scheme == null || !ALLOWED_REDIRECT_URI_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT))) {

            throw new IllegalArgumentException("Scheme '%s' is not allowed for redirect URI".formatted(scheme));
        }
    }

    //endregion
}
