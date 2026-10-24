plugins {
    `maven-publish`
    `version-catalog`
    id("ru.lukesv.shared.spotless")
}

catalog {
    versionCatalog {
        from(files("../gradle/libs.versions.toml"))

        version("shared", project.version.toString())
        library(
            "shared-oauth-resource-server-starter",
            "ru.lukesv.shared",
            "oauth-resource-server-starter",
        ).versionRef("shared")
        library(
            "shared-postgres-starter",
            "ru.lukesv.shared",
            "postgres-starter",
        ).versionRef("shared")
        library("shared-redis-starter", "ru.lukesv.shared", "redis-starter").versionRef("shared")
        library("shared-s3-starter", "ru.lukesv.shared", "s3-starter").versionRef("shared")
        library(
            "shared-service-starter",
            "ru.lukesv.shared",
            "service-starter",
        ).versionRef("shared")

        plugin("shared-library", "ru.lukesv.shared.library").versionRef("shared")
        plugin("shared-root", "ru.lukesv.shared.root").versionRef("shared")
        plugin("shared-service", "ru.lukesv.shared.service").versionRef("shared")
    }
}

publishing {
    publications {
        create<MavenPublication>("versions") {
            from(components["versionCatalog"])
        }
    }
}
