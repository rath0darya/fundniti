plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.pranika"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pranika"
        minSdk = 26
        targetSdk = 35
        versionCode = 47
        versionName = "1.14.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    val releaseStorePath = System.getenv("PRANIKA_KEYSTORE_PATH")
        ?: error("PRANIKA_KEYSTORE_PATH is required for release builds")
    val releaseStorePassword = System.getenv("PRANIKA_KEYSTORE_PASSWORD")
        ?: error("PRANIKA_KEYSTORE_PASSWORD is required for release builds")
    val releaseKeyAlias = System.getenv("PRANIKA_KEY_ALIAS")
        ?: error("PRANIKA_KEY_ALIAS is required for release builds")
    val releaseKeyPassword = System.getenv("PRANIKA_KEY_PASSWORD")
        ?: error("PRANIKA_KEY_PASSWORD is required for release builds")
    require(releaseStorePassword.isNotBlank() && releaseKeyAlias.isNotBlank() &&
        releaseKeyPassword.isNotBlank() && file(releaseStorePath).isFile) {
        "A complete permanent Pranika release signing configuration is required"
    }

    signingConfigs {
        create("release") {
            storeFile = file(releaseStorePath)
            storePassword = releaseStorePassword
            keyAlias = releaseKeyAlias
            keyPassword = releaseKeyPassword
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            // Legitimate release optimization: remove unused code/resources and improve runtime efficiency.
            // This does not bypass Android or Google Play security checks.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    // On-device translation; language models download over any available internet connection and then run locally.
    implementation("com.google.mlkit:translate:17.0.3")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
