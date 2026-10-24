plugins {
    `maven-publish`
    `version-catalog`
    id("ru.lukesv.shared.spotless")
}

val starters =
    layout.settingsDirectory.asFile
        .listFiles { dir ->
            dir.name.endsWith("-starter") && dir.resolve("build.gradle.kts").isFile
        }.orEmpty()
        .map {
            it.name
        }.sorted()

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
