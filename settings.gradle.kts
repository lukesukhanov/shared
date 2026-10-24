pluginManagement {
    includeBuild("build-logic")
}

plugins {
    id("ru.lukesv.shared.base-settings")
}

rootProject.name = "shared"

include(
    "oauth-resource-server-starter",
    "postgres-starter",
    "redis-starter",
    "s3-starter",
    "service-starter",
    "shared-utils",
    "versions",
)
