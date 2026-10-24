plugins {
    id("ru.lukesv.shared.root")
}

val conventions = gradle.includedBuild("conventions")

tasks.check {
    dependsOn(conventions.task(":check"))
}

tasks.spotlessCheck {
    dependsOn(conventions.task(":spotlessCheck"))
}

tasks.spotlessApply {
    dependsOn(conventions.task(":spotlessApply"))
}

tasks.register("publishToMavenLocal") {
    group = "publishing"
    description = "Публикует все модули и build-logic в mavenLocal"
    dependsOn(conventions.task(":publishToMavenLocal"))
}
