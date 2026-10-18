plugins {
    id("shared.starter")
}

dependencies {
    api(projects.utils)
    api(platform(libs.aws.bom))
    api(libs.aws.s3)
    implementation(libs.aws.apache.client)
    implementation(libs.spring.boot.starter.validation)
}
