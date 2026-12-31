import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
android {
    namespace = "com.evo.egram"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.evo.egram"
        minSdk = 26
        targetSdk = 35
        versionCode = 13
        versionName = "1.3.0"
        buildConfigField("int", "API_ID", local.getProperty("api_id", "0").trim())
        buildConfigField("String", "API_HASH", "\"\${local.getProperty("api_hash", "").trim()}\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("com.google.zxing:core:3.5.3")
}
