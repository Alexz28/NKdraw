package com.mwprod.nkdraw.tracing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.mwprod.nkdraw.camera.CameraZoomControl
import com.mwprod.nkdraw.state.MainMode
import com.mwprod.nkdraw.state.ScaleMode
import com.mwprod.nkdraw.state.TraceState
import com.mwprod.nkdraw.tracing.TransformHandler.Transform

/**
 * Traduce los gestos multitáctiles en cambios de estado, respetando la regla fundamental:
 * cada modo modifica EXCLUSIVAMENTE su propio conjunto de propiedades.
 *
 *  - Detallar: solo `detailZoom/detailOffset`. Nunca llama a la cámara ni toca la imagen.
 *  - Cámara:   solo zoom real de la cámara (`cameraZoom`). La imagen queda intacta.
 *  - Imagen:   solo `imageScale/imageOffset`. La cámara queda intacta.
 */
class TraceController(
    private val state: TraceState,
    private val camera: CameraZoomControl,
) {
    /** Tamaño del contenedor (pantalla completa) en píxeles. */
    var containerSize: Size = Size.Zero
        private set

    fun onContainerSizeChanged(size: Size) {
        containerSize = size
        // Tras un cambio de orientación, vuelve a encuadrar los desplazamientos guardados.
        val detail = TransformHandler.clampDetailOffset(state.detailOffset, state.detailZoom, size)
        state.updateDetailTransform(state.detailZoom, detail)
        if (state.hasImage) {
            val image = TransformHandler.clampImageOffset(state.imageOffset, state.imageScale, size, state.imageSize)
            state.updateImageTransform(state.imageScale, image)
        }
    }

    /**
     * @param centroid centro del gesto en coordenadas de pantalla
     * @param pan desplazamiento del gesto desde el evento anterior
     * @param zoom factor de zoom del gesto desde el evento anterior (1 = sin cambio)
     */
    fun onTransformGesture(centroid: Offset, pan: Offset, zoom: Float) {
        if (state.mainMode != MainMode.Scale) return
        when (state.scaleMode) {
            ScaleMode.Detail -> applyDetail(centroid, pan, zoom)
            ScaleMode.Camera -> applyCamera(zoom)
            ScaleMode.Image -> applyImage(centroid, pan, zoom)
        }
    }

    private fun applyDetail(centroid: Offset, pan: Offset, zoom: Float) {
        val result = TransformHandler.applyDetailGesture(
            current = Transform(state.detailZoom, state.detailOffset),
            centroid = centroid,
            pan = pan,
            gestureZoom = zoom,
            container = containerSize,
        )
        state.updateDetailTransform(result.scale, result.offset)
    }

    private fun applyCamera(zoom: Float) {
        val limits = camera.zoomLimits ?: return
        val factor = TransformHandler.safeZoom(zoom)
        if (factor == 1f) return
        val applied = camera.setZoom(limits.coerce(state.cameraZoom * factor))
        state.updateCameraZoom(applied)
    }

    private fun applyImage(centroid: Offset, pan: Offset, zoom: Float) {
        if (!state.hasImage) return
        // Si hay zoom de detalle activo, el gesto se convierte a coordenadas del contenedor
        // para que la imagen siga exactamente a los dedos.
        val detail = Transform(state.detailZoom, state.detailOffset)
        val result = TransformHandler.applyImageGesture(
            current = Transform(state.imageScale, state.imageOffset),
            centroid = TransformHandler.screenToContent(centroid, detail),
            pan = pan / detail.scale,
            gestureZoom = zoom,
            container = containerSize,
            image = state.imageSize,
        )
        state.updateImageTransform(result.scale, result.offset)
    }
}
