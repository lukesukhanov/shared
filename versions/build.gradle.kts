plugins {
    `maven-publish`
    `version-catalog`
    id("ru.lukesv.shared.spotless")
}

@Suppress("UNCHECKED_CAST")
val starters = extra["starters"] as List<String>

catalog {
    versionCatalog {
        from(files(layout.settingsDirectory.file("gradle/libs.versions.toml")))
        version("shared", project.version.toString())
        starters.forEach { starter ->
            library("shared-$starter", project.group.toString(), starter).versionRef("shared")
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("versions") {
            from(components["versionCatalog"])
        }
    }
}
