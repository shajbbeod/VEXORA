plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vexora.editor"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vexora.editor"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1-projects"
    }

    buildFeatures {
        viewBinding = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
