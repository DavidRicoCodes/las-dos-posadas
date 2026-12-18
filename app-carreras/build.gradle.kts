plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
}

// La carpeta del proyecto se sincroniza con Synology Drive, que bloquea archivos de build/ a medias.
// Los resultados de compilar van fuera, en %LOCALAPPDATA%\posadas-build.
allprojects {
    System.getenv("LOCALAPPDATA")?.let { local ->
        layout.buildDirectory.set(file("$local/posadas-build/${project.name}"))
    }
}
