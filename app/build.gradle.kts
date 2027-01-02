plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.codingmama.draftworkspace"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }



    defaultConfig {
        applicationId = "com.codingmama.draftworkspace"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

val roomVersion = "2.7.1"
val media3Version = "1.11.1"
val inkVersion = "1.1.0-alpha12"
val pdfVersion = "1.0.0-beta01"
val coilVersion = "3.4.0"
val lifecycleVersion = "2.9.0"

dependencies {
    // Core AndroidX & Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation("androidx.compose.material:material-icons-extended")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVersion")
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.places)

    // Coroutines & SAF Storage
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.documentfile:documentfile:1.1.0")

    // Room Database + KSP
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    debugImplementation(libs.androidx.ui.tooling)
    ksp("androidx.room:room-compiler:$roomVersion")

    // Audio Playback & MP4 Video Export (Media3 + Transformer)
    implementation("androidx.media3:media3-exoplayer:$media3Version")
    implementation("androidx.media3:media3-ui:$media3Version")
    implementation("androidx.media3:media3-transformer:$media3Version")
    implementation("androidx.media3:media3-effect:$media3Version")
    implementation("androidx.media3:media3-common:$media3Version")

    // Interactive Audio Waveform (Scrub & Seek Playback)
    //implementation("com.github.lincollincol:compose-audiowaveform:1.1.2")
    //implementation("com.github.lincollincol:Amplituda:v2.3.1")

    // Image Loading & Storyboard Frames (Coil 3)
    implementation("io.coil-kt.coil3:coil-compose:$coilVersion")

    // Jetpack Ink (Low-Latency Touch/Stylus Handwriting) + ML Kit Handwriting Recognition
    implementation("androidx.ink:ink-authoring-compose:$inkVersion")
    implementation("androidx.ink:ink-brush:$inkVersion")
    implementation("androidx.ink:ink-strokes:$inkVersion")
    implementation("androidx.ink:ink-rendering:$inkVersion")
    implementation("com.google.mlkit:digital-ink-recognition:19.0.0")

    // PDF Viewing (Jetpack PDF) & Offline PDF Text Extraction (PdfBox-Android)
    // implementation("androidx.pdf:pdf-compose:$pdfVersion")
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    // WebView Asset Loader & Monaco Editor WebJar
    //implementation("androidx.webkit:webkit:1.17.0")
    //implementation("org.webjars.npm:monaco-editor:0.56.0")

    // Rich Text / Markdown / HTML Script Editor
    //implementation(libs.richeditor.compose)

    // Large-File Code/Script Editor with Line Numbers & Search/Replace
    //implementation(platform(libs.sora.editor.bom))
    //implementation(libs.sora.editor)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}