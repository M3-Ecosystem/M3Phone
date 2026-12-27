// The M3 Design System, compiled from its Git submodule with this project's toolchain.
// The submodule is pinned to a tag; its own build script is not used.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

val designSystem = "../M3DesignSystem/m3-design-system"

// The built-in Kotlin of this Android Gradle Plugin only compiles the module's own source
// directories, so the design system is copied there (ignored by Git) before each build.
val syncDesignSystem by tasks.registering(Sync::class) {
    from("$designSystem/src/main")
    into("src/main")
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(syncDesignSystem)
}

kotlin {
    jvmToolchain(libs.versions.jvm.toolchain.get().toInt())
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

    lint {
        // Third-party code: lint is not ours to fix.
        abortOnError = false
    }
}

dependencies {
    api(platform(libs.compose.bom))
    // The design system relies on Material 3 APIs (expressive motion) that stable releases keep
    // internal. Gradle takes the highest version of each library, so Material 3 comes from here.
    api(platform("androidx.compose:compose-bom-alpha:2025.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
}
