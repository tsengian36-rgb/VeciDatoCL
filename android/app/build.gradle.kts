plugins {
    id("com.android.application")
}

android {
    namespace = "cl.utem.vecidatocl"
    compileSdk = 34

    defaultConfig {
        applicationId = "cl.utem.vecidatocl"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1-demo"

        // ---- Regla anti-bloqueo (contrato congelado) ----
        // 3–9 dic: true  -> cada carril prueba con datos simulados locales.
        // 10 dic:  false -> app conectada a FastAPI en el host del emulador.
        buildConfigField("boolean", "USE_MOCK", "true")
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8000/\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // UI
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.7")

    // Red (mismas librerías que usa la capa network/ de Walter)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Pruebas unitarias (JVM, sin emulador)
    testImplementation("junit:junit:4.13.2")
}
