plugins {
    id("shared.java-library")
}

dependencies {
    api(project(":utils"))
    implementation(libs.spring.boot.starter.aspectj)
}
