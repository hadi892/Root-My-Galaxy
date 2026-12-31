plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    dependencies {
        implementation("androidx.activity:activity-ktx:1.13.0")
    }
}

android {
    namespace = "dev.hadi892.gta9pdiagnostic"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.hadi892.gta9pdiagnostic"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }
}
