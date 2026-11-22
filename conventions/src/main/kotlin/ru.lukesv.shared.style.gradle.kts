import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    id("net.ltgt.errorprone")
    id("ru.lukesv.shared.spotless")
}

spotless {
    java {
        googleJavaFormat(versionCatalog.version("google-java-format"))
    }
}

tasks.withType<JavaCompile>().configureEach {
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

dependencies {
    errorprone(versionCatalog.library("errorprone-core"))
    errorprone(versionCatalog.library("nullaway"))
}
