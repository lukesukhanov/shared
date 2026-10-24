package ru.lukesv.shared.utils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nimbusds.jwt.proc.JWTProcessor;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.lukesv.shared.constants.JwtClaims;
import ru.lukesv.shared.exceptions.InvalidJwtException;

/** Вспомогательные методы для работы с JWT. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtUtils {
  // region Public static

  /**
   * Создаёт процессор для работы с подписанным JWT.
   *
   * @param jwkSetUrlString Эндпойнт с набором публичных ключей для проверки подписи токенов.
   * @param expectedIssuer Ожидаемый издатель токенов.
   * @param expectedAudience Ожидаемая аудитория, для которой выпускаются токены.
   * @return Процессор для работы с подписанным JWT.
   * @throws NullPointerException Если в качестве любого из аргументов передан {@code null}.
   * @throws IllegalArgumentException Если передан некорректный эндпойнт с набором публичных ключей
   *     для проверки подписи токенов.
   */
  public static ConfigurableJWTProcessor<SecurityContext> createSignedJwtProcessor(
      String jwkSetUrlString, String expectedIssuer, String expectedAudience) {
    Objects.requireNonNull(jwkSetUrlString, "jwkSetUrlString");
    Objects.requireNonNull(expectedIssuer, "expectedIssuer");
    Objects.requireNonNull(expectedAudience, "expectedAudience");
    URL jwkSetUrl;

    try {
      jwkSetUrl = URI.create(jwkSetUrlString).toURL();
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException(
          "JWK set URL '%s' is invalid".formatted(jwkSetUrlString), e);
    }

    JWKSource<SecurityContext> jwkSource = JWKSourceBuilder.create(jwkSetUrl).build();
    ConfigurableJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
    processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource));
    JWTClaimsSet exactMatchClaims = new JWTClaimsSet.Builder().issuer(expectedIssuer).build();
    Set<String> requiredClaims = Set.of(JwtClaims.SUB, JwtClaims.EXP);
    processor.setJWTClaimsSetVerifier(
        new DefaultJWTClaimsVerifier<>(
            Set.of(expectedAudience), exactMatchClaims, requiredClaims, null));
    return processor;
  }

  /**
   * Проверяет корректность подписанного JWT.
   *
   * @param signedJwt Подписанный JWT.
   * @param processor Процессор для обработки подписанных JWT.
   * @return Клеймы подписанного JWT.
   * @throws NullPointerException Если в качестве любого из аргументов передан {@code null}.
   * @throws InvalidJwtException Если JWT не прошёл проверку (формат, подпись или клеймы).
   * @throws JOSEException В случае недоступности набора ключей или ошибки криптографии.
   */
  public static JWTClaimsSet validateSignedJwt(
      String signedJwt, JWTProcessor<SecurityContext> processor)
      throws InvalidJwtException, JOSEException {
    Objects.requireNonNull(signedJwt, "signedJwt");
    Objects.requireNonNull(processor, "processor");

    try {
      return processor.process(signedJwt, null);
    } catch (ParseException | BadJOSEException e) {
      throw new InvalidJwtException(e);
    }
  }

  /**
   * Возвращает клеймы подписанного JWT без проверки подписи.
   *
   * @param signedJwt Подписанный JWT.
   * @return Клеймы подписанного JWT.
   * @throws NullPointerException Если в качестве {@code signedJwt} передан {@code null}.
   * @throws IllegalArgumentException Если не получилось распарсить JWT.
   */
  public static JWTClaimsSet parseJwtUnverified(String signedJwt) {
    Objects.requireNonNull(signedJwt, "signedJwt");

    try {
      return SignedJWT.parse(signedJwt).getJWTClaimsSet();
    } catch (ParseException e) {
      throw new IllegalArgumentException("Failed to parse signed JWT", e);
    }
  }

  /**
   * Возвращает дату истечения срока действия подписанного JWT без проверки подписи.
   *
   * @param signedJwt Подписанный JWT.
   * @return Дата истечения срока действия подписанного JWT.
   * @throws NullPointerException Если в качестве {@code signedJwt} передан {@code null}.
   * @throws IllegalArgumentException Если не получилось получить клейм из JWT.
   */
  public static Optional<Instant> parseExpirationTimeUnverified(String signedJwt) {
    Objects.requireNonNull(signedJwt, "signedJwt");
    Date expClaimValue = parseJwtUnverified(signedJwt).getExpirationTime();

    if (expClaimValue == null) {
      return Optional.empty();
    }

    return Optional.of(expClaimValue.toInstant());
  }

  /**
   * Возвращает текстовый клейм подписанного JWT без проверки подписи.
   *
   * @param signedJwt Подписанный JWT.
   * @param claimName Название клейма.
   * @return Текстовый клейм подписанного JWT.
   * @throws NullPointerException Если в качестве любого из аргументов передан {@code null}.
   * @throws IllegalArgumentException Если не получилось получить клейм из JWT.
   */
  public static Optional<String> parseStringClaimUnverified(String signedJwt, String claimName) {
    Objects.requireNonNull(signedJwt, "signedJwt");
    Objects.requireNonNull(claimName, "claimName");

    try {
      return Optional.ofNullable(parseJwtUnverified(signedJwt).getStringClaim(claimName));
    } catch (ParseException e) {
      throw new IllegalArgumentException(
          "Failed to get claim '%s' from signed JWT".formatted(claimName), e);
    }
  }

  /**
   * Возвращает клейм JWT.
   *
   * @param jwtClaims Клеймы JWT.
   * @param claimName Название клейма.
   * @return Текстовый клейм JWT.
   * @throws NullPointerException Если в качестве любого из аргументов передан {@code null}.
   * @throws IllegalArgumentException Если не получилось получить клейм из JWT.
   */
  public static Optional<String> parseStringClaim(JWTClaimsSet jwtClaims, String claimName) {
    Objects.requireNonNull(jwtClaims, "jwtClaims");
    Objects.requireNonNull(claimName, "claimName");

    try {
      return Optional.ofNullable(jwtClaims.getStringClaim(claimName));
    } catch (ParseException e) {
      throw new IllegalArgumentException(
          "Failed to get claim '%s' from JWT".formatted(claimName), e);
    }
  }

  // endregion
}
