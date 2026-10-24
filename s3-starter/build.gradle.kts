plugins {
    id("ru.lukesv.shared.starter")
}

dependencies {
    api(platform(libs.aws.bom))
    api(projects.sharedUtils)
    api(libs.aws.s3)
    implementation(libs.aws.apache.client)
    implementation(libs.spring.boot.starter.validation)
}
