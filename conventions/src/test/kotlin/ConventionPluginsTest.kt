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
            "ru.lukesv.shared.java",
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

    @ParameterizedTest(name = "{0}")
    @ValueSource(
        strings = [
            "ru.lukesv.shared.java",
            "ru.lukesv.shared.library",
            "ru.lukesv.shared.service",
        ],
    )
    @DisplayName("Зависимости публикуемого плагина резолвятся, версии без явного указания берутся из Spring Boot BOM")
    fun publishedPlugin_sharedCatalog_resolvesAllConfigurations(pluginId: String) {
        writeResolvableSharedSettings()
        writeBuildScript(pluginId)

        val result = runner("dependencies").build()

        assertThat(result.output).doesNotContain("FAILED").contains("org.assertj:assertj-core -> ")
    }

    @Test
    @DisplayName("Зависимости плагина стартера резолвятся рядом с shared-utils")
    fun starterPlugin_sharedUtilsIncluded_resolvesAllConfigurations() {
        writeResolvableSharedSettings("shared-utils")
        writeBuildScript("ru.lukesv.shared.library", projectDir.resolve("shared-utils").apply { mkdirs() })
        writeBuildScript("ru.lukesv.shared.starter")

        val result = runner("dependencies").build()

        assertThat(result.output).doesNotContain("FAILED").contains("project ':shared-utils'")
    }

    @Test
    @DisplayName("Без нужного алиаса в каталоге плагин падает с понятной ошибкой")
    fun plugin_catalogWithoutAlias_failsWithClearMessage() {
        writeSettings(listOf("""version("ktlint", "1.8.0")"""))
        writeBuildScript("ru.lukesv.shared.library")

        val result = runner("help").buildAndFail()

        assertThat(result.output).containsPattern("Version '[\\w-]+' not found in catalog 'libs'")
    }

    @Test
    @DisplayName("Settings-плагин подключает каталог shared из mavenLocal, и конвенции применяются по id без версии")
    fun settingsPlugin_catalogInMavenLocal_configuresAllTasks() {
        val mavenLocal = writeVersionsCatalogToMavenLocal()
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            plugins {
                id("ru.lukesv.shared.settings")
            }

            rootProject.name = "fixture"

            """.trimIndent(),
        )
        writeBuildScript("ru.lukesv.shared.root")

        val result =
            runner("tasks", "--all", "--configuration-cache", "-Dmaven.repo.local=${mavenLocal.invariantSeparatorsPath}")
                .build()

        assertThat(result.output).contains("Configuration cache entry stored.")
    }

    // endregion

    // region Private

    private fun writeSharedSettings(vararg includedProjects: String) {
        val group = System.getProperty("sharedGroup")
        val version = System.getProperty("sharedVersion")
        writeCatalogSettings(
            """library("shared-service-starter", "$group", "service-starter").version("$version")""",
            *includedProjects,
        )
    }

    /**
     * Как [writeSharedSettings], но `shared-service-starter` подменён библиотекой из Maven Central без версии:
     * сам стартер в тестах недоступен, а версия подмены, как и у остальных зависимостей, должна прийти из BOM.
     */
    private fun writeResolvableSharedSettings(vararg includedProjects: String) {
        writeCatalogSettings(
            """library("shared-service-starter", "org.jspecify", "jspecify").withoutVersion()""",
            *includedProjects,
        )
    }

    private fun writeCatalogSettings(
        serviceStarterDeclaration: String,
        vararg includedProjects: String,
    ) {
        val catalogFile = File(System.getProperty("versionCatalog")).invariantSeparatorsPath
        writeSettings(listOf("""from(files("$catalogFile"))""", serviceStarterDeclaration), *includedProjects)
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
            |    repositories {
            |        mavenCentral()
            |    }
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

    /** Кладёт в отдельный mavenLocal каталог `versions` с теми же метаданными, что публикует модуль `versions`. */
    private fun writeVersionsCatalogToMavenLocal(): File {
        val group = System.getProperty("sharedGroup")
        val version = System.getProperty("sharedVersion")
        val mavenLocal = projectDir.resolve("m2")
        val artifactDir = mavenLocal.resolve("${group.replace('.', '/')}/versions/$version").apply { mkdirs() }
        val catalogFileName = "versions-$version.toml"
        File(System.getProperty("versionCatalog")).copyTo(artifactDir.resolve(catalogFileName))
        artifactDir.resolve("versions-$version.pom").writeText(
            """
            |<?xml version="1.0" encoding="UTF-8"?>
            |<project xmlns="http://maven.apache.org/POM/4.0.0">
            |  <!-- do_not_remove: published-with-gradle-metadata -->
            |  <modelVersion>4.0.0</modelVersion>
            |  <groupId>$group</groupId>
            |  <artifactId>versions</artifactId>
            |  <version>$version</version>
            |  <packaging>toml</packaging>
            |</project>
            |
            """.trimMargin(),
        )
        artifactDir.resolve("versions-$version.module").writeText(
            """
            |{
            |  "formatVersion": "1.1",
            |  "component": { "group": "$group", "module": "versions", "version": "$version" },
            |  "variants": [
            |    {
            |      "name": "versionCatalogElements",
            |      "attributes": { "org.gradle.category": "platform", "org.gradle.usage": "version-catalog" },
            |      "files": [{ "name": "$catalogFileName", "url": "$catalogFileName" }]
            |    }
            |  ]
            |}
            |
            """.trimMargin(),
        )
        return mavenLocal
    }

    private fun writeBuildScript(
        pluginId: String,
        dir: File = projectDir,
    ) {
        dir.resolve("build.gradle.kts").writeText(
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
