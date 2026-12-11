import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// The version lives in the root gradle.properties so the release workflow can
// read the exact same numbers when it writes public/app/android/update.json.
val appProps = Properties().apply {
    val f = rootProject.file("gradle.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "ma.beestor.admin"
    compileSdk = 35

    defaultConfig {
        applicationId = "ma.beestor.admin"
        minSdk = 26
        targetSdk = 35
        versionCode = (appProps.getProperty("APP_VERSION_CODE") ?: "1").trim().toInt()
        versionName = (appProps.getProperty("APP_VERSION_NAME") ?: "1.0.0").trim()
        vectorDrawables { useSupportLibrary = true }
    }

    // Release signing is driven by environment variables so the CI workflow can
    // sign the self-updating APK without committing any keystore. When the vars
    // are absent (e.g. a local debug build) the release APK is simply unsigned.
    val ksPath = System.getenv("BEESTOR_KEYSTORE")
    signingConfigs {
        if (!ksPath.isNullOrBlank()) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("BEESTOR_STORE_PASSWORD")
                keyAlias = System.getenv("BEESTOR_KEY_ALIAS")
                keyPassword = System.getenv("BEESTOR_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (!ksPath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.firebase.bom))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
