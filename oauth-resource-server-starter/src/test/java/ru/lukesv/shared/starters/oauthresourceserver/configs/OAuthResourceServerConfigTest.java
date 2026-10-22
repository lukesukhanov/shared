package ru.lukesv.shared.starters.oauthresourceserver.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Named.named;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

class OAuthResourceServerConfigTest {
  // region Constants

  private static final String API_PATH = "/api/test";

  private static final String API_RESPONSE = "api";

  private static final String API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME =
      "apiRequestsSecurityFilterChain";

  private static final String ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME =
      "anyRequestsSecurityFilterChain";

  private static final String ERROR_PATH = "/error";

  private static final String ERROR_RESPONSE = "error";

  private static final String NON_API_PATH = "/test";

  private static final String NON_API_RESPONSE = "test";

  // endregion
  // region Static fields

  private static RSAKey foreignSigningKey;

  private static RSAKey signingKey;

  // endregion
  // region Fields

  private final WebApplicationContextRunner contextRunner =
      new WebApplicationContextRunner()
          .withConfiguration(
              AutoConfigurations.of(
                  OAuth2ResourceServerAutoConfiguration.class,
                  OAuth2ResourceServerWebSecurityAutoConfiguration.class,
                  ServletWebSecurityAutoConfiguration.class,
                  OAuthResourceServerConfig.class))
          .withUserConfiguration(TestConfig.class);

  // endregion
  // region Private static

  private static JWTClaimsSet.Builder validClaims() {
    Instant now = Instant.now();
    return new JWTClaimsSet.Builder()
        .subject("test_subject")
        .issueTime(Date.from(now))
        .expirationTime(Date.from(now.plus(5, ChronoUnit.MINUTES)));
  }

