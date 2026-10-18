plugins { `kotlin-dsl` }

dependencies {
    implementation(libs.lombok.plugin)
    implementation(libs.errorprone.plugin)
    implementation(libs.spotless.plugin)
}
