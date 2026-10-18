package ru.lukesv.shared.utils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.lukesv.shared.exceptions.InvalidJwtException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class JwtUtilsTest {
    //region Constants

    private static final String TEST_AUDIENCE = "test_audience";

    private static final String TEST_ISSUER = "https://test.com";

    private static final String TEST_JWK_SET_PATH = "/jwks";

    private static final String TEST_SIGNING_KEY_ID = "test_signing_key_id";

    private static final String TEST_SUBJECT = "test_subject";

    //endregion
    //region Static fields

    private static HttpServer jwkSetServer;

    private static ConfigurableJWTProcessor<SecurityContext> jwtProcessor;

    private static RSAKey signingKey;

    //endregion
    //region Private static

    private static JWTClaimsSet.Builder validClaims() {

        Instant now = Instant.now();
        return new JWTClaimsSet.Builder()
            .issuer(TEST_ISSUER)
            .audience(TEST_AUDIENCE)
            .subject(TEST_SUBJECT)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plus(5, ChronoUnit.MINUTES)));
    }

    private static String sign(JWTClaimsSet claims, RSAKey key) throws JOSEException {

        return sign(
            claims,
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
            new RSASSASigner(key)
        );
    }

    private static String sign(JWTClaimsSet claims, JWSHeader header, JWSSigner signer) throws JOSEException {

        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(signer);

        return jwt.serialize();
    }

    private static String jwkSetUrl(HttpServer server) {

        InetSocketAddress address = server.getAddress();
        return "http://%s:%d%s".formatted(address.getHostString(), address.getPort(), TEST_JWK_SET_PATH);
    }

    //endregion
    //region Test sources

    private static Stream<Arguments> nullArgumentsOfCreateSignedJwtProcessor() {

        return Stream.of(
            arguments(null, TEST_ISSUER, TEST_AUDIENCE, "jwkSetUrlAsString"),
            arguments("http://localhost/jwks", null, TEST_AUDIENCE, "expectedIssuer"),
            arguments("http://localhost/jwks", TEST_ISSUER, null, "expectedAudience")
        );
    }

    private static Stream<Named<JWTClaimsSet>> invalidClaimsSets() {

        Instant now = Instant.now();

        return Stream.of(
            named(
                "истёк срок действия",
                validClaims().expirationTime(Date.from(now.minus(5, ChronoUnit.MINUTES))).build()
            ),
            named(
                "срок действия ещё не наступил",
                validClaims().notBeforeTime(Date.from(now.plus(5, ChronoUnit.MINUTES))).build()
            ),
            named("чужой издатель", validClaims().issuer("https://other.example.com").build()),
            named("чужая аудитория", validClaims().audience("other-audience").build()),
            named("нет клейма iss", validClaims().issuer(null).build()),
            named("нет клейма aud", validClaims().audience((String) null).build()),
            named("нет клейма sub", validClaims().subject(null).build()),
            named("нет клейма exp", validClaims().expirationTime(null).build())
        );
    }

    //endregion
    //region Setup

    @BeforeAll
    static void setUp() throws JOSEException, IOException {

        signingKey = new RSAKeyGenerator(2048).keyID(TEST_SIGNING_KEY_ID).generate();
        byte[] jwkSet = new JWKSet(signingKey.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);

        jwkSetServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        jwkSetServer.createContext(
            TEST_JWK_SET_PATH,
            (HttpExchange exchange) -> {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, jwkSet.length);
                try (OutputStream body = exchange.getResponseBody()) {

                    body.write(jwkSet);
                }
            }
        );

        jwkSetServer.start();
        jwtProcessor = JwtUtils.createSignedJwtProcessor(jwkSetUrl(jwkSetServer), TEST_ISSUER, TEST_AUDIENCE);
    }

    @AfterAll
    static void tearDown() {

        jwkSetServer.stop(0);
    }

    //endregion
    //region Tests
    //region createSignedJwtProcessor(String, String, String)

    @ParameterizedTest
    @MethodSource("nullArgumentsOfCreateSignedJwtProcessor")
    @DisplayName("createSignedJwtProcessor(String, String, String) бросает NullPointerException, если передан null")
    void createSignedJwtProcessor_argumentIsNull_throwsNullPointerException(
        String jwkSetUrlAsString,
        String expectedIssuer,
        String expectedAudience,
        String expectedMessage
    ) {
        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.createSignedJwtProcessor(jwkSetUrlAsString, expectedIssuer, expectedAudience))
            .withMessage(expectedMessage);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not a url", "/relative/jwks", "unknown://localhost/jwks"})
    @DisplayName(
        "createSignedJwtProcessor(String, String, String) бросает IllegalArgumentException, если передан некорректный "
            + "эндпойнт с набором публичных ключей"
    )
    void createSignedJwtProcessor_jwkSetUrlIsInvalid_throwsIllegalArgumentException(String jwkSetUrlAsString) {

        assertThatIllegalArgumentException()
            .isThrownBy(() -> JwtUtils.createSignedJwtProcessor(jwkSetUrlAsString, TEST_ISSUER, TEST_AUDIENCE));
    }

    //endregion
    //region validateSignedJwt(String, JWTProcessor)

    @Test
    @DisplayName("validateSignedJwt(String, JWTProcessor) возвращает клеймы корректного JWT")
    void validateSignedJwt_jwtIsValid_returnsClaims() throws Exception {

        JWTClaimsSet claims = validClaims().build();

        assertThat(JwtUtils.validateSignedJwt(sign(claims, signingKey), jwtProcessor).toJSONObject())
            .isEqualTo(claims.toJSONObject());
    }

    @ParameterizedTest
    @MethodSource("invalidClaimsSets")
    @DisplayName("validateSignedJwt(String, JWTProcessor) бросает InvalidJwtException, если клеймы JWT некорректны")
    void validateSignedJwt_claimsAreInvalid_throwsInvalidJwtException(JWTClaimsSet claims) throws Exception {

        String signedJwt = sign(claims, signingKey);

        assertThatExceptionOfType(InvalidJwtException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, jwtProcessor));
    }

    @Test
    @DisplayName(
        "validateSignedJwt(String, JWTProcessor) бросает InvalidJwtException, если JWT подписан чужим ключом с тем же kid"
    )
    void validateSignedJwt_jwtIsSignedWithForeignKey_throwsInvalidJwtException() throws Exception {

        String signedJwt = sign(validClaims().build(), new RSAKeyGenerator(2048).keyID(TEST_SIGNING_KEY_ID).generate());

        assertThatExceptionOfType(InvalidJwtException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, jwtProcessor));
    }

    @Test
    @DisplayName("validateSignedJwt(String, JWTProcessor) бросает InvalidJwtException, если JWT подписан не RS256")
    void validateSignedJwt_jwtIsSignedWithHs256_throwsInvalidJwtException() throws Exception {

        String signedJwt = sign(
            validClaims().build(),
            new JWSHeader.Builder(JWSAlgorithm.HS256).keyID(TEST_SIGNING_KEY_ID).build(),
            new MACSigner("x".repeat(32))
        );

        assertThatExceptionOfType(InvalidJwtException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, jwtProcessor));
    }

    @Test
    @DisplayName("validateSignedJwt(String, JWTProcessor) бросает InvalidJwtException, если JWT не подписан")
    void validateSignedJwt_jwtIsUnsigned_throwsInvalidJwtException() {

        String plainJwt = new PlainJWT(validClaims().build()).serialize();

        assertThatExceptionOfType(InvalidJwtException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(plainJwt, jwtProcessor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not-a-jwt", "a.b.c"})
    @DisplayName("validateSignedJwt(String, JWTProcessor) бросает InvalidJwtException, если JWT имеет неверный формат")
    void validateSignedJwt_jwtIsMalformed_throwsInvalidJwtException(String signedJwt) {

        assertThatExceptionOfType(InvalidJwtException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, jwtProcessor));
    }

    @Test
    @DisplayName(
        "validateSignedJwt(String, JWTProcessor) бросает JOSEException, если набор публичных ключей недоступен"
    )
    void validateSignedJwt_jwkSetIsUnavailable_throwsJoseException() throws Exception {

        HttpServer stoppedServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        String unavailableJwkSetUrl = jwkSetUrl(stoppedServer);
        stoppedServer.stop(0);

        ConfigurableJWTProcessor<SecurityContext> unavailableJwkSetProcessor =
            JwtUtils.createSignedJwtProcessor(unavailableJwkSetUrl, TEST_ISSUER, TEST_AUDIENCE);

        String signedJwt = sign(validClaims().build(), signingKey);

        assertThatExceptionOfType(JOSEException.class)
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, unavailableJwkSetProcessor));
    }

    @Test
    @DisplayName(
        "validateSignedJwt(String, JWTProcessor) бросает NullPointerException, если в качестве signedJwt передан null"
    )
    void validateSignedJwt_signedJwtIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.validateSignedJwt(null, jwtProcessor))
            .withMessage("signedJwt");
    }

    @Test
    @DisplayName(
        "validateSignedJwt(String, JWTProcessor) бросает NullPointerException, если в качестве processor передан null"
    )
    void validateSignedJwt_processorIsNull_throwsNullPointerException() throws Exception {

        String signedJwt = sign(validClaims().build(), signingKey);

        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.validateSignedJwt(signedJwt, null))
            .withMessage("processor");
    }

    //endregion
    //region getSignedJwtExpiresDateWithoutSignatureVerification(String)

    @Test
    @DisplayName("getSignedJwtExpiresDateWithoutSignatureVerification(String) возвращает дату истечения срока действия")
    void getSignedJwtExpiresDateWithoutSignatureVerification_expIsPresent_returnsIt() throws Exception {

        Instant expiresAt = Instant.now().truncatedTo(ChronoUnit.SECONDS).plus(5, ChronoUnit.MINUTES);

        String signedJwt = sign(validClaims().expirationTime(Date.from(expiresAt)).build(), signingKey);

        assertThat(JwtUtils.getSignedJwtExpiresDateWithoutSignatureVerification(signedJwt))
            .contains(expiresAt);
    }

    @Test
    @DisplayName(
        "getSignedJwtExpiresDateWithoutSignatureVerification(String) возвращает пустой Optional, если клейма exp нет"
    )
    void getSignedJwtExpiresDateWithoutSignatureVerification_expIsAbsent_returnsEmpty() throws Exception {

        String signedJwt = sign(validClaims().expirationTime(null).build(), signingKey);

        assertThat(JwtUtils.getSignedJwtExpiresDateWithoutSignatureVerification(signedJwt))
            .isEmpty();
    }

    @Test
    @DisplayName(
        "getSignedJwtExpiresDateWithoutSignatureVerification(String) не проверяет подпись и срок действия JWT"
    )
    void getSignedJwtExpiresDateWithoutSignatureVerification_jwtIsUnverifiable_returnsExp() throws Exception {

        Instant expiredAt = Instant.now().truncatedTo(ChronoUnit.SECONDS).minus(5, ChronoUnit.MINUTES);

        String signedJwt = sign(
            validClaims().expirationTime(Date.from(expiredAt)).build(),
            new RSAKeyGenerator(2048).keyID("foreign-key").generate()
        );

        assertThat(JwtUtils.getSignedJwtExpiresDateWithoutSignatureVerification(signedJwt))
            .contains(expiredAt);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not-a-jwt", "a.b.c"})
    @DisplayName(
        "getSignedJwtExpiresDateWithoutSignatureVerification(String) бросает IllegalArgumentException, если JWT имеет "
            + "неверный формат"
    )
    void getSignedJwtExpiresDateWithoutSignatureVerification_jwtIsMalformed_throwsIllegalArgumentException(
        String signedJwt
    ) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> JwtUtils.getSignedJwtExpiresDateWithoutSignatureVerification(signedJwt))
            .withMessage("Failed to get claim 'exp' from signed JWT");
    }

    @Test
    @DisplayName(
        "getSignedJwtExpiresDateWithoutSignatureVerification(String) бросает NullPointerException, если в качестве "
            + "signedJwt передан null"
    )
    void getSignedJwtExpiresDateWithoutSignatureVerification_signedJwtIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.getSignedJwtExpiresDateWithoutSignatureVerification(null))
            .withMessage("signedJwt");
    }

    //endregion
    //region getSignedJwtStringClaimWithoutSignatureVerification(String, String)

    @Test
    @DisplayName("getSignedJwtStringClaimWithoutSignatureVerification(String, String) возвращает текстовый клейм")
    void getSignedJwtStringClaimWithoutSignatureVerification_claimIsPresent_returnsIt() throws Exception {

        String signedJwt = sign(validClaims().build(), signingKey);

        assertThat(JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, "sub"))
            .contains(TEST_SUBJECT);
    }

    @Test
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) возвращает пустой Optional, если клейма "
            + "нет"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_claimIsAbsent_returnsEmpty() throws Exception {

        String signedJwt = sign(validClaims().build(), signingKey);

        assertThat(JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, "nonce"))
            .isEmpty();
    }

    @Test
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) не проверяет подпись и срок действия JWT"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_jwtIsUnverifiable_returnsClaim() throws Exception {

        String signedJwt = sign(
            validClaims().expirationTime(Date.from(Instant.now().minus(5, ChronoUnit.MINUTES))).build(),
            new RSAKeyGenerator(2048).keyID("foreign-key").generate()
        );

        assertThat(JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, "sub"))
            .contains(TEST_SUBJECT);
    }

    @Test
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) бросает IllegalArgumentException, если "
            + "клейм не текстовый"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_claimIsNotString_throwsIllegalArgumentException()
        throws Exception {

        String signedJwt = sign(validClaims().claim("count", 42).build(), signingKey);

        assertThatIllegalArgumentException()
            .isThrownBy(() -> JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, "count"))
            .withMessage("Failed to get claim 'count' from signed JWT");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not-a-jwt", "a.b.c"})
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) бросает IllegalArgumentException, если JWT "
            + "имеет неверный формат"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_jwtIsMalformed_throwsIllegalArgumentException(
        String signedJwt
    ) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, "sub"))
            .withMessage("Failed to get claim 'sub' from signed JWT");
    }

    @Test
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) бросает NullPointerException, если в "
            + "качестве signedJwt передан null"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_signedJwtIsNull_throwsNullPointerException() {

        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(null, "sub"))
            .withMessage("signedJwt");
    }

    @Test
    @DisplayName(
        "getSignedJwtStringClaimWithoutSignatureVerification(String, String) бросает NullPointerException, если в "
            + "качестве claimName передан null"
    )
    void getSignedJwtStringClaimWithoutSignatureVerification_claimNameIsNull_throwsNullPointerException()
        throws Exception {

        String signedJwt = sign(validClaims().build(), signingKey);

        assertThatNullPointerException()
            .isThrownBy(() -> JwtUtils.getSignedJwtStringClaimWithoutSignatureVerification(signedJwt, null))
            .withMessage("claimName");
    }

    //endregion
    //endregion
}
