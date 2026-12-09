package com.mwprod.nkdraw.tracing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.min

/**
 * Matemática pura de las transformaciones (sin Android, probada con tests unitarios).
 *
 * Todas las funciones mantienen fijo el punto bajo los dedos (centroide del gesto)
 * y limitan los valores para evitar escalas extremas o desplazamientos inválidos.
 */
object TransformHandler {

    const val MIN_IMAGE_SCALE = 0.1f
    const val MAX_IMAGE_SCALE = 8f
    const val MIN_DETAIL_ZOOM = 1f
    const val MAX_DETAIL_ZOOM = 6f

    /** Fracción mínima (del lado menor del contenedor) de la imagen que debe seguir visible. */
    private const val MIN_VISIBLE_FRACTION = 0.2f

    /** Escala + desplazamiento. El significado del desplazamiento depende del modo (ver cada función). */
    data class Transform(val scale: Float, val offset: Offset)

    /** Ignora factores de zoom inválidos (0, negativos, NaN o infinitos). */
    fun safeZoom(zoom: Float): Float = if (zoom.isFinite() && zoom > 0f) zoom else 1f

    // ------------------------------------------------------------------
    // Modo DETALLAR: transformación global sobre el contenedor cámara + imagen.
    // Origen de la transformación = esquina superior izquierda (0,0) del contenedor.
    // Pantalla = contenido * scale + offset.
    // ------------------------------------------------------------------

    fun applyDetailGesture(
        current: Transform,
        centroid: Offset,
        pan: Offset,
        gestureZoom: Float,
        container: Size,
    ): Transform {
        if (container.width <= 0f || container.height <= 0f) return current
        val newZoom = (current.scale * safeZoom(gestureZoom)).coerceIn(MIN_DETAIL_ZOOM, MAX_DETAIL_ZOOM)
        val ratio = newZoom / current.scale
        val raw = centroid - (centroid - current.offset) * ratio + pan
        return Transform(newZoom, clampDetailOffset(raw, newZoom, container))
    }

    /** Evita que el contenido ampliado deje bordes vacíos en pantalla. */
    fun clampDetailOffset(offset: Offset, zoom: Float, container: Size): Offset {
        val minX = min(0f, container.width - container.width * zoom)
        val minY = min(0f, container.height - container.height * zoom)
        return Offset(offset.x.coerceIn(minX, 0f), offset.y.coerceIn(minY, 0f))
    }

    /** Convierte un punto de pantalla a coordenadas del contenedor (antes del zoom de detalle). */
    fun screenToContent(point: Offset, detail: Transform): Offset =
        (point - detail.offset) / detail.scale

    // ------------------------------------------------------------------
    // Modo IMAGEN: la imagen se dibuja "Fit" y centrada en el contenedor.
    // La escala es relativa a ese tamaño ajustado; el desplazamiento, en píxeles
    // respecto del centro del contenedor.
    // ------------------------------------------------------------------

    /** Tamaño de la imagen ajustada al contenedor conservando su proporción (ContentScale.Fit). */
    fun fittedSize(container: Size, image: Size): Size {
        if (container.width <= 0f || container.height <= 0f || image.width <= 0f || image.height <= 0f) {
            return Size.Zero
        }
        val factor = min(container.width / image.width, container.height / image.height)
        return Size(image.width * factor, image.height * factor)
    }

    fun applyImageGesture(
        current: Transform,
        centroid: Offset,
        pan: Offset,
        gestureZoom: Float,
        container: Size,
        image: Size,
    ): Transform {
        if (container.width <= 0f || container.height <= 0f) return current
        val newScale = (current.scale * safeZoom(gestureZoom)).coerceIn(MIN_IMAGE_SCALE, MAX_IMAGE_SCALE)
        val ratio = newScale / current.scale
        val containerCenter = Offset(container.width / 2f, container.height / 2f)
        val imageCenter = containerCenter + current.offset
        val newCenter = centroid - (centroid - imageCenter) * ratio + pan
        val newOffset = newCenter - containerCenter
        return Transform(newScale, clampImageOffset(newOffset, newScale, container, image))
    }

    /** Impide perder la imagen fuera de la pantalla: siempre queda visible una parte. */
    fun clampImageOffset(offset: Offset, scale: Float, container: Size, image: Size): Offset {
        val fitted = fittedSize(container, image)
        val halfWidth = fitted.width * scale / 2f
        val halfHeight = fitted.height * scale / 2f
        val margin = min(container.width, container.height) * MIN_VISIBLE_FRACTION
        val maxX = container.width / 2f + halfWidth - margin
        val maxY = container.height / 2f + halfHeight - margin
        return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
    }
}
