plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(libs.spring.boot.starter.oauth2.resource.server)
    api(libs.spring.boot.starter.webmvc)
}
