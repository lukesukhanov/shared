package ru.lukesv.shared.starters.redis.configs;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.JedisClientConfig;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.RedisProtocol;
import ru.lukesv.shared.starters.redis.properties.RedisProperties;

/** Конфигурация клиента redis. */
@AutoConfiguration
@EnableConfigurationProperties(RedisProperties.class)
class RedisClientConfig {
  // region Configs

  /**
   * Настраивает клиент redis.
   *
   * @param redisProperties Настройки redis.
   * @return Настроенный клиент redis.
   */
  @Bean
  @ConditionalOnMissingBean
  RedisClient redisClient(RedisProperties redisProperties) {
    JedisClientConfig jedisClientConfig =
        DefaultJedisClientConfig.builder()
            .user(redisProperties.getUser())
            .password(redisProperties.getPassword())
            .database(redisProperties.getDatabase())
            .protocol(RedisProtocol.RESP3)
            .build();
    return RedisClient.builder()
        .hostAndPort(redisProperties.getHost(), redisProperties.getPort())
        .clientConfig(jedisClientConfig)
        .build();
  }

  // endregion
}
