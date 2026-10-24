dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
        create("pluginLibs") {
            from(files("../gradle/plugins.versions.toml"))
        }
    }
}

rootProject.name = "conventions"
