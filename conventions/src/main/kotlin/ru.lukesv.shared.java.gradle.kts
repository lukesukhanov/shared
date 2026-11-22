plugins {
    java
    id("io.freefair.lombok")
    id("ru.lukesv.shared.style")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(versionCatalog.version("java-toolchain").toInt())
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
}

dependencies {
    val bom = platform(versionCatalog.library("spring-boot-dependencies"))
    implementation(bom)
    annotationProcessor(bom)
}
