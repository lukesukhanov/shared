plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(libs.jedis)
    implementation(libs.spring.boot.starter.validation)
}
