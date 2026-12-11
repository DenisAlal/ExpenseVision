plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.denalal.expensevision.core.model"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
dependencies {
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}
