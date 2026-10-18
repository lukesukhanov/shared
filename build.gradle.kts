plugins {
    id("shared.root")
}

tasks.check {
    dependsOn(gradle.includedBuild("build-logic").task(":spotlessCheck"))
}
