import org.gradle.kotlin.dsl.main

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val tomtomApiKey: String by project

android {
    namespace = "com.tomtom.surfacedemo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tomtom.surfacedemo"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        aidl = true
    }

    sourceSets {
        getByName("main").aidl.srcDirs("src/main/aidl")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
    }
    buildTypes.configureEach {
        buildConfigField("String", "TOMTOM_API_KEY", "\"$tomtomApiKey\"")
    }
}

dependencies {
    val tomtomVersion = "1.25.11"
    implementation("com.tomtom.sdk.maps:map-display:$tomtomVersion")
    implementation("com.tomtom.sdk.location:provider-android:$tomtomVersion")
    implementation("com.tomtom.sdk.location:provider-simulation:$tomtomVersion")
    implementation("com.tomtom.sdk.location:provider-map-matched:$tomtomVersion")
    implementation("com.tomtom.sdk.search:search-online:$tomtomVersion")
    implementation("com.tomtom.sdk.routing:route-planner-online:$tomtomVersion")
    implementation("com.tomtom.sdk.navigation:navigation-online:$tomtomVersion")
    implementation("com.tomtom.sdk.navigation:route-replanner-online:$tomtomVersion")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}