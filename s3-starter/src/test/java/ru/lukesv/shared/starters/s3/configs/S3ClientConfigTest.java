package ru.lukesv.shared.starters.s3.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.s3.properties.S3ClientProperties;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ServiceClientConfiguration;

class S3ClientConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(S3ClientConfig.class))
          .withPropertyValues(
              "ru.lukesv.s3.server-url=http://127.0.0.1:9000",
              "ru.lukesv.s3.access-key=admin",
              "ru.lukesv.s3.secret-key=12345678",
              "ru.lukesv.s3.region=ru-1",
              "ru.lukesv.s3.connection-timeout=5s",
              "ru.lukesv.s3.max-connections=100",
              "ru.lukesv.s3.connection-acquisition-timeout=10s",
              "ru.lukesv.s3.api-call-timeout=5m",
              "ru.lukesv.s3.api-call-attempt-timeout=1m",
              "ru.lukesv.s3.socket-timeout=1m");

  // endregion
  // region Tests

  @Test
  @DisplayName("При валидных настройках создаются бины S3ClientProperties и S3Client")
  void s3Client_propertiesAreValid_createsBeans() {
    contextRunner.run(
        context -> {
          assertThat(context).hasNotFailed();
          assertThat(context).hasSingleBean(S3ClientProperties.class);
          assertThat(context).hasSingleBean(S3Client.class);
        });
  }

  @Test
  @DisplayName("Если в контексте уже есть S3Client, автоконфигурация свой не создаёт")
  void s3Client_userBeanExists_backsOff() {
    contextRunner
        .withUserConfiguration(UserS3ClientConfig.class)
        .run(
            context -> {
              assertThat(context).hasSingleBean(S3Client.class);
              assertThat(context.getBean(S3Client.class))
                  .isSameAs(context.getBean(UserS3ClientConfig.class).s3Client);
            });
  }

  @Test
  @DisplayName("Контекст не поднимается, если настройки S3 не заданы")
  void s3Client_propertiesAreMissing_contextFails() {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(S3ClientConfig.class))
        .run(context -> assertThat(context).hasFailed());
  }

  @Test
  @DisplayName("Клиент настраивается адресом, регионом, таймаутами и режимом контрольных сумм")
  void s3Client_propertiesAreValid_appliesClientConfiguration() {
    contextRunner.run(
        context -> {
          S3ServiceClientConfiguration configuration =
              context.getBean(S3Client.class).serviceClientConfiguration();
          assertThat(configuration.endpointOverride())
              .contains(URI.create("http://127.0.0.1:9000"));
          assertThat(configuration.region()).isEqualTo(Region.of("ru-1"));
          assertThat(configuration.overrideConfiguration().apiCallTimeout())
              .contains(Duration.ofMinutes(5));
          assertThat(configuration.overrideConfiguration().apiCallAttemptTimeout())
              .contains(Duration.ofMinutes(1));
          assertThat(configuration.requestChecksumCalculation())
              .isEqualTo(RequestChecksumCalculation.WHEN_REQUIRED);
          assertThat(configuration.responseChecksumValidation())
              .isEqualTo(ResponseChecksumValidation.WHEN_REQUIRED);
        });
  }

  @Test
  @DisplayName(
      "Клиент загружает объект по path-style адресу, подписывает запрос ключом и регионом из"
          + " настроек и не добавляет контрольные суммы")
  void s3Client_putObject_sendsPathStyleSignedRequestWithoutChecksums() throws Exception {
    try (FakeS3Server server = new FakeS3Server()) {
      contextRunner
          .withPropertyValues("ru.lukesv.s3.server-url=" + server.getUrl())
          .run(
              context ->
                  context
                      .getBean(S3Client.class)
                      .putObject(
                          request -> request.bucket("bucket").key("dir/file.txt"),
                          RequestBody.fromString("content")));

      assertThat(server.getRequests())
          .singleElement()
          .satisfies(
              request -> {
                assertThat(request.method()).isEqualTo("PUT");
                assertThat(request.uri().getPath()).isEqualTo("/bucket/dir/file.txt");
                assertThat(request.header("Authorization"))
                    .startsWith("AWS4-HMAC-SHA256 Credential=admin/")
                    .contains("/ru-1/s3/aws4_request");
                assertThat(request.header("x-amz-content-sha256")).doesNotEndWith("-TRAILER");
                assertThat(request.header("x-amz-trailer")).isNull();
                assertThat(request.header("x-amz-checksum-crc32")).isNull();
                assertThat(request.header("x-amz-sdk-checksum-algorithm")).isNull();
                assertThat(request.body()).contains("content");
              });
    }
  }

  @Test
  @DisplayName("Клиент не запрашивает контрольную сумму при чтении объекта")
  void s3Client_getObject_doesNotRequestChecksum() throws Exception {
    try (FakeS3Server server = new FakeS3Server()) {
      contextRunner
          .withPropertyValues("ru.lukesv.s3.server-url=" + server.getUrl())
          .run(
              context ->
                  context
                      .getBean(S3Client.class)
                      .getObjectAsBytes(request -> request.bucket("bucket").key("file.txt")));

      assertThat(server.getRequests())
          .singleElement()
          .satisfies(
              request -> {
                assertThat(request.method()).isEqualTo("GET");
                assertThat(request.uri().getPath()).isEqualTo("/bucket/file.txt");
                assertThat(request.header("x-amz-checksum-mode")).isNull();
              });
    }
  }

  @Test
  @DisplayName("При закрытии контекста закрывается S3Client")
  void s3Client_contextIsClosed_closesClient() throws Exception {
    try (FakeS3Server server = new FakeS3Server()) {
      S3Client[] s3Client = new S3Client[1];

      contextRunner
          .withPropertyValues("ru.lukesv.s3.server-url=" + server.getUrl())
          .run(context -> s3Client[0] = context.getBean(S3Client.class));

      assertThatThrownBy(s3Client[0]::listBuckets).isNotNull();
      assertThat(server.getRequests()).isEmpty();
    }
  }

  // endregion
  // region Configs

  @Configuration(proxyBeanMethods = false)
  static class UserS3ClientConfig {

    private final S3Client s3Client = S3Client.builder().region(Region.of("ru-1")).build();

    @Bean
    S3Client s3Client() {
      return s3Client;
    }
  }

  // endregion
}
