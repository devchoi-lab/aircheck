plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// 새 코드가 함께 쓰는 로컬 DB (#228).
// 테이블 모양(엔티티), 쿼리(DAO), DB 버전·마이그레이션만 둔다. 도메인 모델은 모른다.
// 엔티티 ↔ 도메인 변환과 port 구현은 이 모듈을 의존하는 어댑터 모듈(:core:saved-bjd 등)이 한다.
android {
    namespace = "seriouschoi.aircheck.core.database"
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

ksp {
    // 스키마 JSON을 schemas/<DB 클래스 FQN>/<version>.json에 남긴다. 마이그레이션 입력으로 쓴다
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
