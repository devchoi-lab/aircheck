import com.android.build.api.dsl.LibraryExtension
import org.gradle.accessors.dm.LibrariesForLibs

// Compose를 쓰는 안드로이드 라이브러리 모듈의 공통 설정 (#305)
// 켜는 것과 BOM(버전 묶음)만 둔다. ui·material3·tooling처럼 모듈마다 다른 의존성은 모듈 파일에 둔다
val libs = the<LibrariesForLibs>()

pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

// android 블록은 안드로이드 플러그인이 붙은 뒤에만 있다. 모듈에 적은 순서와 상관없이 기다렸다 설정한다
pluginManager.withPlugin("com.android.library") {
    extensions.configure<LibraryExtension> {
        buildFeatures {
            compose = true
        }
    }
}

dependencies {
    "implementation"(platform(libs.compose.bom))
}
