plugins {
    id("ru.lukesv.shared.java")
    id("org.springframework.boot")
}

dependencies {
    val bom = platform(versionCatalog.library("spring-boot-dependencies"))
    implementation(versionCatalog.library("shared-service-starter"))
    developmentOnly(bom)
    testAndDevelopmentOnly(bom)
    annotationProcessor(bom)
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
    testImplementation(versionCatalog.library("spring-boot-starter-test"))
}
