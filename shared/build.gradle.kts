plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Pengaturan Target Android
    androidLibrary {
        namespace = "com.wilafoodies.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    // Pengaturan Target iOS
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            // Library lintas-platform aja yang boleh di sini (harus ada versi iOS-nya juga)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation("io.github.g0dkar:qrcode-kotlin:4.4.1")
            implementation("com.google.zxing:core:3.5.3")
            implementation("media.kamel:kamel-image:0.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.coil.compose)

            // Library Android-only pindah ke sini
            implementation("androidx.biometric:biometric:1.1.0")
            implementation("androidx.activity:activity-compose:1.9.0")
            implementation("androidx.fragment:fragment-ktx:1.8.4")

            // Firebase Database (BOM-nya didaftarin di blok dependencies{} di bawah,
            // biar gak bentrok sama fungsi platform() versi KMP - lihat KT-58759)
            implementation("com.google.firebase:firebase-database")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

dependencies {
    // BOM Firebase didaftarin di sini (blok dependencies{} biasa di luar kotlin{}),
    // bukan di dalam androidMain.dependencies{}, buat menghindari bug KT-58759
    // (fungsi platform() versi Kotlin Multiplatform DSL ambigu/deprecated).
    "androidMainImplementation"(platform("com.google.firebase:firebase-bom:34.16.0"))
}