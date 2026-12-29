plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.marcusrosado.showroom"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.marcusrosado.showroom"
        minSdk = 33
        targetSdk = 37
        versionCode = 11
        versionName = "1.8.0"
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Sideloaded only. The build machine's debug key keeps updates installable over each other.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            optIn.addAll(
                "androidx.compose.material3.ExperimentalMaterial3Api",
                "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
                "androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi",
                "androidx.compose.foundation.ExperimentalFoundationApi",
                "androidx.compose.foundation.layout.ExperimentalLayoutApi",
                "androidx.compose.animation.ExperimentalAnimationApi",
                "androidx.compose.animation.ExperimentalSharedTransitionApi",
                "androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi",
                "androidx.compose.ui.text.ExperimentalTextApi",
                "androidx.compose.ui.ExperimentalComposeUiApi",
                "kotlinx.coroutines.ExperimentalCoroutinesApi",
            )
        }
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

// The examples written out for agents. They are only compiled to see that they do.
if (providers.gradleProperty("examples").isPresent) {
    android.sourceSets.getByName("debug").kotlin.directories.add("../examples")
}
tasks.withType<Test>().configureEach {
    // SourceTest reads all of these, down to the comments.
    inputs.files(rootProject.files("examples", "app/src/main/java", "gradle/libs.versions.toml")).withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.animation)
    implementation(libs.androidx.animation.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.suite)
    implementation(libs.androidx.adaptive)
    implementation(libs.androidx.adaptive.layout)
    implementation(libs.androidx.adaptive.navigation)
    implementation(libs.androidx.graphics.shapes)
    implementation(libs.androidx.window)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.material.kolor)
    implementation(libs.coil.compose)
    implementation(libs.mlkit.face.detection)
    testImplementation(libs.junit)
}
