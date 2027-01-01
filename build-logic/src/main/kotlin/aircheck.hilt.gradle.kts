import org.gradle.accessors.dm.LibrariesForLibs

// Hilt를 쓰는 모듈의 공통 설정 (#305)
// Hilt는 KSP로 코드를 만들어서 둘을 같이 붙인다
val libs = the<LibrariesForLibs>()

pluginManager.apply("com.google.dagger.hilt.android")
pluginManager.apply("com.google.devtools.ksp")

dependencies {
    "implementation"(libs.hilt.android)
    "ksp"(libs.hilt.compiler)
}
