import org.gradle.kotlin.dsl.support.kotlinCompilerOptions
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}


android {
    namespace = "com.example.splitcreditcardbill"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.splitcreditcardbill"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


    }


    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        dataBinding = true
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    implementation(libs.tableview)
    implementation(libs.lombok)
    annotationProcessor(libs.lombok)
    implementation(libs.itext.core.android)
    implementation(libs.commons.collections4)
    implementation(libs.commons.lang3)
    implementation(libs.bouncy.castle.adapter.android)
}

