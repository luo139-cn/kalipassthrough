plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.kalipassthrough"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.kalipassthrough"
        minSdk = 26
        targetSdk = 28
        versionCode = 2
        versionName = "0.2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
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
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")

    // Shizuku API —— 降到 12.x 以获得 Android 8 (API 26) 兼容
    implementation("dev.rikka.shizuku:api:12.1.0")
    implementation("dev.rikka.shizuku:provider:12.1.0")

    // HTTP 服务（用 NanoHTTPD 轻量实现 API）
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}
