package com.mwprod.nkdraw.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap

/** Opción principal del panel inferior. */
enum class MainMode { Scale, Opacity }

/** Submodo de Escala: cada uno modifica un conjunto de propiedades distinto e independiente. */
enum class ScaleMode { Detail, Camera, Image }

/**
 * Estado temporal de una sesión de calco.
 *
 * Los tres modos de escala guardan sus valores por separado:
 *  - Detallar -> [detailZoom] y [detailOffset] (zoom visual global, no toca cámara ni imagen).
 *  - Cámara   -> [cameraZoom] (zoom real de CameraX).
 *  - Imagen   -> [imageScale] e [imageOffset].
 */
@Stable
class TraceState {

    var image: ImageBitmap? by mutableStateOf(null)
        private set

    /** Tamaño en píxeles de la imagen cargada (Size.Zero si no hay imagen). */
    var imageSize: Size by mutableStateOf(Size.Zero)
        private set

    var opacity by mutableFloatStateOf(DEFAULT_OPACITY)
        private set

    var mainMode by mutableStateOf(MainMode.Opacity)
        private set

    var scaleMode by mutableStateOf(ScaleMode.Detail)
        private set

    var cameraZoom by mutableFloatStateOf(1f)
        private set

    var imageScale by mutableFloatStateOf(1f)
        private set

    var imageOffset by mutableStateOf(Offset.Zero)
        private set

    var detailZoom by mutableFloatStateOf(1f)
        private set

    var detailOffset by mutableStateOf(Offset.Zero)
        private set

    var controlsVisible by mutableStateOf(true)
        private set

    val hasImage: Boolean get() = imageSize.width > 0f && imageSize.height > 0f

    /** Inicia una sesión nueva con la imagen elegida. */
    fun start(image: ImageBitmap) {
        begin(image, Size(image.width.toFloat(), image.height.toFloat()))
    }

    internal fun begin(image: ImageBitmap?, size: Size) {
        reset()
        this.image = image
        this.imageSize = size
    }

    /** Libera la imagen y devuelve todos los valores a su estado inicial. */
    fun reset() {
        image = null
        imageSize = Size.Zero
        opacity = DEFAULT_OPACITY
        mainMode = MainMode.Opacity
        scaleMode = ScaleMode.Detail
        cameraZoom = 1f
        imageScale = 1f
        imageOffset = Offset.Zero
        detailZoom = 1f
        detailOffset = Offset.Zero
        controlsVisible = true
    }

    fun updateOpacity(value: Float) {
        opacity = if (value.isFinite()) value.coerceIn(0f, 1f) else opacity
    }

    fun chooseMainMode(mode: MainMode) {
        mainMode = mode
    }

    fun chooseScaleMode(mode: ScaleMode) {
        scaleMode = mode
    }

    fun updateCameraZoom(zoom: Float) {
        if (zoom.isFinite() && zoom > 0f) cameraZoom = zoom
    }

    fun updateImageTransform(scale: Float, offset: Offset) {
        imageScale = scale
        imageOffset = offset
    }

    fun updateDetailTransform(zoom: Float, offset: Offset) {
        detailZoom = zoom
        detailOffset = offset
    }

    fun updateControlsVisible(visible: Boolean) {
        controlsVisible = visible
    }

    companion object {
        const val DEFAULT_OPACITY = 0.5f
    }
}
