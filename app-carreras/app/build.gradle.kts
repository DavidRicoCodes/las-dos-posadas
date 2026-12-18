plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    // Lee app/google-services.json (fuera de git). Sin él no compila: pídeselo a David.
    alias(libs.plugins.google.services)
}

android {
    namespace = "posadas.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "es.rmagos.dosposadas"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.1-jugable"
        // Auditoría 3.7: las herramientas de pruebas (panel, carreras simuladas, la otra simulada,
        // pasar días) solo existen en la versión de pruebas (debug). La de entrega (release) no las trae.
        buildConfigField("boolean", "PRUEBAS", "false")
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "PRUEBAS", "true")
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    // -PsinJuego permite iterar la interfaz mientras el motor está a medias.
    if (!project.hasProperty("sinJuego")) implementation(project(":juego"))
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.health.connect)
    implementation(libs.androidx.work)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
}
