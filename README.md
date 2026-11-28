# shared

Общие Gradle-плагины, Spring Boot стартеры и утилиты для Java-сервисов. Репозиторий не
запускается как отдельный сервис: он публикует библиотеки, которые подключают другие проекты.

## Назначение

Репозиторий собирает переиспользуемую основу для сервисов:

- единые Gradle-конвенции и каталог версий;
- стартеры Spring Boot с типовыми настройками;
- общие утилиты и контракты ошибок;
- единые правила статического анализа и форматирования.

## Стек

- Java 25, Spring Boot 4.1.1, Gradle 9.8.1
- Error Prone + NullAway, `-Werror`, `-Xlint:all`
- Spotless: google-java-format для Java, ktlint для Kotlin/Gradle
- JSpecify (`@NullMarked`, `@Nullable`), Lombok

## Модули

| Модуль | Назначение |
|---|---|
| `conventions` | Included build с Gradle-плагинами: `base`, `dependencies`, `java`, `library`, `service`, `starter`, `static-analysis`, `spotless`, `style`, `root`. |
| `shared-utils` | Идентификаторы (`Id`, `UserId`), `JwtUtils`, `RedirectUtils`, `SecretUtils`, `SqlUtils`, общие исключения. |
| `service-starter` | Web MVC, validation, RestClient, AspectJ; формат ошибок, `@OptimisticLock`, `MessageSource`, локаль. |
| `postgres-starter` | JDBC, Liquibase, PostgreSQL driver. |
| `redis-starter` | Jedis и настроенный `RedisClient`. |
| `oauth-resource-server-starter` | Stateless security-цепочка OAuth2 resource server. |
| `s3-starter` | AWS S3 client. |
| `versions` | Публикуемый каталог версий `ru.lukesv.shared:versions` с алиасами `shared-*`. |

## Быстрый старт

```bash
./gradlew check                # компиляция, статический анализ, Spotless
./gradlew publishToMavenLocal  # публикация плагинов, стартеров и каталога версий
```

Первый запуск скачивает JDK 25 и Gradle через wrapper. Для сборки нужен доступ в Maven Central.

## Как подключают потребители

- Сервисы-потребители резолвят `ru.lukesv.shared.*` из `mavenLocal` или из внутреннего
  Maven-репозитория.
- Версия репозитория задаётся в `gradle.properties` и должна совпадать с пинами в
  `settings.gradle.kts` потребителей.
- После любых правок в `shared` публикацию нужно повторить, иначе потребители соберутся против
  старого артефакта.

```bash
./gradlew publishToMavenLocal
```

Для командной работы `mavenLocal` лучше заменить на внутренний репозиторий (Nexus, Artifactory
или аналог) с теми же координатами `ru.lukesv.shared:*`.

## Правила зависимостей

- Версии библиотек — только в `gradle/libs.versions.toml`.
- Версии Gradle-плагинов — только в `gradle/plugins.versions.toml`.
- В модулях запрещены собственные репозитории (`FAIL_ON_PROJECT_REPOS`); добавлять их можно
  только в `conventions/settings.gradle.kts` и settings-плагины.
- Новые зависимости в модулях подключаются через `libs.*`; в conventions — через
  `versionCatalog.library("...")` и `pluginLibs.*`.

## Соглашения кода

- В каждом Java-пакете есть `package-info.java` с `@NullMarked`.
- Nullable-типы — `org.jspecify.annotations.Nullable`.
- Lombok: `@RequiredArgsConstructor(access = AccessLevel.PACKAGE)` у бинов, `@Slf4j` даёт
  `LOGGER`.
- Комментарии, Javadoc и тексты ошибок — по-русски.
- Тексты ошибок `service-starter` лежат в `shared_messages/messages_{ru,en}.properties`.

## Проверка

`./gradlew check` — основная проверка: компиляция, Error Prone/NullAway, Spotless. Тестовых
исходников и CI в репозитории нет.

## Соседние репозитории

- [`auth`](../auth/README.md) — OIDC-сервис и общий модуль контрактов cookie/Redis.
- [`web-bff`](../web-bff/README.md) — API-шлюз.
