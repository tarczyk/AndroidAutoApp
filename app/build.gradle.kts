plugins {
    id("com.android.application") version "8.2.0"
    id("org.jetbrains.kotlin.android") version "1.9.20"
}

android {
    namespace = "com.example.androidautoapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.androidautoapp"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            // Dodaj timestamp do nazwy wersji dla debug buildów (tylko do wyświetlania)
            versionNameSuffix = "-${System.currentTimeMillis()}"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // Dodaj wersję i timestamp do nazwy pliku APK
    applicationVariants.all {
        val variant = this
        variant.outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            val baseVersionName = variant.versionName.replace("-\\d+$".toRegex(), "") // Usuń suffix timestamp
            val versionCode = variant.versionCode
            val buildType = variant.buildType.name
            val timestamp = System.currentTimeMillis()
            output.outputFileName = "AndroidAutoApp-v${baseVersionName}-b${versionCode}-${buildType}-${timestamp}.apk"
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
    implementation("androidx.car.app:app:1.4.0")
    
    // AndroidX Core
    implementation("androidx.core:core-ktx:1.12.0")
    
    // AppCompat
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    // Material Design
    implementation("com.google.android.material:material:1.11.0")
    
    // Constraint Layout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
}
