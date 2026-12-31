plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// 저장한 법정동 어댑터 (#228). 도메인 port SavedBjdRepository를 :core:database로 구현한다.
// 엔티티 ↔ 도메인 변환은 여기서 하고, DB 모듈은 도메인을 모르게 둔다.
android {
    namespace = "seriouschoi.aircheck.core.savedbjd"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:database"))

    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
