import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Values can be overridden from CI: -Ptm.versionCode=123 -Ptm.applicationId=...
val tmApplicationId = providers.gradleProperty("tm.applicationId").getOrElse("org3.sport.timemarker.v1")
val tmVersionCode = providers.gradleProperty("tm.versionCode").getOrElse("100").toInt()
val tmVersionName = providers.gradleProperty("tm.versionName").getOrElse("2.0.0")

// Release signing comes from environment variables (see README / .github/workflows/android.yml).
val keystoreFile = providers.environmentVariable("TM_KEYSTORE_FILE").orNull
val hasReleaseSigning = keystoreFile != null && file(keystoreFile).exists()

fun utcNow(pattern: String): String =
    SimpleDateFormat(pattern).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date())

android {
    namespace = "org3.sport.timemarker.v1"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = tmApplicationId
        minSdk = 24
        targetSdk = 36
        versionCode = tmVersionCode
        versionName = tmVersionName

        buildConfigField("String", "BUILD_DATE_UTC", "\"${utcNow("yyyy-MM-dd")}\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystoreFile!!)
                storePassword = providers.environmentVariable("TM_KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("TM_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("TM_KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(files("libs/clock-1.2.1.jar"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
}
