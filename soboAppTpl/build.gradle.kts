import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
    id("build-sobo-resources")
}

soboStringResourcesConfig {
    resourcesDir.set("src/commonMain/composeResources")
    outputDir.set(layout.buildDirectory.dir("generated/source/kmp/main/kotlin/com/krzysobo/soboapptpl/generated").get().asFile.path)
    resourcesOutputPackage.set("com.krzysobo.soboapptpl.generated")
}

group = "com.krzysobo"
version = "1.0.1"

kotlin {
    // AGP 9: Android target provided by com.android.kotlin.multiplatform.library
    android {
        namespace = "com.krzysobo.soboapptpl"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        // needed for Compose Multiplatform resources (composeResources) and Android res/
        androidResources {
            enable = true
        }
        // JVM tests of the Android code (Robolectric) - src/androidHostTest
        withHostTest {
            isIncludeAndroidResources = true   // Robolectric: Android resources, manifest, assets
        }
    }

    jvm("desktop")

    sourceSets {
        // ===== tests =====
        getByName("commonTest") {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        getByName("desktopTest") {
            dependencies {
                implementation(libs.kotlin.test.junit)
                implementation(libs.compose.ui.test)   // Compose UI tests on the JVM (no device needed)
            }
        }
        getByName("androidHostTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.kotlin.test.junit)
                implementation(libs.robolectric)
                implementation(libs.androidx.test.core)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        // ===== /tests =====

        getByName("commonMain") {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.components.ui.tooling.preview)
                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.androidx.lifecycle.runtime.compose)
                implementation(libs.compose.material.icons.extended)  // icons for desktop/others
                implementation(libs.multiplatform.settings)
                kotlin.srcDir(layout.buildDirectory.dir("generated/source/kmp/main/kotlin"))
            }
        }
        getByName("androidMain") {
            dependencies {
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.androidx.activity.compose)
            }
        }
        getByName("desktopMain") {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.compose.material.icons.extended)  // icons for desktop/others
            }
        }
    }
}
