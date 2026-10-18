plugins {
    base
    id("com.diffplug.spotless")
}

spotless {
    kotlinGradle {
        target("*.gradle.kts")
        ktlint()
    }
}
