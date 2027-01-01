plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "seriouschoi.aircheck.core.weatherapi"
}

dependencies {
    implementation(project(":core:domain"))

    // Retrofit 인스턴스(baseUrl·App Check·Json 설정)는 :core:network의 NetworkModule이 Hilt로 제공한다
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
