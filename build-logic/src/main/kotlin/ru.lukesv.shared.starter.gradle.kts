plugins {
    id("ru.lukesv.shared.library")
}

dependencies {
    api(project(":shared-utils"))
    api(versionCatalog.library("spring-boot-starter"))
    annotationProcessor(platform(versionCatalog.library("spring-boot-dependencies")))
    annotationProcessor(versionCatalog.library("spring-boot-autoconfigure-processor"))
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
    testImplementation(versionCatalog.library("spring-boot-starter-test"))
}
