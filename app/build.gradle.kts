import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.blooming298k.tradio"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.blooming298k.tradio"
        minSdk = 30
        targetSdk = 37
        versionCode = 20261208
        versionName = "2.0.4"
    }

    signingConfigs {
        create("release") {
            // 发布签名：证书与口令在 gradle.properties（不入库）
            val ks = rootProject.file(providers.gradleProperty("TRADIO_STORE_FILE").getOrElse("tradio-release.jks"))
            if (ks.exists()) {
                storeFile = ks
                storePassword = providers.gradleProperty("TRADIO_STORE_PASSWORD").getOrElse("tradio2026")
                keyAlias = providers.gradleProperty("TRADIO_KEY_ALIAS").getOrElse("tradio")
                keyPassword = providers.gradleProperty("TRADIO_KEY_PASSWORD").getOrElse("tradio2026")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (rootProject.file(
                    providers.gradleProperty("TRADIO_STORE_FILE").getOrElse("tradio-release.jks")
                ).exists()) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        // 关于页的版本号直接读 BuildConfig.VERSION_NAME，避免手写字符串与 gradle 脱节
        buildConfig = true
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

// 产物命名规范：T-Radio-<versionName>-<buildType>.apk
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("T-Radio-${android.defaultConfig.versionName}-${variant.buildType}.apk")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.activity:activity-compose:1.12.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.media:media:1.7.0")
    implementation("androidx.media3:media3-exoplayer:1.9.4")
    implementation("androidx.media3:media3-exoplayer-hls:1.9.4")
    implementation("androidx.media3:media3-datasource-okhttp:1.9.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
