dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
        gradlePluginPortal {
            content {
                includeGroup("io.freefair.gradle")
                includeGroup("net.ltgt.gradle")
                includeGroup("org.gradle.toolchains")
            }
        }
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
