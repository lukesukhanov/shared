import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    java
    id("io.freefair.lombok")
    id("ru.lukesv.shared.spotless")
    id("net.ltgt.errorprone")
    id("org.springframework.boot")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(versionCatalog.version("java").toInt())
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
        option("NullAway:AnnotatedPackages", "ru.lukesv.login")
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
    implementation(platform(versionCatalog.library("spring-boot-dependencies")))
    implementation(versionCatalog.library("jspecify"))
    implementation(versionCatalog.library("shared-service-starter"))
    errorprone(versionCatalog.library("errorprone-core"))
    errorprone(versionCatalog.library("nullaway"))
    annotationProcessor(platform(versionCatalog.library("spring-boot-dependencies")))
    annotationProcessor(versionCatalog.library("spring-boot-autoconfigure-processor"))
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
    testImplementation(versionCatalog.library("assertj-core"))
    testImplementation(versionCatalog.library("equalsverifier"))
    testImplementation(versionCatalog.library("spring-boot-test"))
}
