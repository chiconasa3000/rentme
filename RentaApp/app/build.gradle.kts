plugins {
	id("com.android.application") version "9.1.0"
    	id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    	// Asegúrate de que esta versión coincida con tu versión de Kotlin en libs.versions.toml
    	id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21"
}


android {
    namespace = "com.ejemplo.miapp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ejemplo.miapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures{
	compose = true
    }
}

kotlin {
    compilerOptions {
	    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

dependencies {
    // Aquí van tus dependencias actuales (ejemplo):
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3:1.3.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.9")
    implementation("com.google.android.material:material:1.12.0")

    //Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    //Kotlinx Serialization converter (built into Retrofit 2.11+)
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:2.11.0")

    //Kotlinx Serialization JSON library
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    //Optional: OkHttp logging interceptor for debugging
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}
