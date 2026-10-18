plugins {
    id("shared.java-library")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    annotationProcessor(platform(libs.findLibrary("spring-boot-dependencies").get()))
    annotationProcessor(libs.findLibrary("spring-boot-autoconfigure-processor").get())
    annotationProcessor(libs.findLibrary("spring-boot-configuration-processor").get())
    api(libs.findLibrary("spring-boot-starter").get())
}
