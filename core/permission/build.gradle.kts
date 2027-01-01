plugins {
    id("aircheck.android.library")
    id("aircheck.android.compose")
}

android {
    namespace = "seriouschoi.aircheck.core.permission"
}

dependencies {
    implementation(project(":core:resource"))
    implementation(project(":core:designsystem"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.lifecycle.runtime.compose)

    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    testImplementation(libs.junit)
}
