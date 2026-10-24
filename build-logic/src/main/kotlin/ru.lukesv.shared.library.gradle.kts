import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok")
    id("net.ltgt.errorprone")
    id("ru.lukesv.shared.spotless")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(versionCatalog.version("java").toInt())
    }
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

spotless {
    java {
        googleJavaFormat(versionCatalog.version("google-java-format"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
    options.errorprone {
        check("NullAway", CheckSeverity.ERROR)
        option("NullAway:AnnotatedPackages", "ru.lukesv")
        option("NullAway:JSpecifyMode", "true")
    }
}

tasks.compileTestJava {
    options.errorprone.disable("NullAway")
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
        }
    }
}

dependencies {
    api(platform(versionCatalog.library("spring-boot-dependencies")))
    api(versionCatalog.library("jspecify"))
    errorprone(versionCatalog.library("errorprone-core"))
    errorprone(versionCatalog.library("nullaway"))
    testImplementation(versionCatalog.library("assertj-core"))
    testImplementation(versionCatalog.library("equalsverifier"))
}
