plugins {
    id("ru.lukesv.shared.java")
    id("org.springframework.boot")
}

dependencies {
    implementation(versionCatalog.library("shared-service-starter"))
}
