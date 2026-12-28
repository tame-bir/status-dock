plugins {
    id("com.android.application")
}

android {
    namespace = "et.tame.statusdock"
    compileSdk = 35

    defaultConfig {
        applicationId = "et.tame.statusdock"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-m14"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
    testImplementation("junit:junit:4.13.2")
}
