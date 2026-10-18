plugins {
    `kotlin-dsl`
    alias(libs.plugins.spotless)
}

spotless {
    kotlinGradle {
        target("*.gradle.kts", "src/main/kotlin/**/*.gradle.kts", "../*.gradle.kts")
        ktlint()
    }
}

dependencies {
    implementation(libs.lombok.plugin)
    implementation(libs.errorprone.plugin)
    implementation(libs.spotless.plugin)
}
