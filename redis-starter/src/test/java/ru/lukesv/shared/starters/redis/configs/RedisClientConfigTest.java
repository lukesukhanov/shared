package ru.lukesv.shared.starters.redis.configs;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.RedisClient;
import ru.lukesv.shared.starters.redis.properties.RedisProperties;

class RedisClientConfigTest {
  // region Fields

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(RedisClientConfig.class))
          .withPropertyValues(
              "ru.lukesv.shared.redis.host=127.0.0.1",
              "ru.lukesv.shared.redis.port=6379",
              "ru.lukesv.shared.redis.user=test",
              "ru.lukesv.shared.redis.password=12345678");

  // endregion
  // region Tests

  @Test
  @DisplayName("При валидных настройках создаются бины RedisProperties и RedisClient")
  void redisClient_propertiesAreValid_createsBeans() {
    contextRunner.run(
        context -> {
          assertThat(context).hasNotFailed();
          assertThat(context).hasSingleBean(RedisProperties.class);
          assertThat(context).hasSingleBean(RedisClient.class);
        });
  }

  @Test
  @DisplayName("Если в контексте уже есть RedisClient, автоконфигурация свой не создаёт")
  void redisClient_userBeanExists_backsOff() {
    contextRunner
        .withUserConfiguration(UserRedisClientConfig.class)
        .run(
            context -> {
              assertThat(context).hasSingleBean(RedisClient.class);
              assertThat(context.getBean(RedisClient.class))
                  .isSameAs(context.getBean(UserRedisClientConfig.class).redisClient);
            });
  }

  @Test
  @DisplayName("Контекст не поднимается, если настройки redis не заданы")
  void redisClient_propertiesAreMissing_contextFails() {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(RedisClientConfig.class))
        .run(context -> assertThat(context).hasFailed());
  }

  @Test
  @DisplayName("При закрытии контекста закрывается пул соединений RedisClient")
  void redisClient_contextIsClosed_closesPool() {
    RedisClient[] redisClient = new RedisClient[1];

    contextRunner.run(context -> redisClient[0] = context.getBean(RedisClient.class));

    assertThat(redisClient[0].getPool().isClosed()).isTrue();
  }

  @Test
  @DisplayName(
      "Клиент подключается по протоколу RESP3 с логином и паролем и выбирает БД из настроек")
  void redisClient_databaseIsSet_sendsHelloWithAuthAndSelect() throws Exception {
    try (FakeRedisServer server = new FakeRedisServer()) {
      contextRunner
          .withPropertyValues(
              "ru.lukesv.shared.redis.host=" + server.getHost(),
              "ru.lukesv.shared.redis.port=" + server.getPort(),
              "ru.lukesv.shared.redis.database=3")
          .run(context -> assertThat(context.getBean(RedisClient.class).ping()).isEqualTo("PONG"));

      assertThat(server.getCommands())
          .filteredOn(command -> !command.getFirst().equals("CLIENT"))
          .containsExactly(
              List.of("HELLO", "3", "AUTH", "test", "12345678"),
              List.of("SELECT", "3"),
              List.of("PING"));
    }
  }

  @Test
  @DisplayName("Клиент не выбирает БД, если используется БД 0")
  void redisClient_databaseIsZero_doesNotSendSelect() throws Exception {
    try (FakeRedisServer server = new FakeRedisServer()) {
      contextRunner
          .withPropertyValues(
              "ru.lukesv.shared.redis.host=" + server.getHost(),
              "ru.lukesv.shared.redis.port=" + server.getPort())
          .run(context -> assertThat(context.getBean(RedisClient.class).ping()).isEqualTo("PONG"));

      assertThat(server.getCommands())
          .filteredOn(command -> !command.getFirst().equals("CLIENT"))
          .containsExactly(List.of("HELLO", "3", "AUTH", "test", "12345678"), List.of("PING"));
    }
  }

  // endregion
  // region Configs

  @Configuration(proxyBeanMethods = false)
  static class UserRedisClientConfig {

    private final RedisClient redisClient = RedisClient.create("127.0.0.1", 6380);

    @Bean
    RedisClient redisClient() {
      return redisClient;
    }
  }

  // endregion
}
