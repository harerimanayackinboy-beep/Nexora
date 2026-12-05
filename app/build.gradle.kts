
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val nexoraKeyPath = System.getenv("NEXORA_KEYSTORE_PATH")
val nexoraStorePassword = System.getenv("NEXORA_STORE_PASSWORD")
val nexoraKeyAlias = System.getenv("NEXORA_KEY_ALIAS")
val nexoraKeyPassword = System.getenv("NEXORA_KEY_PASSWORD")

val hasNexoraSigning = listOf(
    nexoraKeyPath,
    nexoraStorePassword,
    nexoraKeyAlias,
    nexoraKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.nexora.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexora.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }

    signingConfigs {
        if (hasNexoraSigning) {
            create("nexora") {
                storeFile = file(nexoraKeyPath!!)
                storePassword = nexoraStorePassword
                keyAlias = nexoraKeyAlias
                keyPassword = nexoraKeyPassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (hasNexoraSigning) {
                signingConfig = signingConfigs.getByName("nexora")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
