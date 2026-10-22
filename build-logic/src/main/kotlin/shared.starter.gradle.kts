plugins {
    id("shared.java-library")
}

dependencies {
    api(libs.library("spring-boot-starter"))
    annotationProcessor(platform(libs.library("spring-boot-dependencies")))
    annotationProcessor(libs.library("spring-boot-autoconfigure-processor"))
    annotationProcessor(libs.library("spring-boot-configuration-processor"))
    testImplementation(libs.library("spring-boot-test"))
}