  private static String sign(JWTClaimsSet claims, RSAKey key) throws JOSEException {
    SignedJWT jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(), claims);
    jwt.sign(new RSASSASigner(key));
    return jwt.serialize();
  }

  private static String validToken() throws JOSEException {
    return sign(validClaims().build(), signingKey);
  }

  private static String bearer(String token) {
    return "Bearer " + token;
  }

  private static MockHttpServletRequestBuilder errorDispatch(String path) {
    return get(path)
        .with(
            request -> {
              request.setDispatcherType(DispatcherType.ERROR);
              return request;
            });
  }

  private static MockMvc mockMvc(WebApplicationContext context) {
    return MockMvcBuilders.webAppContextSetup(context)
        .addFilters(
            context.getBean(
                AbstractSecurityWebApplicationInitializer.DEFAULT_FILTER_NAME, Filter.class))
        .build();
  }

  // endregion
  // region Test sources

  private static Stream<Named<String>> invalidTokens() throws JOSEException {
    Instant now = Instant.now();
    return Stream.of(
        named(
            "истёк срок действия",
            sign(
                validClaims()
                    .issueTime(Date.from(now.minus(10, ChronoUnit.MINUTES)))
                    .expirationTime(Date.from(now.minus(5, ChronoUnit.MINUTES)))
                    .build(),
                signingKey)),
        named("подписан чужим ключом", sign(validClaims().build(), foreignSigningKey)),
        named("не является JWT", "not_a_jwt"));
  }

  // endregion
  // region Setup

  @BeforeAll
  static void setUp() throws JOSEException {
    signingKey = new RSAKeyGenerator(2048).keyID("test_signing_key_id").generate();
    foreignSigningKey = new RSAKeyGenerator(2048).keyID("foreign_signing_key_id").generate();
  }

  // endregion
  // region Tests
  // region Registration

  @Test
  @DisplayName("Автоконфигурация зарегистрирована в AutoConfiguration.imports")
  void autoConfiguration_isRegisteredInImports() {
    assertThat(
            ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader())
                .getCandidates())
        .contains(OAuthResourceServerConfig.class.getName());
  }

  @Test
  @DisplayName("Контекст содержит только цепочки стартера, цепочки Spring Boot отключены")
  void context_starterIsApplied_containsOnlyStarterSecurityFilterChains() {
    this.contextRunner.run(
        context ->
            assertThat(context.getBeansOfType(SecurityFilterChain.class))
                .containsOnlyKeys(
                    API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME,
                    ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME));
  }

  @Test
  @DisplayName("Цепочка для API запросов заменяется бином сервиса с тем же именем")
  void context_apiRequestsChainIsDefined_usesDefinedChain() {
    SecurityFilterChain chain =
        new DefaultSecurityFilterChain(PathPatternRequestMatcher.withDefaults().matcher("/api/**"));
    this.contextRunner
        .withBean(
            API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME, SecurityFilterChain.class, () -> chain)
        .run(
            context ->
                assertThat(context.getBean(API_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME))
                    .isSameAs(chain));
  }

  @Test
  @DisplayName("Цепочка для остальных запросов заменяется бином сервиса с тем же именем")
  void context_anyRequestsChainIsDefined_usesDefinedChain() {
    SecurityFilterChain chain = new DefaultSecurityFilterChain(AnyRequestMatcher.INSTANCE);
    this.contextRunner
        .withBean(
            ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME, SecurityFilterChain.class, () -> chain)
        .run(
            context ->
                assertThat(context.getBean(ANY_REQUESTS_SECURITY_FILTER_CHAIN_BEAN_NAME))
                    .isSameAs(chain));
  }

  // endregion
  // region API requests

  @Test
  @DisplayName("API запрос с корректным токеном обрабатывается без создания сессии")
  void apiRequest_tokenIsValid_returnsOkWithoutSession() {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(get(API_PATH).header(HttpHeaders.AUTHORIZATION, bearer(validToken())))
                .andExpect(status().isOk())
                .andExpect(
                    result ->
                        assertThat(result.getResponse().getContentAsString())
                            .isEqualTo(API_RESPONSE))
                .andExpect(result -> assertThat(result.getRequest().getSession(false)).isNull()));
  }

  @Test
  @DisplayName("API запрос без токена отклоняется с 401 и заголовком WWW-Authenticate")
  void apiRequest_tokenIsMissing_returnsUnauthorized() {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(get(API_PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(
                    result ->
                        assertThat(result.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE))
                            .startsWith("Bearer")));
  }

  @ParameterizedTest
  @MethodSource("invalidTokens")
  @DisplayName("API запрос с некорректным токеном отклоняется с 401 и ошибкой invalid_token")
  void apiRequest_tokenIsInvalid_returnsUnauthorizedWithInvalidTokenError(String token) {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(get(API_PATH).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isUnauthorized())
                .andExpect(
                    result ->
                        assertThat(result.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE))
                            .contains("error=\"invalid_token\"")));
  }

  @Test
  @DisplayName(
      "API запрос с некорректным заголовком Authorization отклоняется с 401 и ошибкой invalid_token")
  void apiRequest_authorizationHeaderIsMalformed_returnsUnauthorizedWithInvalidTokenError() {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(get(API_PATH).header(HttpHeaders.AUTHORIZATION, bearer("!!!")))
                .andExpect(status().isUnauthorized())
                .andExpect(
                    result ->
                        assertThat(result.getResponse().getHeader(HttpHeaders.WWW_AUTHENTICATE))
                            .contains("error=\"invalid_token\"")));
  }

  // endregion
  // region Other requests

  @Test
  @DisplayName("Запрос вне API без токена отклоняется с 403")
  void nonApiRequest_tokenIsMissing_returnsForbidden() {
    this.contextRunner.run(
        context -> mockMvc(context).perform(get(NON_API_PATH)).andExpect(status().isForbidden()));
  }

  @Test
  @DisplayName("Запрос вне API с корректным токеном отклоняется с 403")
  void nonApiRequest_tokenIsValid_returnsForbidden() {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(get(NON_API_PATH).header(HttpHeaders.AUTHORIZATION, bearer(validToken())))
                .andExpect(status().isForbidden()));
  }

  @Test
  @DisplayName("Обработка ошибки контейнером (ERROR dispatch) пропускается без токена")
  void errorDispatch_tokenIsMissing_returnsOk() {
    this.contextRunner.run(
        context ->
            mockMvc(context)
                .perform(errorDispatch(ERROR_PATH))
                .andExpect(status().isOk())
                .andExpect(
                    result ->
                        assertThat(result.getResponse().getContentAsString())
                            .isEqualTo(ERROR_RESPONSE)));
  }

  @Test
  @DisplayName("Прямой запрос к странице ошибки отклоняется с 403")
  void errorPathRequest_dispatcherTypeIsRequest_returnsForbidden() {
    this.contextRunner.run(
        context -> mockMvc(context).perform(get(ERROR_PATH)).andExpect(status().isForbidden()));
  }

  // endregion
  // endregion
  // region Test configs

  @Configuration(proxyBeanMethods = false)
  @EnableWebMvc
  static class TestConfig {

    @Bean
    JwtDecoder jwtDecoder() throws JOSEException {
      return NimbusJwtDecoder.withPublicKey(signingKey.toRSAPublicKey()).build();
    }

    @Bean
    TestController testController() {
      return new TestController();
    }
  }

  @RestController
  static class TestController {

    @GetMapping(API_PATH)
    String api() {
      return API_RESPONSE;
    }

    @GetMapping(NON_API_PATH)
    String nonApi() {
      return NON_API_RESPONSE;
    }

    @GetMapping(ERROR_PATH)
    String error() {
      return ERROR_RESPONSE;
    }
  }

  // endregion
}
