plugins {
    id("shared.root")
}

val buildLogic = gradle.includedBuild("build-logic")

tasks.check {
    dependsOn(buildLogic.task(":spotlessCheck"))
}

tasks.spotlessApply {
    dependsOn(buildLogic.task(":spotlessApply"))
}
