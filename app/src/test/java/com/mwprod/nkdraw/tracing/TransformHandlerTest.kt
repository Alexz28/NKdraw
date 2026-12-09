package com.mwprod.nkdraw.tracing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.mwprod.nkdraw.tracing.TransformHandler.Transform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransformHandlerTest {

    private val container = Size(1000f, 2000f)
    private val image = Size(3000f, 2000f) // apaisada

    private fun assertOffset(expected: Offset, actual: Offset, delta: Float = 1e-3f) {
        assertEquals(expected.x, actual.x, delta)
        assertEquals(expected.y, actual.y, delta)
    }

    // ---------------- Detallar ----------------

    @Test
    fun detailZoomKeepsPointUnderFingersFixed() {
        val start = Transform(1f, Offset.Zero)
        val centroid = Offset(700f, 900f)
        val contentBefore = TransformHandler.screenToContent(centroid, start)

        val result = TransformHandler.applyDetailGesture(start, centroid, Offset.Zero, 2.5f, container)

        assertEquals(2.5f, result.scale, 1e-4f)
        // El mismo punto del contenido debe seguir debajo del centroide.
        assertOffset(contentBefore, TransformHandler.screenToContent(centroid, result))
    }

    @Test
    fun detailZoomIsLimited() {
        var t = Transform(1f, Offset.Zero)
        repeat(20) { t = TransformHandler.applyDetailGesture(t, Offset(500f, 1000f), Offset.Zero, 2f, container) }
        assertEquals(TransformHandler.MAX_DETAIL_ZOOM, t.scale, 1e-4f)
        repeat(20) { t = TransformHandler.applyDetailGesture(t, Offset(500f, 1000f), Offset.Zero, 0.5f, container) }
        assertEquals(TransformHandler.MIN_DETAIL_ZOOM, t.scale, 1e-4f)
        assertOffset(Offset.Zero, t.offset)
    }

    @Test
    fun detailOffsetNeverLeavesEmptyBorders() {
        val t = TransformHandler.applyDetailGesture(
            Transform(3f, Offset.Zero), Offset(0f, 0f), Offset(5000f, 5000f), 1f, container,
        )
        assertOffset(Offset.Zero, t.offset) // arrastrar hacia la derecha/abajo ya no se puede
        val far = TransformHandler.applyDetailGesture(
            Transform(3f, Offset.Zero), Offset(0f, 0f), Offset(-9000f, -9000f), 1f, container,
        )
        assertOffset(Offset(container.width * (1f - 3f), container.height * (1f - 3f)), far.offset)
    }

    @Test
    fun invalidGestureZoomIsIgnored() {
        val start = Transform(2f, Offset(-100f, -200f))
        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach { z ->
            val r = TransformHandler.applyDetailGesture(start, Offset(300f, 300f), Offset.Zero, z, container)
            assertEquals(2f, r.scale, 1e-6f)
        }
    }

    @Test
    fun emptyContainerLeavesTransformUntouched() {
        val start = Transform(2f, Offset(-10f, -10f))
        assertEquals(start, TransformHandler.applyDetailGesture(start, Offset.Zero, Offset.Zero, 3f, Size.Zero))
    }

    // ---------------- Imagen ----------------

    @Test
    fun fittedSizeKeepsAspectRatio() {
        val fitted = TransformHandler.fittedSize(container, image)
        assertEquals(1000f, fitted.width, 1e-3f)
        assertEquals(1000f * 2000f / 3000f, fitted.height, 1e-3f)
        assertEquals(image.width / image.height, fitted.width / fitted.height, 1e-4f)
        assertEquals(Size.Zero, TransformHandler.fittedSize(container, Size.Zero))
    }

    @Test
    fun imageZoomKeepsPointUnderFingersFixed() {
        val start = Transform(1f, Offset.Zero)
        val centroid = Offset(600f, 1200f)
        val center = Offset(container.width / 2f, container.height / 2f)
        // Punto de la imagen (en unidades sin escalar) bajo el centroide
        val before = (centroid - (center + start.offset)) / start.scale

        val r = TransformHandler.applyImageGesture(start, centroid, Offset.Zero, 3f, container, image)

        val after = (centroid - (center + r.offset)) / r.scale
        assertEquals(3f, r.scale, 1e-4f)
        assertOffset(before, after)
    }

    @Test
    fun imagePanMovesImageByTheSameAmount() {
        val r = TransformHandler.applyImageGesture(
            Transform(1f, Offset.Zero), Offset(500f, 1000f), Offset(40f, -25f), 1f, container, image,
        )
        assertOffset(Offset(40f, -25f), r.offset)
        assertEquals(1f, r.scale, 1e-6f)
    }

    @Test
    fun imageScaleIsLimited() {
        var t = Transform(1f, Offset.Zero)
        repeat(30) { t = TransformHandler.applyImageGesture(t, Offset(500f, 1000f), Offset.Zero, 2f, container, image) }
        assertEquals(TransformHandler.MAX_IMAGE_SCALE, t.scale, 1e-4f)
        repeat(60) { t = TransformHandler.applyImageGesture(t, Offset(500f, 1000f), Offset.Zero, 0.5f, container, image) }
        assertEquals(TransformHandler.MIN_IMAGE_SCALE, t.scale, 1e-4f)
        assertTrue(t.scale > 0f)
    }

    @Test
    fun imageCannotBeDraggedCompletelyOffscreen() {
        val r = TransformHandler.applyImageGesture(
            Transform(1f, Offset.Zero), Offset(500f, 1000f), Offset(1_000_000f, -1_000_000f), 1f, container, image,
        )
        val fitted = TransformHandler.fittedSize(container, image)
        val margin = minOf(container.width, container.height) * 0.2f
        assertEquals(container.width / 2f + fitted.width / 2f - margin, r.offset.x, 1e-2f)
        assertEquals(-(container.height / 2f + fitted.height / 2f - margin), r.offset.y, 1e-2f)
    }

    // ---------------- Conversión pantalla -> contenido ----------------

    @Test
    fun screenToContentInvertsDetailTransform() {
        val detail = Transform(2f, Offset(-300f, -500f))
        val content = Offset(250f, 400f)
        val screen = content * detail.scale + detail.offset
        assertOffset(content, TransformHandler.screenToContent(screen, detail))
    }
}
