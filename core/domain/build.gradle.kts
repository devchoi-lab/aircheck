import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
}

// 도메인: 요구사항을 담는 모델, UseCase, Repository 인터페이스.
// 순수 Kotlin 모듈이라 android.*를 쓰면 컴파일이 안 된다. 안드로이드나 서버 API가 바뀌어도
// 요구사항 코드는 그대로 두고, 테스트를 기기나 Robolectric 없이 돌리기 위해서다.
// 허용: 코루틴(비동기 흐름 표현), javax.inject(@Inject 표시만, Hilt는 모른다).
// 금지: 안드로이드·Compose·Hilt·Retrofit·Room과 다른 모듈.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
