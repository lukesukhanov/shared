plugins {
    id("org.springframework.boot")
    id("ru.lukesv.shared.java")
    id("ru.lukesv.shared.static-analysis")
    id("ru.lukesv.shared.style")
}

dependencies {
    api(project(":shared-utils"))
    api(versionCatalog.library("spring-boot-starter"))
    annotationProcessor(versionCatalog.library("spring-boot-autoconfigure-processor"))
    annotationProcessor(versionCatalog.library("spring-boot-configuration-processor"))
}
