import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics.plugin)
}

android {
    namespace = "seriouschoi.aircheck"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    signingConfigs {
        getByName("debug") {
            // 프로젝트 내 debug.keystore가 있으면 사용 (App Check용 고정 SHA-256)
            // 없으면 기본 Android debug keystore 사용 (CI 환경)
            val debugKeystoreFile = file("debug.keystore")
            if (debugKeystoreFile.exists()) {
                storeFile = debugKeystoreFile
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        create("release") {
            // release 서명 값은 local.properties에서 읽는다. 파일이나 값이 없으면 바로 실패한다 (#300)
            // 키를 인수인계 받지 못한 상태라서다. 이 블록은 debug 빌드에서도 돈다
            // release 키는 CI Prod에만 두고, debug만 빌드하는 CI는 가짜 값으로 채운다
            val props = Properties()
            rootProject.file("local.properties").inputStream().use { props.load(it) }

            fun required(key: String): String =
                props.getProperty(key) ?: error("local.properties에 $key 가 없다")
            storeFile = file(required("RELEASE_STORE_FILE"))
            storePassword = required("RELEASE_STORE_PASSWORD")
            keyAlias = required("RELEASE_KEY_ALIAS")
            keyPassword = required("RELEASE_KEY_PASSWORD")
        }
    }

    defaultConfig {
        applicationId = "seriouschoi.aircheck"
        minSdk = 26
        targetSdk = 37
        // CI: VERSION_CODE 환경변수, 로컬: 수동 관리
        versionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 6
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "APP_CHECK_DEBUG_TOKEN",
                "\"b69f4d24-92dd-4e27-ba86-247ca838d843\"",
            )
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            buildConfigField("String", "APP_CHECK_DEBUG_TOKEN", "\"\"")
        }
    }

    // 서버 환경. 빌드 타입(debug/release)과 별개라 조합할 수 있다 (예: devRelease).
    // 환경마다 다른 구현은 src/dev, src/prod에 둔다 (ApiConfig)
    flavorDimensions += "environment"
    productFlavors {
        create("dev") { dimension = "environment" }
        create("prod") { dimension = "environment" }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // app lint 한 번으로 의존하는 모듈까지 검사해 결과를 SARIF 하나로 낸다 (#261)
    // app에 연결되지 않은 모듈은 빠진다. 연결할 때 걸린다
    lint {
        checkDependencies = true
    }
}

// 빌드 파일명에 버전정보 + 날짜시간 추가
val buildTime = SimpleDateFormat("yyyyMMdd-HHmm").format(Date())
val vCode = android.defaultConfig.versionCode
val vName = android.defaultConfig.versionName

// APK 파일명
androidComponents {
    onVariants { variant ->
        val name = "aircheck-${variant.flavorName}-${variant.buildType}" +
            "-$vCode-$vName-$buildTime.apk"
        variant.outputs.forEach { it.outputFileName.set(name) }
    }
}

// AAB 파일명 (base.archivesName)
base.archivesName.set("aircheck-$vCode-$vName-$buildTime")

dependencies {
    implementation(project(":core:config"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:system-calendar"))
    implementation(project(":core:location"))
    implementation(project(":core:weather-api"))
    implementation(project(":core:bjd-api"))
    implementation(project(":core:saved-bjd"))
    implementation(project(":core:ui"))
    // 앱 맨 위 테마(AcTheme) (#274)
    implementation(project(":core:designsystem"))
    implementation(project(":core:firebase"))
    implementation(project(":feature:weather"))
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.navigation.compose)
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // WorkManager
    implementation(libs.work.runtime)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    debugImplementation(libs.compose.ui.tooling)
}
