import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    `java-library`
    `maven-publish`
    id("com.diffplug.spotless")
    id("io.freefair.lombok")
    id("net.ltgt.errorprone")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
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
    kotlinGradle {
        ktlint()
    }
}

lombok {
    version = libs.version("lombok")
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
    options.errorprone {
        check("NullAway", CheckSeverity.ERROR)
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")
    }
}

tasks.compileTestJava {
    options.errorprone.disable("NullAway")
}

tasks.test {
    useJUnitPlatform()
}

dependencies {
    api(platform(libs.library("spring-boot-dependencies")))
    api(libs.library("jspecify"))
    annotationProcessor(platform(libs.library("spring-boot-dependencies")))
    errorprone(libs.library("errorprone-core"))
    errorprone(libs.library("nullaway"))
    testImplementation(libs.library("assertj-core"))
    testImplementation(libs.library("equalsverifier"))
    testImplementation(libs.library("junit-jupiter"))
    testRuntimeOnly(libs.library("junit-platform-launcher"))
}
