package ru.lukesv.shared.utils;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Вспомогательные методы для работы с заголовками Fetch Metadata.
 *
 * <p>Браузер сам ставит заголовок {@code Sec-Fetch-Site}, и страница не может его подделать. По
 * нему отличаются запросы с собственного origin от запросов с других origin, включая поддомены и
 * другие порты того же сайта, от которых не защищает {@code SameSite=Strict}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FetchMetadataUtils {
  // region Constants

  /** Название заголовка, сообщающего, откуда браузер отправил запрос. */
  public static final String SEC_FETCH_SITE_HEADER = "Sec-Fetch-Site";

  /** Безопасные HTTP методы, которые не должны менять состояние. */
  private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

  /**
   * Значения {@code Sec-Fetch-Site}, при которых изменяющий запрос разрешён: запрос с того же
   * origin или запрос, инициированный самим пользователем (адресная строка, закладка).
   */
  private static final Set<String> ALLOWED_SEC_FETCH_SITES = Set.of("same-origin", "none");

  // endregion
  // region Public static

  /**
   * Является ли запрос изменяющим запросом, который браузер отправил с другого origin?
   *
   * <p>Безопасные методы ({@code GET}, {@code HEAD}, {@code OPTIONS}, {@code TRACE}) не
   * проверяются. Запрос без {@code Sec-Fetch-Site} не считается межоригинным: его отправил не
   * браузер (например, сервер-сервер) или браузер без поддержки Fetch Metadata.
   *
   * @param method HTTP метод запроса.
   * @param secFetchSite Значение заголовка {@code Sec-Fetch-Site} или {@code null}, если его нет.
   * @return Является ли запрос изменяющим запросом с другого origin?
   * @throws NullPointerException Если в качестве {@code method} передан {@code null}.
   */
  public static boolean isCrossOriginUnsafeRequest(String method, @Nullable String secFetchSite) {
    Objects.requireNonNull(method, "method");

    if (SAFE_METHODS.contains(method) || secFetchSite == null) {
      return false;
    }

    return !ALLOWED_SEC_FETCH_SITES.contains(secFetchSite.trim().toLowerCase(Locale.ROOT));
  }

  // endregion
}
