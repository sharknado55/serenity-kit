// No versions here: they come from the build this module is part of.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.sharknado55.serenitykit"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    api(platform("androidx.compose:compose-bom:2025.05.01"))
    api("androidx.compose.foundation:foundation")
    implementation("androidx.core:core:1.13.1")
    // Compose asks for a much older one. This is the version Serenity uses, so the kit is checked against the same libraries.
    constraints { implementation("androidx.activity:activity-ktx:1.10.1") }
}
