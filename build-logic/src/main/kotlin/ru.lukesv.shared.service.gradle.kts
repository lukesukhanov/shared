plugins {
    id("ru.lukesv.shared.java")
    id("org.springframework.boot")
}

dependencies {
    implementation(versionCatalog.library("shared-service-starter"))
    annotationProcessor(platform(versionCatalog.library("spring-boot-dependencies")))
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
    testImplementation(versionCatalog.library("spring-boot-starter-test"))
}
