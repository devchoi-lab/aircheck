plugins {
    id("aircheck.android.library")
    id("aircheck.android.compose")
}

android {
    namespace = "seriouschoi.aircheck.core.resource"
}

dependencies {
    implementation(libs.compose.ui)
}
