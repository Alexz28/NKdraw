package com.mwprod.nkdraw.camera

/**
 * Lo único que el modo "Cámara" necesita de la cámara real.
 * Se separa de [CameraManager] para poder probar la lógica de gestos sin Android.
 */
interface CameraZoomControl {
    /** Límites de zoom del dispositivo, o null mientras la cámara todavía no está lista. */
    val zoomLimits: ZoomLimits?

    /** Aplica el zoom real (CameraControl.setZoomRatio) y devuelve el valor finalmente aplicado. */
    fun setZoom(ratio: Float): Float
}
