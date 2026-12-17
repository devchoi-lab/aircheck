plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// 디자인 시스템: 테마·토큰·아이콘·공용 부품과 디자인 시안 화면.
// 다른 모듈과 연결 없이 Compose·Material만 의존한다 (core:domain 등 금지).
// 공개 컴포저블·테마·아이콘은 접두사 Ac(AirCheck)를 붙인다 (예: AcTheme, AcIcon, AcScaledIcon).
// Material 컴포넌트와 구분되고, 자동완성에서 디자인 시스템 것만 모아 볼 수 있다.
// 화면 안 private 컴포저블과 색 정의(AirGradeColor)에는 붙이지 않는다.
android {
    namespace = "seriouschoi.aircheck.core.designsystem"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons.extended)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}
