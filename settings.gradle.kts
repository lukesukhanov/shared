pluginManagement {
    includeBuild("conventions")
}

plugins {
    id("ru.lukesv.shared.base-settings")
}

rootProject.name = "shared"

val starters =
    layout.rootDirectory.asFile
        .listFiles { dir ->
            dir.name.endsWith("-starter") && dir.resolve("build.gradle.kts").isFile
        }.orEmpty()
        .map {
            it.name
        }.sorted()

include(starters)
include("shared-utils", "versions")
