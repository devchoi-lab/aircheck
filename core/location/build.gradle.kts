plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
}

android {
    namespace = "seriouschoi.aircheck.core.location"
}

dependencies {
    implementation(project(":core:domain"))

    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)
}
