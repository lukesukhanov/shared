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

tasks.test {
    val versionCatalog = layout.projectDirectory.file("../gradle/libs.versions.toml")
    inputs
        .file(versionCatalog)
        .withPropertyName("versionCatalog")
        .withPathSensitivity(PathSensitivity.NONE)
    systemProperty("versionCatalog", versionCatalog.asFile.absolutePath)
    systemProperty("sharedGroup", project.group.toString())
    systemProperty("sharedVersion", project.version.toString())
}
