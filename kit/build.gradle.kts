import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

// No versions here: they come from the build this module is part of.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Android Gradle plugin 9 has Kotlin built in and refuses this one. Older versions need it.
if (extensions.findByName("kotlin") == null) apply(plugin = "org.jetbrains.kotlin.android")

android {
    namespace = "dev.sharknado55.serenitykit"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.withType<KotlinJvmCompile>().configureEach { compilerOptions.jvmTarget.set(JvmTarget.JVM_17) }

dependencies {
    api(platform("androidx.compose:compose-bom:2025.05.01"))
    api("androidx.compose.foundation:foundation")
    implementation("androidx.core:core:1.13.1")
    // Compose asks for a much older one. This is the version Serenity uses, so the kit is checked against the same libraries.
    constraints { implementation("androidx.activity:activity-ktx:1.10.1") }
}
