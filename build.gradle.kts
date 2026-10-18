plugins {
    base
    alias(libs.plugins.spotless)
}

spotless {
    kotlinGradle {
        target("*.gradle.kts")
        ktlint()
    }
}

tasks.check {
    dependsOn(gradle.includedBuild("build-logic").task(":spotlessCheck"))
}
