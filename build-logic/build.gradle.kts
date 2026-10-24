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
        target("src/main/kotlin/**/*.kt")
        ktlint(libs.versions.ktlint.get())
    }
    kotlinGradle {
        target("*.gradle.kts", "src/main/kotlin/**/*.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

dependencies {
    implementation(libs.errorprone.plugin)
    implementation(libs.lombok.plugin)
    implementation(libs.spotless.plugin)
    implementation(libs.spring.boot.plugin)
}
