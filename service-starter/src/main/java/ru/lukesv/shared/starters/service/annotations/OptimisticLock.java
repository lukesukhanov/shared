package ru.lukesv.shared.starters.service.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для оптимистического лока. Помечает метод, который обновляет данные с проверкой версии
 * и возвращает количество изменённых строк. Если метод вернул 0, выбрасывается {@link
 * ru.lukesv.shared.exceptions.OutdatedDataVersionException}, и клиент получает ответ 409.
 *
 * <p>Требования к методу, проверяемые при старте:
 *
 * <ul>
 *   <li>тип возврата {@code int}, {@code long}, {@link Integer} или {@link Long};
 *   <li>аннотация стоит на самом выполняемом методе, а не на методе интерфейса или переопределённом
 *       методе родителя. Исключение — интерфейсы бинов, которые сами являются JDK прокси, например
 *       репозитории Spring Data;
 *   <li>метод не {@code private}, не {@code static} и не {@code final}.
 * </ul>
 *
 * <p>Метод должен вызываться внутри транзакции, чтобы исключение её откатывало, и не из того же
 * бина, иначе прокси не участвует в вызове. Ноль строк означает и устаревшую версию, и отсутствие
 * записи: если их нужно различать, существование записи проверяется отдельно.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface OptimisticLock {}
