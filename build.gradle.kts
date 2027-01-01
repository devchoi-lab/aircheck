plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
}

// 모든 모듈의 Kotlin 경고를 오류로 만든다 (#302). 경고는 로그에만 찍혀서 리뷰에서 놓친다
// 지금 경고가 0개라서 0개를 지킨다. 어쩔 수 없는 경고는 그 줄에만 @Suppress와 이유를 남긴다
// 빌드 스크립트(*.gradle.kts) 경고는 gradle.properties의 kotlin.dsl 속성이 맡는다
subprojects {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>>().configureEach {
        compilerOptions.allWarningsAsErrors.set(true)
    }
}

// 코드 모양(ktlint)과 Compose 관례(compose-rules) 검사 (#283)
// 모듈마다 돌리면 결과 파일이 모듈 수만큼 생겨서, 루트에서 한 번에 돌려 SARIF 하나로 만든다
// ktlint는 프로젝트 Kotlin 컴파일러를 안 쓰고 자기 것으로 소스만 읽어서, 앱 Kotlin 버전과 따로 간다
// 루트엔 java 플러그인이 없어서 "실행용 JVM 라이브러리"를 받는다는 걸 직접 적는다.
// 안 적으면 guava(안드로이드용·JVM용)처럼 변형이 여럿인 라이브러리에서 고르지 못해 실패한다
fun AttributeContainer.jvmRuntimeLibrary() {
    attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
    attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
    attribute(
        TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
        objects.named(TargetJvmEnvironment.STANDARD_JVM),
    )
    // 의존성을 따로 받는다. 한 jar로 묶인(shadowed) 것과 섞이면 같은 클래스가 두 번 들어간다
    attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
}

// by configurations.creating은 Gradle 9.6에서 deprecated라 create로 만든다 (#302)
val ktlint: Configuration = configurations.create("ktlint") {
    attributes { jvmRuntimeLibrary() }
}

// compose-rules는 검사에만 넣는다. 자동 수정에 넣으면 ViewModel을 파라미터로 옮기는 것처럼
// 설계를 바꾸는 수정까지 해 버려서(모양도 깨진다), Compose 지적은 사람이 보고 고친다
// 속성은 ktlint와 같다. 복사해 오던 addAllLater는 incubating이라 같은 함수를 부른다 (#302)
val composeRules: Configuration = configurations.create("composeRules") {
    attributes { jvmRuntimeLibrary() }
}

dependencies {
    ktlint(libs.ktlint.cli)
    // 클래스패스에 두면 ktlint가 규칙 묶음으로 알아서 읽는다
    composeRules(libs.compose.rules.ktlint)
}

val ktlintTargets: List<String> = listOf("**/src/**/*.kt", "**/*.kts", "!**/build/**")

tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "코드 모양과 Compose 관례를 검사한다. 결과는 build/reports/ktlint.sarif"
    classpath = ktlint + composeRules
    mainClass.set("io.github.ktlint.core.Main")
    args(
        ktlintTargets +
            listOf("--reporter=plain", "--reporter=sarif,output=build/reports/ktlint.sarif"),
    )
    // SARIF 리포터는 파일 경로를 홈 폴더 기준으로 적는다. 그러면 code scanning이 레포 파일을
    // 못 찾아서, 이 실행에서만 홈을 레포 루트로 둔다
    systemProperty("user.home", rootDir.absolutePath)
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "코드 모양만 자동으로 고친다. Compose 지적은 손으로 고친다"
    classpath = ktlint
    mainClass.set("io.github.ktlint.core.Main")
    args(listOf("-F") + ktlintTargets)
}
