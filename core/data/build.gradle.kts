plugins {
    id("aircheck.android.library")
    id("aircheck.hilt")
}

android {
    namespace = "seriouschoi.aircheck.core.data"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:network"))

    implementation(libs.kotlinx.coroutines.android)
}
