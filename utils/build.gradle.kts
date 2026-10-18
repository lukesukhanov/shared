plugins {
    id("shared.java-library")
}

dependencies {
    api(libs.apache.commons.lang3)
    api(libs.apache.commons.text)
    api(libs.google.guava)
    api(libs.jakarta.annotations)
    api(libs.nimbus.jose.jwt)
    api(libs.slf4j.api)
}
