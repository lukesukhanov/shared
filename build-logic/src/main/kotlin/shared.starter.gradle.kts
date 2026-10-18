plugins {
    id("shared.java-library")
}

dependencies {
    api(libs.library("spring-boot-starter"))
    annotationProcessor(libs.library("spring-boot-autoconfigure-processor"))
    annotationProcessor(libs.library("spring-boot-configuration-processor"))
}
