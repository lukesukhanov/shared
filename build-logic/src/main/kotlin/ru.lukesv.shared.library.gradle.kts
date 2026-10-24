import gradle.kotlin.dsl.accessors._e9468ae0f46ad7731f9b5e58340b39d7.java

plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok")
    id("net.ltgt.errorprone")
    id("ru.lukesv.shared.java")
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
