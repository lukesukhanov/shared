package ru.lukesv.shared.starters.service.controlleradvices;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodParameter;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MissingMatrixVariableException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.MatrixVariable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;

/**
 * Названия значений запроса для данных ошибок: названия параметров из аннотаций методов
 * контроллеров и пути до некорректных полей без названий Java методов.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RequestValueNames {
  // region Constants

  /** Аннотации параметров контроллера, задающие название значения в запросе. */
  private static final List<Class<? extends Annotation>> REQUEST_VALUE_ANNOTATIONS =
      List.of(
          RequestParam.class,
          PathVariable.class,
          RequestHeader.class,
          CookieValue.class,
          MatrixVariable.class,
          RequestPart.class);

  /** Источник названий параметров методов из кода. */
  private static final ParameterNameDiscoverer PARAMETER_NAME_DISCOVERER =
      new DefaultParameterNameDiscoverer();

  // endregion
  // region Package-private static

  /**
   * Возвращает название значения в запросе, к которому привязан параметр метода контроллера.
   *
   * @param parameter Параметр метода контроллера.
   * @return Название из аннотации параметра, иначе название параметра в коде.
   */
  static String of(MethodParameter parameter) {
    MergedAnnotations annotations = MergedAnnotations.from(parameter.getParameterAnnotations());

    for (Class<? extends Annotation> annotationType : REQUEST_VALUE_ANNOTATIONS) {
      MergedAnnotation<? extends Annotation> annotation = annotations.get(annotationType);

      if (annotation.isPresent() && !annotation.getString("name").isEmpty()) {
        return annotation.getString("name");
      }
    }

    String parameterName = parameter.getParameterName();
    return parameterName != null ? parameterName : "arg" + parameter.getParameterIndex();
  }

  /**
   * Возвращает названия значений запроса, к которым привязаны параметры метода контроллера.
   * Используется для ограничений, проверяющих несколько параметров сразу.
   *
   * @param method Метод контроллера.
   * @return Названия значений запроса.
   */
  static Stream<String> ofRequestParameters(Method method) {
    return IntStream.range(0, method.getParameterCount())
        .mapToObj(index -> createMethodParameter(method, index))
        .filter(
            parameter ->
                parameter.hasParameterAnnotation(RequestBody.class)
                    || REQUEST_VALUE_ANNOTATIONS.stream()
                        .anyMatch(parameter::hasParameterAnnotation))
        .map(RequestValueNames::of);
  }

  /**
   * Возвращает названия некорректных значений из результата валидации параметра.
   *
   * @param result Результат валидации параметра метода контроллера.
   * @return Названия некорректных полей объекта и название значения в запросе, если ограничение
   *     нарушено объектом целиком или значением, не являющимся объектом.
   */
  static Stream<String> ofIncorrectValues(ParameterValidationResult result) {
    String parameterName = of(result.getMethodParameter());

    if (!(result instanceof ParameterErrors errors)) {
      return Stream.of(parameterName);
    }

    Stream<String> fieldNames = errors.getFieldErrors().stream().map(FieldError::getField);
    return errors.hasGlobalErrors() || !errors.hasFieldErrors()
        ? Stream.concat(fieldNames, Stream.of(parameterName))
        : fieldNames;
  }

  /**
   * Возвращает пути до некорректных значений без названий методов, чтобы не раскрывать их клиенту.
   *
   * @param violation Нарушение ограничения.
   * @return Путь до поля, если указано поле параметра, иначе название значения в запросе. Для
   *     ограничений на несколько параметров сразу - названия всех значений запроса метода.
   */
  static Stream<String> ofViolation(ConstraintViolation<?> violation) {
    StringBuilder path = new StringBuilder();
    Path.MethodNode methodNode = null;
    String parameterName = null;

    for (Path.Node node : violation.getPropertyPath()) {
      switch (node.getKind()) {
        case METHOD -> methodNode = node.as(Path.MethodNode.class);
        case PARAMETER ->
            parameterName =
                getViolatedParameterName(violation, methodNode, node.as(Path.ParameterNode.class));
        case CROSS_PARAMETER -> {
          Method method = methodNode != null ? findViolatedMethod(violation, methodNode) : null;
          return method != null ? ofRequestParameters(method) : Stream.empty();
        }
        default -> appendViolationPathNode(path, node);
      }
    }

    if (parameterName == null) {
      return path.isEmpty() ? Stream.empty() : Stream.of(path.toString());
    }

    // Поле параметра указывается без его названия, как у ошибок тела запроса.
    if (path.isEmpty() || path.charAt(0) == '[') {
      return Stream.of(parameterName + path);
    }

    return Stream.of(path.toString());
  }

  /**
   * Возвращает название отсутствующего значения запроса.
   *
   * @param e Исключение об отсутствующем значении.
   * @return Название значения или {@code null}, если оно неизвестно.
   */
  static @Nullable String ofMissingValue(ServletRequestBindingException e) {
    return switch (e) {
      case MissingRequestHeaderException headerException -> headerException.getHeaderName();
      case MissingRequestCookieException cookieException -> cookieException.getCookieName();
      case MissingMatrixVariableException matrixException -> matrixException.getVariableName();
      default -> null;
    };
  }

  // endregion
  // region Private static

  /**
   * Создаёт параметр метода, для которого можно получить название из кода.
   *
   * @param method Метод.
   * @param parameterIndex Индекс параметра.
   * @return Параметр метода.
   */
  private static MethodParameter createMethodParameter(Method method, int parameterIndex) {
    MethodParameter parameter = new MethodParameter(method, parameterIndex);
    parameter.initParameterNameDiscovery(PARAMETER_NAME_DISCOVERER);
    return parameter;
  }

  /**
   * Возвращает название значения в запросе для параметра метода из пути нарушения.
   *
   * @param violation Нарушение ограничения.
   * @param methodNode Узел метода.
   * @param parameterNode Узел параметра.
   * @return Название из аннотации параметра, иначе название параметра в коде.
   */
  private static String getViolatedParameterName(
      ConstraintViolation<?> violation,
      Path.@Nullable MethodNode methodNode,
      Path.ParameterNode parameterNode) {
    Method method = methodNode != null ? findViolatedMethod(violation, methodNode) : null;
    return method != null
        ? of(createMethodParameter(method, parameterNode.getParameterIndex()))
        : parameterNode.getName();
  }

  /**
   * Находит метод, параметры которого нарушили ограничение.
   *
   * @param violation Нарушение ограничения.
   * @param methodNode Узел метода.
   * @return Метод или {@code null}, если он не найден.
   */
  private static @Nullable Method findViolatedMethod(
      ConstraintViolation<?> violation, Path.MethodNode methodNode) {
    return ReflectionUtils.findMethod(
        ClassUtils.getUserClass(violation.getRootBeanClass()),
        methodNode.getName(),
        methodNode.getParameterTypes().toArray(Class<?>[]::new));
  }

  /**
   * Добавляет узел пути нарушения к пути до некорректного значения.
   *
   * @param path Путь до некорректного значения.
   * @param node Узел пути нарушения.
   */
  private static void appendViolationPathNode(StringBuilder path, Path.Node node) {
    if (node.isInIterable()) {
      Object position = node.getIndex() != null ? node.getIndex() : node.getKey();
      path.append('[').append(position != null ? position : "").append(']');
    }

    if (node.getKind() != ElementKind.PROPERTY || node.getName() == null) {
      return;
    }

    if (!path.isEmpty()) {
      path.append('.');
    }

    path.append(node.getName());
  }

  // endregion
}
