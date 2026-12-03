plugins {
    id("com.android.application")
}

android {
    namespace = "com.pocketkindle"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pocketkindle"
        minSdk = 16
        targetSdk = 19
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
