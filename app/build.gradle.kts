plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.easit.special"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.easit.special"
        minSdk = 31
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            all {
                // Lets tests read bundles/ to check the app and its bundles agree.
                it.systemProperty("special.repoRoot", rootDir.absolutePath)
                // The token tests read bundles/, so a bundle edit must rerun them.
                it.inputs.dir(rootProject.file("bundles")).withPropertyName("bundles").withPathSensitivity(PathSensitivity.RELATIVE)
            }
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
// Package current bundle sources with every APK; no server or account is required.
abstract class GenerateBundleAssets : Exec() {
    @get:OutputDirectory
    abstract val assetDirectory: DirectoryProperty
}
val generateBundleAssets = tasks.register<GenerateBundleAssets>("generateBundleAssets") {
    inputs.dir(rootProject.file("bundles"))
    inputs.dir(rootProject.file("tools/bundle-build"))
    inputs.dir("src/main/java")
    assetDirectory.set(layout.buildDirectory.dir("generated/bundleAssets"))
    commandLine("python3", rootProject.file("tools/bundle-build/android_assets.py"), assetDirectory.get().asFile)
}
androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(generateBundleAssets, GenerateBundleAssets::assetDirectory)
}
