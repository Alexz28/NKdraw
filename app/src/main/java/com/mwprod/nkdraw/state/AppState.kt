package com.mwprod.nkdraw.state

/** Pantalla visible. */
enum class AppScreen { Home, Settings, Trace }

/** Etapa del proceso para preparar una sesión de calco. */
enum class SessionPhase {
    /** Sin sesión en curso. */
    Idle,

    /** Decodificando la imagen elegida. */
    LoadingImage,

    /** Imagen lista; falta comprobar/solicitar el permiso de cámara. */
    NeedsPermission,

    /** El diálogo de permiso del sistema está abierto. */
    AwaitingPermission,

    /** El usuario denegó el permiso: se le explica por qué hace falta. */
    PermissionDenied,

    /** Sesión de calco activa (cámara + imagen). */
    Active,
}
