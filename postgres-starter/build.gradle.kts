plugins {
    id("shared.starter")
}

dependencies {
    api(project(":utils"))
    api(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.liquibase)
    runtimeOnly(libs.postgres)
}
