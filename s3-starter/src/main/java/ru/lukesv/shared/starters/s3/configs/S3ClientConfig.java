package ru.lukesv.shared.starters.s3.configs;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.lukesv.shared.starters.s3.properties.S3ClientProperties;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Конфигурация клиента S3.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(S3ClientProperties.class)
class S3ClientConfig {

    /**
     * Клиент S3.
     *
     * @param s3ClientProperties Настройки клиента S3.
     *
     * @return Клиент S3.
     */
    @Bean
    S3Client s3Client(S3ClientProperties s3ClientProperties) {

        return S3Client.builder()
            .endpointOverride(URI.create(s3ClientProperties.getServerUrl()))
            .region(Region.of(s3ClientProperties.getRegion()))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(s3ClientProperties.getAccessKey(), s3ClientProperties.getSecretKey())
                )
            )
            .serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(s3ClientProperties.isPathStyleAccess())
                    .build()
            )
            .httpClientBuilder(
                ApacheHttpClient.builder()
                    .connectionTimeout(s3ClientProperties.getConnectionTimeout())
                    .maxConnections(s3ClientProperties.getMaxConnections())
                    .connectionAcquisitionTimeout(s3ClientProperties.getConnectionAcquisitionTimeout())
                    .socketTimeout(s3ClientProperties.getSocketTimeout())
            )
            .overrideConfiguration((ClientOverrideConfiguration.Builder clientOverrideConfigurationBuilder) ->
                clientOverrideConfigurationBuilder
                    .apiCallTimeout(s3ClientProperties.getApiCallTimeout())
                    .apiCallAttemptTimeout(s3ClientProperties.getApiCallAttemptTimeout()))
            .build();
    }
}
