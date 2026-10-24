import org.assertj.core.api.Assertions.assertThat
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.io.File

@DisplayName("Convention-плагины")
class ConventionPluginsTest {
    // region Fields

    @TempDir
    lateinit var projectDir: File

    // endregion

    // region Tests

    @ParameterizedTest(name = "{0}")
    @ValueSource(
        strings = [
            "ru.lukesv.shared.root",
            "ru.lukesv.shared.library",
            "ru.lukesv.shared.service",
        ],
    )
    @DisplayName("Публикуемый плагин применяется с каталогом shared и совместим с configuration cache")
    fun publishedPlugin_sharedCatalog_configuresAllTasks(pluginId: String) {
        writeSharedSettings()
        writeBuildScript(pluginId)

        val result = runner("tasks", "--all", "--configuration-cache").build()

        assertThat(result.output).contains("Configuration cache entry stored.")
    }

    @Test
    @DisplayName("Плагин стартера применяется рядом с shared-utils и совместим с configuration cache")
    fun starterPlugin_sharedUtilsIncluded_configuresAllTasks() {
        writeSharedSettings("shared-utils")
        projectDir.resolve("shared-utils").mkdirs()
        writeBuildScript("ru.lukesv.shared.starter")

        val result = runner("tasks", "--all", "--configuration-cache").build()

        assertThat(result.output).contains("Configuration cache entry stored.")
    }

    @Test
    @DisplayName("Без нужного алиаса в каталоге плагин падает с понятной ошибкой")
    fun plugin_catalogWithoutAlias_failsWithClearMessage() {
        writeSettings(listOf("""version("ktlint", "1.8.0")"""))
        writeBuildScript("ru.lukesv.shared.library")

        val result = runner("help").buildAndFail()

        assertThat(result.output).containsPattern("Version '[\\w-]+' not found in catalog 'libs'")
    }

    // endregion

    // region Private

    private fun writeSharedSettings(vararg includedProjects: String) {
        val catalogFile = File(System.getProperty("versionCatalog")).invariantSeparatorsPath
        val group = System.getProperty("sharedGroup")
        val version = System.getProperty("sharedVersion")
        writeSettings(
            listOf(
                """from(files("$catalogFile"))""",
                """library("shared-service-starter", "$group", "service-starter").version("$version")""",
            ),
            *includedProjects,
        )
    }

    private fun writeSettings(
        catalogDeclarations: List<String>,
        vararg includedProjects: String,
    ) {
        val declarations = catalogDeclarations.joinToString("\n") { "            $it" }
        val includes = includedProjects.joinToString("") { "include(\"$it\")\n" }
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            |dependencyResolutionManagement {
            |    versionCatalogs {
            |        create("libs") {
            |$declarations
            |        }
            |    }
            |}
            |
            |rootProject.name = "fixture"
            |
            |$includes
            """.trimMargin(),
        )
    }

    private fun writeBuildScript(pluginId: String) {
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("$pluginId")
            }

            """.trimIndent(),
        )
    }

    private fun runner(vararg arguments: String): GradleRunner =
        GradleRunner
            .create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(*arguments, "--warning-mode=fail", "--stacktrace")

    // endregion
}
