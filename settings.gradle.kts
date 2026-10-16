pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
    }
}

rootProject.name = "shared"

include("oauth-resource-server-starter")
include("optimistic-lock-starter")
include("postgres-starter")
include("redis-starter")
include("s3-starter")
include("service-starter")
include("utils")

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}
