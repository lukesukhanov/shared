plugins {
    id("shared.java-library")
}

dependencies {
    api(project(":utils"))
    api(libs.spring.boot.starter.validation)
    api(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.aspectj)
    implementation(libs.spring.boot.starter.restclient)
}
