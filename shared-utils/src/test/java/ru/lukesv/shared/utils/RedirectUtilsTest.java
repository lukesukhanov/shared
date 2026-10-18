package ru.lukesv.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class RedirectUtilsTest {
  // region Test sources

  private static Stream<String> allowedRedirectUris() {
    return Stream.of(
        "https://example.com",
        "https://example.com/path?query=1#fragment",
        "HTTPS://Example.com/",
        "https://example.com:8443/path",
        "https://127.0.0.1/path",
        "https://[::1]/path");
  }

  private static Stream<Arguments> redirectUrisWithDisallowedScheme() {
    return Stream.of(
        arguments("http://example.com", "http"),
        arguments("ftp://example.com", "ftp"),
        arguments("javascript:alert(1)", "javascript"),
        arguments("data:text/html,test", "data"),
        arguments("/path", null),
        arguments("//example.com/path", null),
        arguments("", null));
  }

  // endregion
  // region Tests
  // region getHtmlForRedirect(String)

  @ParameterizedTest
  @MethodSource("allowedRedirectUris")
  @DisplayName("getHtmlForRedirect(String) возвращает HTML с редиректом на указанный URI")
  void getHtmlForRedirect_uriIsAllowed_returnsHtmlWithRedirect(String redirectUri) {
    assertThat(RedirectUtils.getHtmlForRedirect(redirectUri))
        .startsWith("<!DOCTYPE HTML>")
        .contains("<meta http-equiv=\"refresh\" content=\"0; url=" + redirectUri + "\" />")
        .contains("<a href=\"" + redirectUri + "\">");
  }

  @Test
  @DisplayName("getHtmlForRedirect(String) экранирует URI в HTML")
  void getHtmlForRedirect_uriContainsSpecialChars_escapesUri() {
    assertThat(RedirectUtils.getHtmlForRedirect("https://example.com/?a=1&b='2'"))
        .contains("url=https://example.com/?a=1&amp;b='2'\"")
        .contains("<a href=\"https://example.com/?a=1&amp;b='2'\">")
        .doesNotContain("a=1&b");
  }

  @ParameterizedTest
  @MethodSource("redirectUrisWithDisallowedScheme")
  @DisplayName(
      "getHtmlForRedirect(String) бросает IllegalArgumentException, если схема URI не разрешена")
  void getHtmlForRedirect_schemeIsDisallowed_throwsIllegalArgumentException(
      String redirectUri, String scheme) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> RedirectUtils.getHtmlForRedirect(redirectUri))
        .withMessage("Scheme '%s' is not allowed for redirect URI", scheme);
  }

  @ParameterizedTest
  @ValueSource(strings = {"https:example.com", "https:///path", "https://my_host.example/path"})
  @DisplayName(
      "getHtmlForRedirect(String) бросает IllegalArgumentException, если URI не иерархический или "
          + "не содержит хост")
  void getHtmlForRedirect_uriIsOpaqueOrDoesntContainHost_throwsIllegalArgumentException(
      String redirectUri) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> RedirectUtils.getHtmlForRedirect(redirectUri))
        .withMessage("Redirect URI must be hierarchical and contain a host");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "https://exa mple.com",
        "https://example.com/\"><script>alert(1)</script>",
        "https://example.com/\\path",
        ":example.com"
      })
  @DisplayName(
      "getHtmlForRedirect(String) бросает IllegalArgumentException, если формат URI не корректен")
  void getHtmlForRedirect_uriIsMalformed_throwsIllegalArgumentException(String redirectUri) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> RedirectUtils.getHtmlForRedirect(redirectUri))
        .withMessage("Incorrect format of redirect URI");
  }

  @Test
  @DisplayName(
      "getHtmlForRedirect(String) бросает NullPointerException, если в качестве redirectUri "
          + "передан null")
  void getHtmlForRedirect_redirectUriIsNull_throwsNullPointerException() {
    assertThatNullPointerException()
        .isThrownBy(() -> RedirectUtils.getHtmlForRedirect(null))
        .withMessage("redirectUri");
  }

  // endregion
  // endregion
}
