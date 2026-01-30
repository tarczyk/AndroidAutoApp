plugins {
    id("com.android.application") version "8.2.0"
    id("org.jetbrains.kotlin.android") version "1.9.20"
}

android {
    namespace = "com.example.androidautoapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.androidautoapp"
        minSdk = 28  // Android Auto wymaga min 28+
        targetSdk = 35
        versionCode = 3  // Zwiększ ten numer przy każdym buildzie (3, 4, 5, ...)
        versionName = "1.0"  // Zmień na 1.1, 1.2, 2.0 gdy chcesz nową wersję
    }

    buildTypes {
        debug {
            // Brak suffixa - czysta wersja
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // Uproszczona nazwa pliku APK: AndroidAutoApp-v1.0-b3.apk
    applicationVariants.all {
        val variant = this
        variant.outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            val versionName = variant.versionName
            val versionCode = variant.versionCode
            output.outputFileName = "AndroidAutoApp-v${versionName}-b${versionCode}.apk"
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
    // Android Auto Car App Library
    implementation("androidx.car.app:app:1.7.0-beta02")
    
    // Google Play Services Location
    implementation("com.google.android.gms:play-services-location:21.3.0")
    
    // OkHttp dla HTTP requests do otwierania bramy
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    
    // AndroidX Core
    implementation("androidx.core:core-ktx:1.13.1")
    
    // AppCompat
    implementation("androidx.appcompat:appcompat:1.7.0")
    
    // Material Design
    implementation("com.google.android.material:material:1.11.0")
    
    // Constraint Layout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
}
