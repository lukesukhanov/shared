plugins {
    id("shared.starter")
}

dependencies {
    api(platform(libs.aws.bom))
    api(libs.aws.s3)
    api(projects.sharedUtils)
    implementation(libs.aws.apache.client)
    implementation(libs.spring.boot.starter.validation)
}
