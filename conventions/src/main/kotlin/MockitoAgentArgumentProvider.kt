import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.Classpath
import org.gradle.process.CommandLineArgumentProvider

/**
 * Подключает Mockito к тестовой JVM как Java-агент при старте, чтобы inline mock maker не
 * подключался динамически и JDK не печатал предупреждения о динамической загрузке агента.
 *
 * <p> Mockito при этом всё равно дописывает свой jar в bootstrap classpath, из-за чего HotSpot
 * предупреждает, что CDS работает только для классов boot loader'а, поэтому CDS отключается
 * (`-Xshare:off`).
 *
 * <p> Отдельный класс, а не лямбда: Gradle не может отследить реализацию лямбды как вход задачи и
 * отключает для неё кэширование. Jar агента объявлен входом задачи через `@Classpath`.
 */
internal class MockitoAgentArgumentProvider(
    @get:Classpath val agent: FileCollection,
) : CommandLineArgumentProvider {
    override fun asArguments() = listOf("-javaagent:${agent.singleFile.absolutePath}", "-Xshare:off")
}
