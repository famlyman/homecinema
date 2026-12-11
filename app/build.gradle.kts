plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.clay.homecinema"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.clay.homecinema"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        // API credentials - override in local.properties or CI
        buildConfigField("String", "TRAKT_CLIENT_ID", "\"YOUR_TRAKT_CLIENT_ID\"")
        buildConfigField("String", "TRAKT_CLIENT_SECRET", "\"YOUR_TRAKT_CLIENT_SECRET\"")
        buildConfigField("String", "SIMKL_CLIENT_ID", "\"YOUR_SIMKL_CLIENT_ID\"")
        buildConfigField("String", "SIMKL_CLIENT_SECRET", "\"YOUR_SIMKL_CLIENT_SECRET\"")
        buildConfigField("String", "TMDB_API_KEY", "\"YOUR_TMDB_API_KEY\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig signingConfigs.debug
        }
        debug {
            isDebuggable = true
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
        freeCompilerArgs += listOf("-Xopt-in=kotlin.RequiresOptIn")
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packagingOptions {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,NOTICE}/*"
        }
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)

    // Core AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // Compose for TV
    implementation(libs.androidx.tv.foundation)
    implementation(libs.androidx.tv.material3)

    // Compose UI (BOM manages versions)
    implementation(composeBom, libs.androidx.compose.ui)
    implementation(composeBom, libs.androidx.compose.ui.graphics)
    implementation(composeBom, libs.androidx.compose.material3)
    implementation(composeBom, libs.androidx.compose.material.icons.extended)
    implementation(composeBom, libs.androidx.compose.runtime)

    // Image loading
    implementation(libs.coil.compose)

    // Networking & JSON
    implementation(libs.okhttp)
    implementation(libs.moshi)
    implementation(libs.moshi.adapters)

    // Data persistence
    implementation(libs.datastore.preferences)

    // Background work
    implementation(libs.work.runtime.ktx)

    // Coroutines & Time
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(composeBom, libs.compose.ui.test)
    debugImplementation(composeBom, libs.compose.ui.test.manifest)
}