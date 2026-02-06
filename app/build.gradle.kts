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
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        missingDimensionStrategy("tomtom-sdk-version", "extended")
    }

    buildFeatures {
        aidl = true
        buildConfig = true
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
    buildTypes.configureEach {
        buildConfigField("String", "TOMTOM_API_KEY", "\"$tomtomApiKey\"")
    }
}

dependencies {
    val tomtomVersion = "2.3.0-dev367.0b6f68cc"
    implementation("com.tomtom.sdk.common:core:$tomtomVersion")
    implementation("com.tomtom.sdk.maps:map-display-common:$tomtomVersion")
    implementation("com.tomtom.sdk.maps:map-display-standard:$tomtomVersion")
    implementation("com.tomtom.sdk.routing:routing-common:$tomtomVersion")
    implementation("com.tomtom.sdk.navigation:navigation:$tomtomVersion")
    implementation("com.tomtom.sdk:init:$tomtomVersion")
    implementation("com.tomtom.sdk:feature-toggle:${tomtomVersion}")
    implementation("com.tomtom.sdk.search:search:${tomtomVersion}")
    implementation("com.tomtom.sdk.search:reverse-geocoder:${tomtomVersion}")
    implementation("com.tomtom.sdk.routing:route-planner:${tomtomVersion}")
    implementation("com.tomtom.sdk.maps:map-display-style-provider-offline:${tomtomVersion}")
    implementation("com.tomtom.sdk.datamanagement:data-store:${tomtomVersion}")
    implementation("com.tomtom.sdk.maps.visualization:navigation:${tomtomVersion}")
    implementation("com.tomtom.sdk.location:provider-android:${tomtomVersion}")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}