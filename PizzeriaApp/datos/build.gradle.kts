plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.duoc.pizzeriaapp.datos"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    api(project(":utilidades"))
    api(libs.kotlin.reflect)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")
}
