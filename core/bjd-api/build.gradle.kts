plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
    alias(libs.plugins.kotlin.serialization)
}

// 법정동 검색: 서버 api/v1/bjd/search를 부른다 (#223).
// 앱이 법정동 데이터를 들고 있지 않는 이유: iOS 앱도 같은 검색을 쓰고, 법정동 코드가 서버와 같아야 한다.
android {
    namespace = "seriouschoi.aircheck.core.bjdapi"
}

dependencies {
    implementation(project(":core:domain"))

    // Retrofit 인스턴스(baseUrl·App Check·Json 설정)는 :core:network의 NetworkModule이 Hilt로 제공한다
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
