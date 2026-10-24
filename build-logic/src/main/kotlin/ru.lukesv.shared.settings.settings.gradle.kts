plugins {
    id("org.gradle.toolchains.foojay-resolver-convention")
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        exclusiveContent {
            forRepository { mavenLocal() }
            filter { includeGroup("ru.lukesv.shared") }
        }
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from("ru.lukesv.shared:versions:${providers.gradleProperty("sharedVersion").get()}")
        }
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
