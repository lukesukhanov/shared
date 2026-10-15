package ru.lukesv.shared.starters.redis.configs;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.RedisClient;
import ru.lukesv.shared.starters.redis.properties.RedisProperties;

/**
 * Конфигурация клиента redis.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RedisProperties.class)
class RedisClientConfig {

    /**
     * Клиент redis.
     *
     * @param redisProperties Настройки redis.
     *
     * @return Клиент redis.
     */
    @Bean
    RedisClient redisClient(RedisProperties redisProperties) {

        return new RedisClient.Builder()
            .hostAndPort(redisProperties.getHost(), redisProperties.getPort())
            .clientConfig(redisProperties)
            .build();
    }
}
