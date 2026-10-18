plugins {
    id("shared.java-library")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    api(libs.findLibrary("spring-boot-starter").get())
    annotationProcessor(libs.findLibrary("spring-boot-autoconfigure-processor").get())
    annotationProcessor(libs.findLibrary("spring-boot-configuration-processor").get())
}
