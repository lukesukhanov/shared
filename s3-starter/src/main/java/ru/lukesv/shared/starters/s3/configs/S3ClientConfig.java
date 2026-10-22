package ru.lukesv.shared.starters.s3.configs;

import java.net.URI;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import ru.lukesv.shared.starters.s3.properties.S3ClientProperties;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

/** Конфигурация клиента S3. */
@AutoConfiguration
@EnableConfigurationProperties(S3ClientProperties.class)
class S3ClientConfig {

  /**
   * Настраивает клиент S3.
   *
   * @param s3ClientProperties Настройки клиента S3.
   * @return Настроенный клиент S3.
   */
  @Bean
  @ConditionalOnMissingBean
  S3Client s3Client(S3ClientProperties s3ClientProperties) {
    return S3Client.builder()
        .endpointOverride(URI.create(s3ClientProperties.getServerUrl()))
        .region(Region.of(s3ClientProperties.getRegion()))
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    s3ClientProperties.getAccessKey(), s3ClientProperties.getSecretKey())))
        .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
        .httpClientBuilder(
            ApacheHttpClient.builder()
                .connectionTimeout(s3ClientProperties.getConnectionTimeout())
                .maxConnections(s3ClientProperties.getMaxConnections())
                .connectionAcquisitionTimeout(s3ClientProperties.getConnectionAcquisitionTimeout())
                .socketTimeout(s3ClientProperties.getSocketTimeout()))
        .overrideConfiguration(
            (ClientOverrideConfiguration.Builder clientOverrideConfigurationBuilder) ->
                clientOverrideConfigurationBuilder
                    .apiCallTimeout(s3ClientProperties.getApiCallTimeout())
                    .apiCallAttemptTimeout(s3ClientProperties.getApiCallAttemptTimeout()))
        .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
        .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
        .build();
  }
}
