import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
//    alias(libs.plugins.kotlin.serialization)
//    alias(libs.plugins.ksp)
//    alias(libs.plugins.androidx.room3)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":app:shared"))

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    /**
     * implementation(libs.androidx.core.ktx)
     *     implementation(libs.androidx.lifecycle.runtime.ktx)
     *     implementation(libs.androidx.activity.compose)
     *     implementation(platform(libs.androidx.compose.bom))
     *     androidTestImplementation(platform(libs.androidx.compose.bom))
     *     implementation(libs.androidx.compose.ui)
     *     implementation(libs.androidx.compose.ui.graphics)
     *     implementation(libs.androidx.compose.ui.tooling.preview)
     *     implementation(libs.androidx.compose.material3)
     *     implementation(libs.androidx.compose.material.icons)
     *
     *     implementation(libs.androidx.room3.runtime)
     *     implementation(libs.androidx.sqlite.bundled)
     *     ksp(libs.androidx.room3.compiler)
     *     implementation(libs.androidx.lifecycle.viewmodel.compose)
     *
     *     implementation(libs.androidx.navigation3.runtime)
     *     implementation(libs.androidx.navigation3.ui)
     *     implementation(libs.androidx.lifecycle.viewmodel.navigation3)
     *
     *     implementation(libs.androidx.datastore.preferences)
     *
     *     implementation(libs.fsrskt)
     *
     *     implementation(libs.kotlinx.serialization.json)
     *     implementation(libs.kotlinx.schema.generator.json)
     *
     *     testImplementation(libs.junit)
     *     androidTestImplementation(libs.androidx.junit)
     *     androidTestImplementation(libs.androidx.espresso.core)
     *     androidTestImplementation(libs.androidx.compose.ui.test.junit4)
     *     debugImplementation(libs.androidx.compose.ui.tooling)
     *     debugImplementation(libs.androidx.compose.ui.test.manifest)
     */
}

android {
    namespace = "org.godolang.cards"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "org.godolang.cards"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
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
    buildFeatures {
        compose = true
    }
}
//room3 {
//    schemaDirectory("$projectDir/schemas")
//}
