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
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.lukesv.shared.constants.JwtClaims;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Вспомогательные методы для работы с JWT.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtUtils {
    //region Public static

    /**
     * Создаёт процессор для работы с подписанным JWT.
     *
     * @param jwkSetUrlAsString Эндпойнт с набором публичных ключей для проверки подписи токенов.
     * @param expectedIssuer Ожидаемый издатель токенов.
     * @param expectedAudience Ожидаемая аудитория, для которой выпускаются токены.
     *
     * @return Процессор для работы с подписанным JWT.
     *
     * @throws NullPointerException Если в качестве {@code jwkSetUrlAsString} передан {@code null}.
     * @throws NullPointerException Если в качестве {@code expectedIssuer} передан {@code null}.
     * @throws NullPointerException Если в качестве {@code expectedAudience} передан {@code null}.
     * @throws IllegalArgumentException Если передан некорректный эндпойнт с набором публичных ключей для проверки
     * подписи токенов.
     */
    public static ConfigurableJWTProcessor<SecurityContext> createSignedJwtProcessor(
        String jwkSetUrlAsString,
        String expectedIssuer,
        String expectedAudience
    ) {
        Objects.requireNonNull(jwkSetUrlAsString, "jwkSetUrlAsString");
        Objects.requireNonNull(expectedIssuer, "expectedIssuer");
        Objects.requireNonNull(expectedAudience, "expectedAudience");

        URL jwkSetUrl;
        try {

            jwkSetUrl = URI.create(jwkSetUrlAsString).toURL();
        }
        catch (MalformedURLException e) {

            throw new IllegalArgumentException("Invalid JWK set URL: " + jwkSetUrlAsString,e);
        }

        JWKSource<SecurityContext> jwkSource = JWKSourceBuilder.create(jwkSetUrl).build();

        ConfigurableJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource));

        JWTClaimsSet exactMatchClaims =
            new JWTClaimsSet.Builder()
                .issuer(expectedIssuer)
                .build();

        Set<String> requiredClaims = Set.of(JwtClaims.SUB, JwtClaims.EXP);

        processor.setJWTClaimsSetVerifier(
            new DefaultJWTClaimsVerifier<>(Set.of(expectedAudience), exactMatchClaims, requiredClaims, null)
        );

        return processor;
    }

    /**
     * Проверяет корректность подписанного JWT.
     *
     * @param signedJwt Подписанный JWT.
     * @param processor Процессор для обработки подписанных JWT.
     *
     * @return Набор клеймов подписанного JWT.
     *
     * @throws NullPointerException Если в качестве {@code signedJwt} передан {@code null}.
     * @throws NullPointerException Если в качестве {@code processor} передан {@code null}.
     * @throws IllegalStateException В случае некорректного подписанного JWT.
     */
    public static JWTClaimsSet validateSignedJwt(String signedJwt, JWTProcessor<SecurityContext> processor) {

        Objects.requireNonNull(signedJwt, "signedJwt");
        Objects.requireNonNull(processor, "processor");

        try {

            return processor.process(signedJwt, null);
        }
        catch (ParseException | BadJOSEException | JOSEException e) {

            throw new IllegalStateException(e);
        }
    }

    /**
     * Возвращает дату истечения срока действия подписанного JWT без проверки подписи.
     *
     * @param signedJwt Подписанный JWT.
     *
     * @return Дата истечения срока действия подписанного JWT.
     *
     * @throws NullPointerException Если в качестве {@code signedJwt} передан {@code null}.
     * @throws IllegalStateException Если не получилось получить клейм из JWT.
     */
    public static Optional<Instant> getSignedJwtExpiresDateWithoutSignatureVerifying(String signedJwt) {

        Objects.requireNonNull(signedJwt, "signedJwt");

        try {

            Date expClaimValue = SignedJWT
                .parse(signedJwt)
                .getJWTClaimsSet()
                .getExpirationTime();

            if (expClaimValue == null) {

                return Optional.empty();
            }

            return Optional.of(expClaimValue.toInstant());
        }
        catch (ParseException e) {

            throw new IllegalStateException("Failed to get claim 'exp' from signed JWT", e);
        }
    }

    /**
     * Возвращает текстовый клейм подписанного JWT без проверки подписи.
     *
     * @param signedJwt Подписанный JWT.
     * @param claimName Название клейма.
     *
     * @return Текстовый клейм подписанного JWT.
     *
     * @throws NullPointerException Если в качестве {@code signedJwt} передан {@code null}.
     * @throws NullPointerException Если в качестве {@code claimName} передан {@code null}.
     * @throws IllegalStateException Если не получилось получить клейм из JWT.
     */
    public static Optional<String> getSignedJwtStringClaimWithoutSignatureVerifying(
        String signedJwt,
        String claimName
    ) {
        Objects.requireNonNull(signedJwt, "signedJwt");
        Objects.requireNonNull(claimName, "claimName");

        try {

            return Optional.ofNullable(
                SignedJWT
                    .parse(signedJwt)
                    .getJWTClaimsSet()
                    .getStringClaim(claimName)
            );
        }
        catch (ParseException e) {

            throw new IllegalStateException("Failed to get claim '%s' from signed JWT".formatted(claimName), e);
        }
    }

    //endregion
}
