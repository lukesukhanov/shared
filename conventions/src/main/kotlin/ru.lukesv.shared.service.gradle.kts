plugins {
    id("ru.lukesv.shared.java")
    id("org.springframework.boot")
}

dependencies {
    val bom = platform(versionCatalog.library("spring-boot-dependencies"))
    developmentOnly(bom)
    testAndDevelopmentOnly(bom)
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
    testImplementation(versionCatalog.library("spring-boot-starter-test"))
}
