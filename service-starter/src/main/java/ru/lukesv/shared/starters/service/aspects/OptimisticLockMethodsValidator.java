package ru.lukesv.shared.starters.service.aspects;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

/**
 * Проверяет при создании бинов, что аннотация {@link OptimisticLock} применена только к методам,
 * возвращающим количество изменённых строк, чтобы ошибка конфигурации не дожидалась первого вызова.
 */
@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class OptimisticLockMethodsValidator implements BeanPostProcessor {
  // region Constants

  /** Типы возврата, поддерживаемые аннотацией {@link OptimisticLock}. */
  private static final Set<Class<?>> SUPPORTED_RETURN_TYPES =
      Set.of(int.class, Integer.class, long.class, Long.class);

  // endregion
  // region Fields

  /** Уже проверенные классы и интерфейсы. */
  private final Set<Class<?>> checkedTypes = ConcurrentHashMap.newKeySet();

  // endregion
  // region Public

  /**
   * Проверяет методы бина, помеченные аннотацией {@link OptimisticLock}.
   *
   * @param bean Бин.
   * @param beanName Название бина.
   * @return Тот же бин.
   * @throws IllegalStateException Если аннотация применена к методу с неподдерживаемым типом
   *     возврата.
   */
  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) {
    Set<Class<?>> types = new LinkedHashSet<>();
    types.add(AopUtils.getTargetClass(bean));
    types.addAll(ClassUtils.getAllInterfacesForClassAsSet(bean.getClass()));

    for (Class<?> type : types) {
      if (this.checkedTypes.add(type)) {
        checkMethods(type, beanName);
      }
    }

    return bean;
  }

  // endregion
  // region Private static

  /**
   * Проверяет методы типа, помеченные аннотацией {@link OptimisticLock}.
   *
   * @param type Класс или интерфейс.
   * @param beanName Название бина.
   * @throws IllegalStateException Если аннотация применена к методу с неподдерживаемым типом
   *     возврата.
   */
  private static void checkMethods(Class<?> type, String beanName) {
    Map<Method, Boolean> annotatedMethods =
        MethodIntrospector.selectMethods(
            type,
            (MethodIntrospector.MetadataLookup<Boolean>)
                method ->
                    AnnotatedElementUtils.hasAnnotation(method, OptimisticLock.class)
                        ? Boolean.TRUE
                        : null);
    String unsupportedMethods =
        annotatedMethods.keySet().stream()
            .filter(method -> !SUPPORTED_RETURN_TYPES.contains(method.getReturnType()))
            .map(Method::toGenericString)
            .sorted()
            .collect(Collectors.joining(", "));

    if (!unsupportedMethods.isEmpty()) {
      throw new IllegalStateException(
          "Annotation @OptimisticLock requires int, long, Integer or Long return type,"
              + " but bean %s has methods: %s".formatted(beanName, unsupportedMethods));
    }
  }

  // endregion
}
