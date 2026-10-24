pluginManagement {
    includeBuild("conventions")
}

plugins {
    id("ru.lukesv.shared.base-settings")
}

rootProject.name = "shared"

val starters =
    listOf(
        "oauth-resource-server-starter",
        "postgres-starter",
        "redis-starter",
        "s3-starter",
        "service-starter",
    )

include(starters)
include("shared-utils", "versions")

gradle.lifecycle.beforeProject(
    starters.let { names ->
        IsolatedAction<Project> {
            if (path == ":versions") {
                extra["starters"] = names
            }
        }
    },
)
