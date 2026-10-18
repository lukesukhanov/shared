import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    `java-library`
    `maven-publish`
    id("io.freefair.lombok")
    id("net.ltgt.errorprone")
    id("shared.spotless")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.version("java").toInt())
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
        googleJavaFormat(libs.version("google-java-format"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
    options.errorprone {
        check("NullAway", CheckSeverity.ERROR)
        option("NullAway:AnnotatedPackages", "ru.lukesv.shared")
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
    api(platform(libs.library("spring-boot-dependencies")))
    api(libs.library("jspecify"))
    errorprone(libs.library("errorprone-core"))
    errorprone(libs.library("nullaway"))
    testImplementation(libs.library("assertj-core"))
    testImplementation(libs.library("equalsverifier"))
}
