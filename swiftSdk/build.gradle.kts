plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

version = "1.0.0"

android {
    namespace = "com.fynd.swiftSdk"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

    implementation("com.github.mik3y:usb-serial-for-android:3.9.0")
    implementation("com.github.nero002:ESCPOS-ThermalPrinter:3.4.0")
}