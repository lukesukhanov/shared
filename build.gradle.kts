plugins {
    id("ru.lukesv.shared.root")
}

val buildLogic = gradle.includedBuild("build-logic")

tasks.register("publishToMavenLocal") {
    dependsOn(buildLogic.task(":publishToMavenLocal"))
    dependsOn(
        subprojects.map {
            "${it.path}:publishToMavenLocal"
        },
    )
}

tasks.spotlessCheck {
    dependsOn(buildLogic.task(":spotlessCheck"))
}

tasks.spotlessApply {
    dependsOn(buildLogic.task(":spotlessApply"))
}
