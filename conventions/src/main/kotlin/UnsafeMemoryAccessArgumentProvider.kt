import org.gradle.process.CommandLineArgumentProvider

/**
 * Разрешает методы доступа к памяти `sun.misc.Unsafe` в форкнутом javac, чтобы JDK не печатал
 * предупреждение, когда их вызывают процессоры аннотаций и плагины компилятора.
 *
 * <p> Отдельный класс, а не лямбда: Gradle не может отследить реализацию лямбды как вход задачи и отключает
 * для неё кэширование. Провайдер дополняет аргументы форка, не перезаписывая те, что добавляет Error Prone.
 */
internal class UnsafeMemoryAccessArgumentProvider : CommandLineArgumentProvider {
    override fun asArguments() = listOf("--sun-misc-unsafe-memory-access=allow")
}
