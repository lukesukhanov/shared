plugins {
    id("ru.lukesv.shared.root")
}

val buildLogic = gradle.includedBuild("build-logic")

tasks.check {
    dependsOn(buildLogic.task(":check"))
}

tasks.spotlessCheck {
    dependsOn(buildLogic.task(":spotlessCheck"))
}

tasks.spotlessApply {
    dependsOn(buildLogic.task(":spotlessApply"))
}

tasks.register("publishToMavenLocal") {
    group = "publishing"
    description = "Публикует все модули и build-logic в mavenLocal"
    dependsOn(buildLogic.task(":publishToMavenLocal"))
}
