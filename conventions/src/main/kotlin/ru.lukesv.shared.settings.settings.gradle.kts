plugins {
    id("ru.lukesv.shared.base")
}

dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository { mavenLocal() }
            filter { includeGroup(SHARED_GROUP) }
        }
    }
    versionCatalogs {
        create("libs") {
            from("$SHARED_GROUP:versions:$SHARED_VERSION")
        }
    }
}
