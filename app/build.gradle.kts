plugins {
    id("com.android.application")
    // **THE FIX IS HERE:** The Kotlin plugin requires a version number to be specified.
    id("org.jetbrains.kotlin.android") version "1.9.10"
}

android {
    namespace = "com.s23010277.petcarepro"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.s23010277.petcarepro"
        minSdk = 24 // Set to 24 to support features like preference-ktx and modern sensors
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Core & UI Libraries
    implementation("androidx.core:core-ktx:1.12.0") // Required for Kotlin projects
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity-ktx:1.8.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.viewpager2:viewpager2:1.0.0")

    // AndroidX Preference Library for saving settings like Dark Mode
    implementation("androidx.preference:preference-ktx:1.2.1")

    // Circle Image View for professional pet profiles
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // SQLite for local database
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")

    // Google Play Services for Maps and Location (GPS)
    implementation("com.google.android.gms:play-services-base:18.3.0")
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.2.0")

    // Places API (optional, but useful for finding clinics)
    implementation("com.google.android.libraries.places:places:3.4.0")

    // Volley for networking (optional)
    implementation("com.android.volley:volley:1.2.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
