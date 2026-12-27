// The M3 Design System, compiled from its Git submodule with this project's toolchain.
// The submodule is pinned to a tag; its own build script is not used.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

val designSystem = "../M3DesignSystem/m3-design-system"

kotlin {
    jvmToolchain(libs.versions.jvm.toolchain.get().toInt())

    // Kotlin does not pick up the directory added to the Java source set.
    sourceSets.getByName("main").kotlin.srcDir("$designSystem/src/main/java")
}

android {
    namespace = "com.m3.designsystem"
    compileSdk = libs.versions.compile.sdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.min.sdk.get().toInt()
        consumerProguardFiles("$designSystem/consumer-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("$designSystem/src/main/AndroidManifest.xml")
            java.srcDir("$designSystem/src/main/java")
            res.srcDir("$designSystem/src/main/res")
        }
    }

    lint {
        // Third-party code: lint is not ours to fix.
        abortOnError = false
    }
}

dependencies {
    api(platform(libs.compose.bom))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
}
