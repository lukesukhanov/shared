plugins {
    `kotlin-dsl`
    `maven-publish`
    alias(libs.plugins.spotless)
}

group = "ru.lukesv.shared"
version = "0.0.0-SNAPSHOT"

spotless {
    kotlin {
        target("src/main/kotlin/**/*.kt")
        ktlint()
    }
    kotlinGradle {
        target("*.gradle.kts", "src/main/kotlin/**/*.gradle.kts")
        ktlint()
    }
}

dependencies {
    implementation(libs.errorprone.plugin)
    implementation(libs.lombok.plugin)
    implementation(libs.spotless.plugin)
    implementation(libs.spring.boot.plugin)
}
