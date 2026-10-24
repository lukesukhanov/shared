plugins {
    id("ru.lukesv.shared.library")
}

dependencies {
    api(libs.apache.commons.lang3)
    api(libs.apache.commons.text)
    api(libs.guava)
    api(libs.nimbus.jose.jwt)
    api(libs.slf4j.api)
}
