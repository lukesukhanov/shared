import java.util.Properties

plugins {
    `kotlin-dsl`
    `maven-publish`
    alias(libs.plugins.spotless)
}

val rootProperties =
    Properties().apply {
        load(
            providers
                .fileContents(layout.projectDirectory.file("../gradle.properties"))
                .asText
                .get()
                .reader(),
        )
    }
group = rootProperties.getProperty("group")
version = rootProperties.getProperty("version")

spotless {
    kotlin {
        target("src/*/kotlin/**/*.kt")
        ktlint(libs.versions.ktlint.get())
    }
    kotlinGradle {
        target("*.gradle.kts", "src/main/kotlin/**/*.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

val generateSharedCoordinates =
    tasks.register("generateSharedCoordinates") {
        group = "build"
        description = "Генерирует константы с group и version shared для settings-плагинов"
        val sharedGroup = project.group.toString()
        val sharedVersion = project.version.toString()
        val outputDir = layout.buildDirectory.dir("generated/sources/sharedCoordinates/kotlin")
        inputs.property("sharedGroup", sharedGroup)
        inputs.property("sharedVersion", sharedVersion)
        outputs.dir(outputDir)
        doLast {
            outputDir.get().file("SharedCoordinates.kt").asFile.apply {
                parentFile.mkdirs()
                writeText(
                    """
                |internal const val SHARED_GROUP = "$sharedGroup"
                |internal const val SHARED_VERSION = "$sharedVersion"
                |
                    """.trimMargin(),
                )
            }
        }
    }

kotlin.sourceSets.main {
    kotlin.srcDir(generateSharedCoordinates)
}

dependencies {
    implementation(libs.errorprone.plugin)
    implementation(libs.foojay.resolver.convention.plugin)
    implementation(libs.lombok.plugin)
    implementation(libs.spotless.plugin)
    implementation(libs.spring.boot.plugin)
    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(libs.assertj.core)
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
        }
    }
}

/** Передаёт тестам путь к каталогу версий, не делая абсолютный путь частью ключа кэша. */
class VersionCatalogArgumentProvider(
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    val versionCatalog: RegularFile,
) : CommandLineArgumentProvider {
    override fun asArguments() = listOf("-DversionCatalog=${versionCatalog.asFile.absolutePath}")
}

tasks.test {
    jvmArgumentProviders.add(VersionCatalogArgumentProvider(layout.projectDirectory.file("../gradle/libs.versions.toml")))
    systemProperty("sharedGroup", project.group.toString())
    systemProperty("sharedVersion", project.version.toString())
}
