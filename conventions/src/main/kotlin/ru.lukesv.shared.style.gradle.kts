plugins {
    id("ru.lukesv.shared.spotless")
}

spotless {
    java {
        googleJavaFormat(versionCatalog.version("google-java-format"))
    }
}
