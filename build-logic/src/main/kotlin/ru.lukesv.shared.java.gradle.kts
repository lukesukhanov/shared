import gradle.kotlin.dsl.accessors._900d18cc2d77889209527ae70d7d6b0f.api
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    java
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
    api(versionCatalog.library("jspecify"))
    errorprone(versionCatalog.library("errorprone-core"))
    errorprone(versionCatalog.library("nullaway"))
    testImplementation(versionCatalog.library("assertj-core"))
    testImplementation(versionCatalog.library("equalsverifier"))
}
