import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization) // routes de navigation typées (@Serializable)
    alias(libs.plugins.ksp)                  // génère le code de Room
}

android {
    namespace = "ca.uqac.campuspause"
    compileSdk = 36

    defaultConfig {
        applicationId = "ca.uqac.campuspause"
        minSdk = 26 // Android 8.0 : nécessaire pour LocalTime (horaires)
        targetSdk = 36
        versionCode = 1
        versionName = "0.1-alpha"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    // Jetpack Compose (interface)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // MVVM : ViewModel, StateFlow observé par Compose, navigation
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.core)

    // Room (base de données locale)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Contexte mobile : carte OpenStreetMap et position GPS
    implementation(libs.osmdroid)
    implementation(libs.play.services.location)

    // Tests unitaires
    testImplementation(libs.junit)
}
