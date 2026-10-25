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
        languageVersion = JavaLanguageVersion.of(versionCatalog.version("java-toolchain").toInt())
    }
}

spotless {
    java {
        googleJavaFormat(versionCatalog.version("google-java-format"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.forkOptions.jvmArgumentProviders.add(UnsafeMemoryAccessArgumentProvider())
    options.compilerArgs.addAll(
        listOf(
            "-parameters",
            "-Xdoclint:all,-missing",
            "-Xlint:all,-processing",
            "-Werror",
        ),
    )
    val isMainSourceSet = name == JavaPlugin.COMPILE_JAVA_TASK_NAME
    options.errorprone {
        disableWarningsInGeneratedCode = true
        disable("UnrecognisedJavadocTag")
        if (isMainSourceSet) {
            check("NullAway", CheckSeverity.ERROR)
            option("NullAway:AnnotatedPackages", "ru.lukesv")
            option("NullAway:JSpecifyMode", "true")
        } else {
            disable("NullAway")
        }
    }
}

val mockitoAgent =
    configurations.create("mockitoAgent") {
        isCanBeConsumed = false
    }

tasks.withType<Test>().configureEach {
    jvmArgumentProviders.add(MockitoAgentArgumentProvider(mockitoAgent))
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
        }
    }
}

dependencies {
    val bom = platform(versionCatalog.library("spring-boot-dependencies"))
    implementation(bom)
    annotationProcessor(bom)
    errorprone(versionCatalog.library("errorprone-core"))
    errorprone(versionCatalog.library("nullaway"))
    testImplementation(versionCatalog.library("assertj-core"))
    testImplementation(versionCatalog.library("equalsverifier"))
    mockitoAgent(bom)
    mockitoAgent(versionCatalog.library("mockito-core")) {
        isTransitive = false
    }
}
