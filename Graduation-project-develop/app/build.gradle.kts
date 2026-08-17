import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.stability.analyzer)
    alias(libs.plugins.google.crashlytics)
    alias(libs.plugins.google.firebase.perf)
    alias(libs.plugins.ksp)
    id("kotlin-parcelize")
}

android {
    namespace = "com.example.translatorappproject"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.translatorappproject"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "PROJECT_NAME", "\"Language Translator\"")

        val roundTest = 4
        val formattedDate = SimpleDateFormat("MM.dd.yyyy", Locale.getDefault()).format(Date())
        base.archivesName.set("LANGUAGE_TRANSLATOR_v${versionName}(${versionCode})_${formattedDate}_r${roundTest}")
    }

    signingConfigs {
        create("release") {
            storeFile = file("key/release.jks")
            storePassword = "trustedapp@123"
            keyAlias = "release"
            keyPassword = "trustedapp@123"
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            optIn.add("kotlin.RequiresOptIn")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = true
        dataBinding = true
    }

    flavorDimensions += "default"
    productFlavors {
        create("appDev") {
            dimension = "default"
            buildConfigField("boolean", "IS_DEV", "true")
            // Splash native ad unit IDs (test)
            buildConfigField("String", "show_spl_native_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_spl_native", "\"ca-app-pub-3940256099942544/2247696110\"")
            // Splash interstitial ad unit IDs (test)
            buildConfigField("String", "show_spl_inter_high", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "show_spl_inter", "\"ca-app-pub-3940256099942544/1033173712\"")
            // Banner ad unit IDs (test)
            buildConfigField("String", "show_home_banner_high", "\"ca-app-pub-3940256099942544/6300978111\"")
            buildConfigField("String", "show_home_banner", "\"ca-app-pub-3940256099942544/6300978111\"")
            // Reward ad unit IDs (test)
            buildConfigField("String", "show_home_reward_high", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("String", "show_home_reward", "\"ca-app-pub-3940256099942544/5224354917\"")
            // Onboarding native ad unit IDs (test)
            buildConfigField("String", "show_ob_native_small_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_small", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_full_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_full", "\"ca-app-pub-3940256099942544/2247696110\"")
        }
        create("appProd") {
            dimension = "default"
            buildConfigField("boolean", "IS_DEV", "false")

            buildConfigField("String", "show_spl_native_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_spl_native", "\"ca-app-pub-3940256099942544/2247696110\"")

            buildConfigField("String", "show_spl_inter_high", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "show_spl_inter", "\"ca-app-pub-3940256099942544/1033173712\"")

            buildConfigField("String", "show_home_banner_high", "\"ca-app-pub-3940256099942544/6300978111\"")
            buildConfigField("String", "show_home_banner", "\"ca-app-pub-3940256099942544/6300978111\"")

            buildConfigField("String", "show_home_reward_high", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("String", "show_home_reward", "\"ca-app-pub-3940256099942544/5224354917\"")

            buildConfigField("String", "show_ob_native_small_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_small", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_full_high", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "show_ob_native_full", "\"ca-app-pub-3940256099942544/2247696110\"")
        }
    }
}

configurations.all {
    // Resolve protobuf duplicate class conflict between protobuf-javalite and protolite-well-known-types
    exclude(group = "com.google.firebase", module = "protolite-well-known-types")
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.runtime.annotation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation(libs.androidx.ui.tooling)

    // Navigation 3
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.viewmodel.nav3)

    // Ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.logging)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.ktor)
    implementation(libs.coil.gif)
    implementation(libs.coil.svg)

    //Media3
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.media3.common)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Kotlin
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Paging 3
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.perf)

    // WorkManager
    implementation(libs.work.runtime.ktx)

    // Lottie
    implementation(libs.lottie.compose)

    // Local data
    implementation(libs.data.store)

    // Cloudy (Modifier.blur not support for android 12-, so this lib is the best solution)
    implementation(libs.compose.cloudy)

    // Room (translator history/favorites)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // ML Kit (text recognition + language identification + translate)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.text.recognition.chinese)
    implementation(libs.mlkit.text.recognition.japanese)
    implementation(libs.mlkit.text.recognition.korean)
    implementation(libs.mlkit.text.recognition.devanagari)
    implementation(libs.mlkit.language.id)
    implementation(libs.mlkit.translate)

    // CameraX (camera OCR translation)
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.camerax.extensions)

    // Google Mobile Ads (AdMob)
    implementation(libs.play.services.ads)

    // Responsive scalable units (used by restored native-ad layouts)
    implementation(libs.sdp.android)
    implementation(libs.ssp.android)

    // View-based primitives used by restored native-ad layouts (ConstraintLayout + CardView + Material + Shimmer)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.cardview)
    implementation(libs.google.material)
    implementation(libs.facebook.shimmer)
}
