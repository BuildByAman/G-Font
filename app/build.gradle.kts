import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "app.gfont.andriod"
    compileSdk = 36

    // Load local configuration from local.properties
    val localProps = Properties()
    val localPropsFile = rootProject.file("local.properties")
    if (localPropsFile.exists()) {
        localProps.load(localPropsFile.inputStream())
    }

    defaultConfig {
        applicationId = "app.gfont.andriod"
        minSdk = 24
        targetSdk = 36
        versionCode = 8
        versionName = "1.0.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "GOOGLE_FONTS_API_KEY",
            "\"${localProps.getProperty("GOOGLE_FONTS_API_KEY", "AIzaSyCU72sVYQvAmNfRlR0UrFEDy2198cnasnw")}\""
        )
        buildConfigField(
            "String",
            "UNITY_GAME_ID",
            "\"${localProps.getProperty("UNITY_GAME_ID", "800432785")}\""
        )
        buildConfigField(
            "String",
            "REVENUECAT_GOOGLE_API_KEY",
            "\"${localProps.getProperty("REVENUECAT_GOOGLE_API_KEY", "goog_ydBPNgQFQYEgjSHToKcCUpsLrAp")}\""
        )
        buildConfigField(
            "String",
            "REVENUECAT_ENTITLEMENT_ID",
            "\"${localProps.getProperty("REVENUECAT_ENTITLEMENT_ID", "pro")}\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField(
                "Boolean",
                "UNITY_ADS_TEST_MODE",
                localProps.getProperty("UNITY_ADS_TEST_MODE_RELEASE", localProps.getProperty("UNITY_ADS_TEST_MODE", "false"))
            )
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            buildConfigField(
                "Boolean",
                "UNITY_ADS_TEST_MODE",
                localProps.getProperty("UNITY_ADS_TEST_MODE_DEBUG", localProps.getProperty("UNITY_ADS_TEST_MODE", "true"))
            )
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.text.google.fonts)

    // Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Network & Serialization
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Lottie
    implementation(libs.lottie.compose)

    // Google Play — In-App Review, In-App Update & Play Store Billing
    implementation(libs.play.review)
    implementation(libs.play.review.ktx)
    implementation(libs.play.update)
    implementation(libs.play.update.ktx)
    implementation(libs.play.billing)

    // WorkManager — background downloads
    implementation(libs.androidx.work.runtime.ktx)

    // Unity Ads SDK (Pure standalone monetization)
    implementation(libs.unity.ads)

    // RevenueCat In-App Purchases & Inbuilt Paywall UI
    implementation(libs.revenuecat.purchases)
    implementation(libs.revenuecat.purchases.ui)

    debugImplementation(libs.androidx.ui.tooling)
}

tasks.register("prepareKotlinBuildScriptModel") {}

