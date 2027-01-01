import com.android.build.api.dsl.LibraryExtension

// 안드로이드 라이브러리 모듈의 공통 설정 (#305)
// 모든 라이브러리 모듈이 같아야 하는 SDK·Java 버전만 둔다. namespace와 의존성은 모듈 파일에 둔다
pluginManager.apply("com.android.library")

extensions.configure<LibraryExtension> {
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
