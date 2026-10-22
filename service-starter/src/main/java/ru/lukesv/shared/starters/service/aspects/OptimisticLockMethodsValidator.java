package ru.lukesv.shared.starters.service.aspects;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.ClassUtils;
import ru.lukesv.shared.starters.service.annotations.OptimisticLock;

/**
 * Проверяет при создании бинов, что аннотация {@link OptimisticLock} применена только к методам,
 * которые перехватываются AOP прокси и возвращают количество изменённых строк, чтобы ошибка
 * конфигурации не дожидалась первого вызова и аннотация не игнорировалась молча.
 */
@NoArgsConstructor(access = AccessLevel.PACKAGE)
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
   * @throws IllegalStateException Если аннотация применена к методу, на котором она не может
   *     работать.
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
   * Возвращает причину, по которой аннотация {@link OptimisticLock} не может работать на методе.
   *
   * @param method Метод, помеченный аннотацией.
   * @return Причина или {@code null}, если метод подходит.
   */
  private static @Nullable String getUnsupportedReason(Method method) {
    int modifiers = method.getModifiers();

    if (Modifier.isPrivate(modifiers) || Modifier.isStatic(modifiers)) {
      return "private and static methods are not intercepted by AOP proxies";
    }

    if (Modifier.isFinal(modifiers)) {
      return "final methods are not intercepted by CGLIB proxies";
    }

    if (!SUPPORTED_RETURN_TYPES.contains(method.getReturnType())) {
      return "return type must be int, long, Integer or Long";
    }

    return null;
  }

  /**
   * Проверяет методы типа, помеченные аннотацией {@link OptimisticLock}.
   *
   * @param type Класс или интерфейс.
   * @param beanName Название бина.
   * @throws IllegalStateException Если аннотация применена к методу, на котором она не может
   *     работать.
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
            .flatMap(
                method ->
                    Stream.ofNullable(getUnsupportedReason(method))
                        .map(reason -> method.toGenericString() + " (" + reason + ")"))
            .sorted()
            .collect(Collectors.joining(", "));

    if (!unsupportedMethods.isEmpty()) {
      throw new IllegalStateException(
          "Annotation @OptimisticLock cannot work on methods of bean %s: %s"
              .formatted(beanName, unsupportedMethods));
    }
  }

  // endregion
}
