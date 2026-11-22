plugins {
    `java-library`
    `maven-publish`
    id("ru.lukesv.shared.java")
    id("ru.lukesv.shared.static-analysis")
    id("ru.lukesv.shared.style")
}

java {
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("java") {
            from(components["java"])
            versionMapping {
                usage("java-api") {
                    fromResolutionOf("runtimeClasspath")
                }
                usage("java-runtime") {
                    fromResolutionResult()
                }
            }
        }
    }
}

dependencies {
    api(platform(versionCatalog.library("spring-boot-dependencies")))
    api(versionCatalog.library("jspecify"))
}
