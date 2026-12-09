// Configuración de nivel raíz: solo declara los plugins (sin aplicarlos).
// Con AGP 9 el soporte de Kotlin viene integrado, por eso NO se declara
// "org.jetbrains.kotlin.android". El plugin del compilador de Compose fija
// además la versión de Kotlin que usa todo el proyecto.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
