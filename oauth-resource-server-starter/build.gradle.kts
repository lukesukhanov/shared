plugins {
    id("shared.starter")
}

dependencies {
    api(project(":utils"))
    api(libs.spring.boot.starter.oauth2.resource.server)
}
