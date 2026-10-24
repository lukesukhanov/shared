plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(projects.sharedUtils)
    api(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.liquibase)
    runtimeOnly(libs.postgresql)
    testImplementation(libs.spring.boot.starter.aspectj)
}
