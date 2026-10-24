plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(projects.sharedUtils)
    api(libs.spring.boot.starter.oauth2.resource.server)
    api(libs.spring.boot.starter.webmvc)
}
