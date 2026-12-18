/*
 * Copyright 2019-2026 David Blanc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.serialization")
    alias(libs.plugins.kotlin.compose)
}

fun release(version: Int): Int = version

android {
    namespace = "fr.speekha.httpmocker.demo"
    compileSdk = release(37)
    compileSdkMinor = 2

    sourceSets {
        getByName("main").kotlin.directories.add("src/main/kotlin")
    }

    defaultConfig {
        applicationId = "fr.speekha.httpmocker.demo"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "android.support.test.runner.AndroidJUnitRunner"
    }

    buildToolsVersion = "36.0.0"

    flavorDimensions += "engine"

    productFlavors {
        create("okhttp") {
            dimension = "engine"
        }
        create("ktor") {
            dimension = "engine"
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
        }
        getByName("release") {
            // The demo is never published: sign with the debug key so the obfuscated APK can be installed and run.
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    buildFeatures {
        viewBinding = true
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Coroutines
    implementation(platform(libs.coroutines.bom))
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // AndroidX
    implementation(libs.bundles.androidx)

    // Lifecycle
    implementation(libs.bundles.androidx.lifecycle)

    // UniFlow
    implementation(libs.bundles.uniflow)
    testImplementation(libs.bundles.uniflow.test)

    // Jetpack Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.bundles.androidx.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Retrofit
    implementation(platform(libs.retrofit.bom))
    implementation(libs.retrofit)

    // Koin
    implementation(libs.koin.android)

    // Logging
    implementation(platform(libs.slf4j.bom))
    implementation(libs.slf4j.android)

    // OkHttp flavor
    "okhttpImplementation"(project(":mocker-okhttp"))
    "okhttpImplementation"(project(":mocker-webview"))
    "okhttpImplementation"(project(":jackson-adapter"))
    "okhttpImplementation"(libs.retrofit.jackson)

    // Ktor flavor
    "ktorImplementation"(project(":mocker-ktor"))
    "ktorImplementation"(project(":kotlinx-adapter"))
    "ktorImplementation"(platform(libs.ktor.bom))
    "ktorImplementation"(libs.ktor.client.android)
    "ktorImplementation"(libs.bundles.ktor)
    "ktorImplementation"(libs.kotlinx.serialization)

    // Testing
    testImplementation(libs.junit4)
    testImplementation(libs.mockk)
    testImplementation(libs.androidx.arch.core)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.slf4j.simple)
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}
