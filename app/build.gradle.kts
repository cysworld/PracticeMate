plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseSigningVariables = mapOf(
    "storeFile" to providers.environmentVariable("PRACTICEMATE_KEYSTORE_PATH"),
    "storePassword" to providers.environmentVariable("PRACTICEMATE_KEYSTORE_PASSWORD"),
    "keyAlias" to providers.environmentVariable("PRACTICEMATE_KEY_ALIAS"),
    "keyPassword" to providers.environmentVariable("PRACTICEMATE_KEY_PASSWORD"),
)
val releaseSigningReady = releaseSigningVariables.values.all {
    !it.orNull.isNullOrBlank()
}

gradle.taskGraph.whenReady {
    val releaseTaskRequested = allTasks.any {
        it.path.contains("Release", ignoreCase = true)
    }
    if (releaseTaskRequested && !releaseSigningReady) {
        throw GradleException(
            "Release signing is not configured. See docs/RELEASING.md for the required environment variables.",
        )
    }
}

android {
    namespace = "com.practicemate.app"
    compileSdk = 36

    val releaseSigningConfig = if (releaseSigningReady) {
        signingConfigs.create("release") {
            storeFile = file(releaseSigningVariables.getValue("storeFile").get())
            storePassword = releaseSigningVariables.getValue("storePassword").get()
            keyAlias = releaseSigningVariables.getValue("keyAlias").get()
            keyPassword = releaseSigningVariables.getValue("keyPassword").get()
        }
    } else {
        null
    }

    defaultConfig {
        applicationId = "com.practicemate.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = releaseSigningConfig
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

tasks.register("printVersionName") {
    group = "help"
    description = "Prints the Android application version name."
    doLast {
        println(android.defaultConfig.versionName)
    }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.12.4")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")

    implementation(platform("androidx.compose:compose-bom:2026.06.00"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
}
