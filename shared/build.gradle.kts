plugins {
    kotlin("multiplatform")
}

val enableAndroidTarget = providers.gradleProperty("enableAndroidTarget").orNull == "true"

if (enableAndroidTarget) {
    apply(plugin = "com.android.library")
}

kotlin {
    jvmToolchain(21)
    jvm()
    if (enableAndroidTarget) {
        androidTarget()
    }

    sourceSets {
        commonMain.dependencies {
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

if (enableAndroidTarget) {
    extensions.configure<com.android.build.gradle.LibraryExtension> {
        namespace = "com.taxly.mobile.shared"
        compileSdk = 35
        defaultConfig {
            minSdk = 26
        }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
    }
}
