plugins {
    id("shared.java-library")
}

dependencies {
    api(project(":utils"))
    api(libs.jedis)
    implementation(libs.spring.boot.starter.validation)
}
