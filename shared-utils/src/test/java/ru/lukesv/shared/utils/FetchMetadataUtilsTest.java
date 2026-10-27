package ru.lukesv.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FetchMetadataUtilsTest {
  // region Test sources

  private static Stream<Arguments> allowedRequests() {
    return Stream.of(
        arguments("GET", "cross-site"),
        arguments("HEAD", "same-site"),
        arguments("OPTIONS", "cross-site"),
        arguments("TRACE", "cross-site"),
        arguments("POST", "same-origin"),
        arguments("POST", "SAME-ORIGIN"),
        arguments("PUT", " same-origin "),
        arguments("DELETE", "none"),
        arguments("POST", null),
        arguments("PATCH", null));
  }

  private static Stream<Arguments> crossOriginUnsafeRequests() {
    return Stream.of(
        arguments("POST", "same-site"),
        arguments("POST", "cross-site"),
        arguments("PUT", "same-site"),
        arguments("PATCH", "cross-site"),
        arguments("DELETE", "same-site"),
        arguments("POST", ""),
        arguments("POST", "unknown"),
        arguments("get", "cross-site"));
  }

  // endregion
  // region Tests
  // region isCrossOriginUnsafeRequest(String, String)

  @ParameterizedTest
  @MethodSource("allowedRequests")
  @DisplayName(
      "isCrossOriginUnsafeRequest(String, String) пропускает безопасные методы, запросы с того же"
          + " origin и запросы без заголовка")
  void isCrossOriginUnsafeRequest_requestIsAllowed_returnsFalse(
      String method, @Nullable String secFetchSite) {
    assertThat(FetchMetadataUtils.isCrossOriginUnsafeRequest(method, secFetchSite)).isFalse();
  }

  @ParameterizedTest
  @MethodSource("crossOriginUnsafeRequests")
  @DisplayName(
      "isCrossOriginUnsafeRequest(String, String) отклоняет изменяющие запросы с другого origin")
  void isCrossOriginUnsafeRequest_requestIsCrossOriginUnsafe_returnsTrue(
      String method, String secFetchSite) {
    assertThat(FetchMetadataUtils.isCrossOriginUnsafeRequest(method, secFetchSite)).isTrue();
  }

  @Test
  @DisplayName(
      "isCrossOriginUnsafeRequest(String, String) бросает NullPointerException, если в качестве "
          + "method передан null")
  void isCrossOriginUnsafeRequest_methodIsNull_throwsNullPointerException() {
    assertThatNullPointerException()
        .isThrownBy(() -> FetchMetadataUtils.isCrossOriginUnsafeRequest(null, "same-origin"))
        .withMessage("method");
  }

  // endregion
  // endregion
}
