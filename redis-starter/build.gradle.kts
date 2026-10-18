plugins {
    id("shared.starter")
}

dependencies {
    api(projects.utils)
    api(libs.jedis)
    implementation(libs.spring.boot.starter.validation)
}
