plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val enableAndroidTarget = providers.gradleProperty("enableAndroidTarget").orNull == "true"

if (enableAndroidTarget) {
    apply(plugin = "com.android.application")
}

kotlin {
    jvmToolchain(21)
    jvm()
    if (enableAndroidTarget) {
        androidTarget()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.components.uiToolingPreview)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
        }
        if (enableAndroidTarget) {
            androidMain.dependencies {
                implementation(compose.preview)
                implementation("androidx.activity:activity-compose:1.9.3")
            }
        }
    }
}

if (enableAndroidTarget) {
    extensions.configure<com.android.build.gradle.AppExtension> {
        namespace = "com.taxly.mobile"
        compileSdkVersion(35)

        defaultConfig {
            applicationId = "com.taxly.mobile"
            minSdk = 26
            targetSdk = 35
            versionCode = 1
            versionName = "1.0.0"
        }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
    }
}
