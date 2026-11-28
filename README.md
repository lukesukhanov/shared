# shared

Общие артефакты GradeUp: Gradle-плагины, Spring Boot стартеры, утилиты и каталог версий.
Репозиторий не запускается как сервис: он публикует библиотеки в `mavenLocal`, которые
подключают `auth`, `web-bff` и `gradeup-learning`.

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
| `s3-starter` | AWS S3 client; сервисами пока не используется. |
| `versions` | Публикуемый каталог версий `ru.lukesv.shared:versions` с алиасами `shared-*`. |

## Быстрый старт

```bash
./gradlew check                # компиляция, статический анализ, Spotless
./gradlew publishToMavenLocal  # публикация плагинов, стартеров и каталога версий
```

Первый запуск скачивает JDK 25 и Gradle через wrapper. Для сборки нужен доступ в Maven Central.

## Как подключают сервисы

- `auth`, `web-bff` и `gradeup-learning` резолвят `ru.lukesv.shared.*` только из `mavenLocal`.
- `web-bff` дополнительно берёт `ru.lukesv.auth:shared` из `mavenLocal`.
- После любых правок в `shared` публикацию нужно повторить, иначе сервисы соберутся против
  старого артефакта из `~/.m2`.
- Версия репозитория задаётся в `gradle.properties` (`1.0.0`) и должна совпадать с пинами в
  `settings.gradle.kts` сервисов.

```bash
(cd ../shared && ./gradlew publishToMavenLocal)
(cd ../auth && ./gradlew :shared:publishToMavenLocal)
```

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

## Связанные репозитории

- [`auth`](../auth/README.md)
- [`web-bff`](../web-bff/README.md)
- [`gradeup-learning`](../gradeup-learning/README.md)
- [`gradeup-ui`](../gradeup-ui/README.md)
- [`gradeup-devops`](../gradeup-devops/README.md)
