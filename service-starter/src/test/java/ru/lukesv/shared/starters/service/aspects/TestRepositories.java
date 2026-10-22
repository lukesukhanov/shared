package ru.lukesv.shared.starters.service.aspects;

import java.lang.reflect.Proxy;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

/** Репозитории для тестов аспекта и проверки методов, помеченных {@link OptimisticLock}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class TestRepositories {
  // region Test sources

  /** Репозиторий, аннотированный метод которого наследуется без переопределения. */
  static class BaseRepository {
    @OptimisticLock
    public int update(int updatedRows) {
      return updatedRows;
    }
  }

  static class InheritingRepository extends BaseRepository {}

  /** Интерфейс бина, который сам является JDK прокси, как репозитории Spring Data. */
  public interface ProxyRepositoryApi {
    @OptimisticLock
    int update(int updatedRows);
  }

  // Сравнение по ссылке и есть реализация equals для прокси.
  @SuppressWarnings("ReferenceEquality")
  static ProxyRepositoryApi createJdkProxyRepository() {
    return (ProxyRepositoryApi)
        Proxy.newProxyInstance(
            ProxyRepositoryApi.class.getClassLoader(),
            new Class<?>[] {ProxyRepositoryApi.class},
            (proxy, method, args) ->
                switch (method.getName()) {
                  case "update" -> args[0];
                  case "hashCode" -> System.identityHashCode(proxy);
                  case "equals" -> proxy == args[0];
                  default -> "ProxyRepositoryApi";
                });
  }

  // endregion
}
