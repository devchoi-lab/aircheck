plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "seriouschoi.aircheck.core.network"
}

dependencies {
    implementation(project(":core:config"))
    implementation(project(":core:firebase"))

    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
}
