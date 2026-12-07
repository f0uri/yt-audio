plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.youssef.naghma"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.youssef.naghma"
        minSdk = 26
        targetSdk = 35
        versionCode = 12
        versionName = "1.0.11"
        resConfigs("ar", "en")
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("NAGHMA_KEYSTORE_PATH") ?: "naghma-release.keystore")
            storePassword = System.getenv("NAGHMA_STORE_PASSWORD")
            keyAlias = System.getenv("NAGHMA_KEY_ALIAS")
            keyPassword = System.getenv("NAGHMA_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    implementation("io.coil-kt.coil3:coil-compose:3.2.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.2.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation("com.github.teamnewpipe:NewPipeExtractor:v0.27.0")

    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs_nio:2.0.4")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
