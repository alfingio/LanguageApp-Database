/* app/build.gradle.kts */

plugins {
    // alias didefinisikan di libs.versions.toml
    alias(libs.plugins.android.application)
    // alias(libs.plugins.kotlin.android)       // ← hapus komentar jika pakai Kotlin
}

android {
    namespace  = "com.example.languageapp"
    compileSdk = 35

    defaultConfig {
        applicationId         = "com.example.languageapp"
        minSdk                = 21
        targetSdk             = 35
        versionCode           = 1
        versionName           = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false         // non‑aktifkan ProGuard/R8 untuk release awal
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Gunakan Java 11 + desugaring agar API Java modern jalan di minSdk 21
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true      // ← penting utk getOrDefault, java.time, dsb.
    }

    // (Opsional) aktifkan ViewBinding jika ingin
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    /* ── library UI dasar ────────────────────────── */
    implementation(libs.appcompat)
    implementation(libs.material)

    /* ── CardView untuk tampilan kartu bahasa ────── */
    implementation("androidx.cardview:cardview:1.0.0")

    /* ── Desugaring JDK 8+/11 API di minSdk 21 ───── */
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    /* ── Unit‑test & UI‑test ─────────────────────── */
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
