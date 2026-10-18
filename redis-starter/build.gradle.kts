plugins {
    id("shared.starter")
}

dependencies {
    api(project(":utils"))
    api(libs.jedis)
    implementation(libs.spring.boot.starter.validation)
}
