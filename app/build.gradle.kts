plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.jasonlee.gcalculatorcurrency"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.jasonlee.gcalculatorcurrency"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    compileOnly(libs.libxposed.api)
    implementation(libs.dexkit)
}
