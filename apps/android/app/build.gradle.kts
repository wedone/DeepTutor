import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// 版本号唯一来源：apps/android/version.properties。与 DeepTutor 版本解耦，
// 只有客户端自身变化时才递增，不再跟随 deeptutor/__version__.py。
val androidVersionProps = Properties().apply {
    val file = rootProject.file("version.properties")
    require(file.exists()) { "找不到 ${file.path}" }
    file.inputStream().use { load(it) }
}
val androidVersionName: String = (androidVersionProps.getProperty("versionName") ?: "")
    .trim()
    .ifEmpty { error("version.properties 缺少 versionName") }
val androidVersionCode: Int = (androidVersionProps.getProperty("versionCode") ?: "")
    .trim()
    .toIntOrNull()
    ?: error("version.properties 缺少有效的 versionCode")

android {
    namespace = "dev.raaa.deeptutor"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.raaa.deeptutor"
        minSdk = 26
        targetSdk = 35
        versionCode = androidVersionCode
        versionName = androidVersionName
        // CI 注入默认地址；本地构建默认为空，强制首次启动手动输入
        buildConfigField(
            "String",
            "DEFAULT_SERVER_URL",
            "\"${project.findProperty("deeptutorDefaultServerUrl") ?: ""}\""
        )
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            val storePath = System.getenv("ANDROID_KEYSTORE_PATH")
            if (!storePath.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (!System.getenv("ANDROID_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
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
}

dependencies {
    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.webkit)
    implementation(libs.swiperefresh)
    implementation(libs.splashscreen)
    implementation(libs.activity)
    implementation(libs.lifecycle.runtime)
    testImplementation(libs.junit)
}
