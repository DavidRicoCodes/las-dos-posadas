// Solo para pruebas: escribe carreras en Health Connect como lo haría Samsung Health.
// No se entrega ni se instala en los móviles de Mei y Cristina.
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "posadas.probador"
    compileSdk = 37
    defaultConfig {
        applicationId = "es.rmagos.probador"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "prueba"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(libs.health.connect)
    implementation(libs.kotlinx.coroutines.android)
}
