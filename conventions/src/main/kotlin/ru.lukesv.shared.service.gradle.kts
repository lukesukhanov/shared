plugins {
    id("org.springframework.boot")
    id("ru.lukesv.shared.java")
    id("ru.lukesv.shared.static-analysis")
    id("ru.lukesv.shared.style")
}

dependencies {
    val bom = platform(versionCatalog.library("spring-boot-dependencies"))
    implementation(versionCatalog.library("shared-service-starter"))
    developmentOnly(bom)
    testAndDevelopmentOnly(bom)
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
}
