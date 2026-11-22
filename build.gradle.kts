plugins {
    id("ru.lukesv.shared.root")
}

val conventions = gradle.includedBuild("conventions")

tasks.check {
    dependsOn(conventions.task(":check"))
}

tasks.clean {
    dependsOn(conventions.task(":clean"))
}

tasks.spotlessApply {
    dependsOn(conventions.task(":spotlessApply"))
}

tasks.spotlessCheck {
    dependsOn(conventions.task(":spotlessCheck"))
}

tasks.register("publishToMavenLocal") {
    group = "publishing"
    dependsOn(conventions.task(":publishToMavenLocal"))
}
