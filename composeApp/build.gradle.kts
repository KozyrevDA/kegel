import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.firebaseCrashlytics)
    alias(libs.plugins.kotlinCocoapods)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    cocoapods {
        version = "1.15.2"
        summary = "CocoaPods library"
        homepage = "https://github.com/JetBrains/kotlin"
        ios.deploymentTarget = "15.0"

        pod("FirebaseCore") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseCoreExtension") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseCoreInternal") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseInstallations") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseAnalytics") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseCrashlytics") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseMessaging") {
            version = "11.3.0"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
    }

    sourceSets {
        androidUnitTest.dependencies {
            implementation("junit:junit:4.13.2")
        }

        androidMain.dependencies {
            implementation("io.appmetrica.analytics:analytics:8.6.0")
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.accompanist.systemuicontroller)
            implementation(libs.androidx.work.runtime.ktx)

            implementation(libs.koin.android)

            implementation(libs.sqldelight.android.driver)

            //RuStore BOM: единая версия всех RuStore SDK
            implementation(project.dependencies.platform(libs.rustore.bom))

            //RuStore Pay SDK (замена billingclient, отключаемого 01.08.2026)
            implementation(libs.rustore.pay.android)

            //RuStore Review
            implementation(libs.rustore.review.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)

            //Navigation
            api(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)

            //DI
            implementation(libs.bundles.koin)

            implementation(libs.sqldelight.coroutines.extensions)
            implementation(libs.okio)
            implementation(project(":moko-permissions"))
            implementation(project(":moko-permissions-compose"))

            //Lottie compose multi
            implementation(libs.compottie)

            //Datetime
            implementation(libs.kotlinx.datetime)

            //Crashlytics
            implementation(libs.crashlytics)
        }
        iosMain.dependencies {
            implementation(libs.stately.common)
            implementation(libs.sqldelight.native.driver)
        }
    }

    sqldelight {
        databases {
            create("AppDatabase") {
                packageName.set("com.kegel.men.exercises")
            }
        }
    }
}

android {
    namespace = "com.kegel.men.exercises"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.kegel.men.exercises"
        val key = providers.gradleProperty("KEGEL_APPMETRICA_KEY")
            .orElse(providers.environmentVariable("KEGEL_APPMETRICA_KEY"))
            .orNull ?: Properties().apply {
                val local = rootProject.file("local.properties")
                if (local.isFile) local.inputStream().use { load(it) }
            }.getProperty("KEGEL_APPMETRICA_KEY", "")
        require(key.isEmpty() || key.matches(Regex("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}"))) {
            "Invalid KEGEL_APPMETRICA_KEY"
        }
        buildConfigField("String", "KEGEL_APPMETRICA_KEY", "\"$key\"")
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        buildConfigField("boolean", "ATTRIBUTION_TEST", "false")
        versionCode = 1
        versionName = "0.0.2"
    }
    buildFeatures {
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("debug") {
            buildConfigField("boolean", "ATTRIBUTION_TEST",
                providers.gradleProperty("kegelAttributionTest").orNull.equals("true", ignoreCase = true).toString())
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    dependencies {
        //Firebase
        implementation(platform("com.google.firebase:firebase-bom:32.8.0"))
        implementation("com.google.firebase:firebase-analytics")
        implementation("com.google.firebase:firebase-crashlytics")
        implementation("com.google.firebase:firebase-config")
        implementation("com.google.firebase:firebase-messaging")
        implementation("com.google.android.gms:play-services-base:18.3.0")
        debugImplementation(compose.uiTooling)
    }
}