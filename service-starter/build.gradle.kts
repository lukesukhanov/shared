plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(libs.spring.boot.starter.validation)
    api(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.aspectj)
    implementation(libs.spring.boot.starter.restclient)
}
