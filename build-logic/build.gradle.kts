plugins {
    `kotlin-dsl`
    alias(libs.plugins.spotless)
}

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
