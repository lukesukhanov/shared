plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(projects.sharedUtils)
    api(libs.jedis)
    implementation(libs.spring.boot.starter.validation)
}
