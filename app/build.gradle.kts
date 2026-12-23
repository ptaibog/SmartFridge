import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Lee la URL y la clave pública de Supabase del archivo supabase.properties (que no se sube a GitHub).
val supabaseConfig = Properties().apply {
    val texto = providers.fileContents(rootProject.layout.projectDirectory.file("supabase.properties"))
        .asText.orNull
    if (texto != null) load(texto.reader())
}

android {
    namespace = "com.smartfridge.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.smartfridge.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Estos dos valores se leen en el código como BuildConfig.SUPABASE_URL y BuildConfig.SUPABASE_KEY
        buildConfigField("String", "SUPABASE_URL", "\"${supabaseConfig.getProperty("SUPABASE_URL", "").trim()}\"")
        buildConfigField("String", "SUPABASE_KEY", "\"${supabaseConfig.getProperty("SUPABASE_KEY", "").trim()}\"")
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.material)
    // Supabase Auth y el motor que hace las peticiones por internet
    implementation(libs.supabase.auth)
    implementation(libs.ktor.client.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.ktor.client.mock)
}
