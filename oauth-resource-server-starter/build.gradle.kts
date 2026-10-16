plugins {
    id("shared.java-library")
}

dependencies {
    api(project(":utils"))
    api(libs.spring.boot.starter.oauth2.resource.server)
}
