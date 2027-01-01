plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
}

android {
    namespace = "seriouschoi.aircheck.core.systemcalendar"
}

dependencies {
    implementation(project(":core:domain"))

    implementation(libs.kotlinx.coroutines.android)
}
