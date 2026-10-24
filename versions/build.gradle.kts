plugins {
    `maven-publish`
    `version-catalog`
    id("ru.lukesv.shared.spotless")
}

val starters =
    listOf(
        "oauth-resource-server-starter",
        "postgres-starter",
        "redis-starter",
        "s3-starter",
        "service-starter",
    )

catalog {
    versionCatalog {
        from(files("../gradle/libs.versions.toml"))

        version("shared", project.version.toString())
        starters.forEach { starter ->
            library("shared-$starter", project.group.toString(), starter).versionRef("shared")
        }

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
