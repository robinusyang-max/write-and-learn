plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val releaseStoreFilePath: String? = System.getenv("WAL_SIGNING_STORE_FILE")
    ?: (findProperty("wal.signing.storeFile") as String?)
val releaseStorePassword: String? = System.getenv("WAL_SIGNING_STORE_PASSWORD")
    ?: (findProperty("wal.signing.storePassword") as String?)
val releaseKeyAlias: String? = System.getenv("WAL_SIGNING_KEY_ALIAS")
    ?: (findProperty("wal.signing.keyAlias") as String?)
val releaseKeyPassword: String? = System.getenv("WAL_SIGNING_KEY_PASSWORD")
    ?: (findProperty("wal.signing.keyPassword") as String?)

android {
    namespace = "com.writeandlearn.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.writeandlearn.app"
        // Galaxy Tab S9 FE 出厂 Android 13 (API 33)，兼容 Android 9+ (API 28)
        minSdk = 28
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"

        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        val storePath = releaseStoreFilePath
        if (!storePath.isNullOrBlank() &&
            !releaseStorePassword.isNullOrBlank() &&
            !releaseKeyAlias.isNullOrBlank() &&
            !releaseKeyPassword.isNullOrBlank() &&
            file(storePath).exists()
        ) {
            create("release") {
                storeFile = file(storePath)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    // 防止压缩 Piper-TTS (.onnx) 与词典/音素资源，供 Sherpa-ONNX 原生直接映射
    androidResources {
        noCompress += listOf("onnx", "bin", "fst", "txt")
    }

    packaging {
        jniLibs {
            // 关闭旧式压缩打包，满足 Android 15/16 的 16 KB ELF 页面对齐要求
            useLegacyPackaging = false
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // 内置官方 Sherpa-ONNX 1.13.8 Android AAR（完整内置 espeak-ng 前端，驱动 APK 内嵌 Piper-TTS 离线神经语音）
    implementation(files("libs/sherpa-onnx-1.13.8.aar"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // 本地 Room 离线数据库
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // 偏好设置持久化
    implementation(libs.androidx.datastore.preferences)

    // 协程
    implementation(libs.kotlinx.coroutines.android)

    // Google ML Kit 端侧离线手写识别（en-US 支持印刷体与连笔）
    implementation(libs.mlkit.digital.ink)

    // JSON 解析（离线词库与新概念/自定义教材导入）
    implementation(libs.gson)

    testImplementation(libs.junit)
    debugImplementation(libs.androidx.ui.tooling)
}
