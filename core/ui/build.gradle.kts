plugins {
    id("aircheck.android.library")
    id("aircheck.android.compose")
}

android {
    namespace = "seriouschoi.aircheck.core.ui"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:resource"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)

    // Ads
}
