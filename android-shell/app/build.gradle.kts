plugins { id("com.android.application") }

android {
    namespace = "com.istanbul.yediray.maps"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.istanbul.yediray.maps"
        minSdk = 24
        targetSdk = 35
        versionCode = 71435
        versionName = "7.14.35"
    }
    signingConfigs {
        create("release") {
            storeFile = file("../yediray-shell-release.keystore")
            storePassword = System.getenv("YR_STORE_PASSWORD") ?: ""
            keyAlias = "yediray"
            keyPassword = System.getenv("YR_STORE_PASSWORD") ?: ""
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
