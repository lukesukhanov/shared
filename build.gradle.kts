plugins {
    id("ru.lukesv.shared.root")
}

val buildLogic = gradle.includedBuild("build-logic")

tasks.register("publishToMavenLocal") {
    group = "publishing"
    dependsOn(buildLogic.task(":publishToMavenLocal"))
}

tasks.spotlessCheck {
    dependsOn(buildLogic.task(":spotlessCheck"))
}

tasks.spotlessApply {
    dependsOn(buildLogic.task(":spotlessApply"))
}
