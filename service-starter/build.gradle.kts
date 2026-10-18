plugins {
    id("shared.starter")
}

dependencies {
    api(project(":utils"))
    api(libs.spring.boot.starter.validation)
    api(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.aspectj)
    implementation(libs.spring.boot.starter.restclient)
}
