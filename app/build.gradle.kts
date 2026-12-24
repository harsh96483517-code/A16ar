plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.example.a16ar"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.a16ar"
        minSdk = 24; targetSdk = 36; versionCode = 1; versionName = "0.1"
        ndk { abiFilters += "arm64-v8a" }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.google.ar:core:1.58.0")
    implementation("org.opencv:opencv:4.11.0")
}
