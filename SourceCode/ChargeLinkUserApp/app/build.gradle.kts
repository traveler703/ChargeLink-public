import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
    id("com.google.dagger.hilt.android")
}

val keysPropertiesFile = rootProject.file("keys.properties")
val keysProperties = Properties().apply {
    if (keysPropertiesFile.exists()) {
        load(keysPropertiesFile.inputStream())
    }
}
val amapKey: String = keysProperties.getProperty("AMAP_KEY") ?: ""

// 加载签名配置
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(keystorePropertiesFile.inputStream())
    }
}

android {
    namespace = "com.example.chargelinkapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.chargelinkapp"
        minSdk = 22
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val resolvedKey = amapKey.ifBlank { "YOUR_AMAP_KEY_HERE" }
        resValue("string", "amap_key", resolvedKey)
    }

    // 签名配置
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties.getProperty("store.file") ?: "release.keystore")
            storePassword = keystoreProperties.getProperty("store.password") ?: ""
            keyAlias = keystoreProperties.getProperty("key.alias") ?: ""
            keyPassword = keystoreProperties.getProperty("key.password") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // 保持你已有的 libs.xxx 依赖引用不变
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")

    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // AMap SDK (2D Map + Location)
    implementation("com.amap.api:map2d:6.0.0")
    implementation("com.amap.api:search:9.7.0")
    implementation("com.amap.api:location:6.4.7")
    
    // Permissions
    implementation("com.google.accompanist:accompanist-permissions:0.32.0")

    // CameraX for QR scanning
    val cameraXVersion = "1.3.4"
    implementation("androidx.camera:camera-core:$cameraXVersion")
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")

    // ZXing core for QR decoding（使用 mavenCentral，避免访问 Google Maven）
    implementation("com.google.zxing:core:3.5.3")

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    kapt(libs.hilt.compiler)

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.5.0")

    // 支付宝SDK - 从Maven Central获取
    // 官方文档: https://opendocs.alipay.com/open/54/00y8kl
    api("com.alipay.sdk:alipaysdk-android:+@aar")

    // Core library desugaring for java.time APIs
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}