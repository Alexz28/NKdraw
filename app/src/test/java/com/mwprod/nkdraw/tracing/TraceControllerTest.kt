package com.mwprod.nkdraw.tracing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.mwprod.nkdraw.camera.CameraZoomControl
import com.mwprod.nkdraw.camera.ZoomLimits
import com.mwprod.nkdraw.state.MainMode
import com.mwprod.nkdraw.state.ScaleMode
import com.mwprod.nkdraw.state.TraceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Cámara falsa: registra si se la tocó y respeta límites como lo haría el dispositivo. */
private class FakeCamera(override var zoomLimits: ZoomLimits? = ZoomLimits(1f, 8f)) : CameraZoomControl {
    var calls = 0
    var lastRequested: Float? = null

    override fun setZoom(ratio: Float): Float {
        calls++
        lastRequested = ratio
        return zoomLimits?.coerce(ratio) ?: ratio
    }
}

class TraceControllerTest {

    private val screen = Size(1000f, 2000f)
    private lateinit var camera: FakeCamera
    private lateinit var state: TraceState
    private lateinit var controller: TraceController

    @Before
    fun setUp() {
        camera = FakeCamera()
        state = TraceState()
        state.begin(image = null, size = Size(3000f, 2000f))
        controller = TraceController(state, camera)
        controller.onContainerSizeChanged(screen)
        state.chooseMainMode(MainMode.Scale)
    }

    private fun pinch(zoom: Float, centroid: Offset = Offset(400f, 800f), pan: Offset = Offset.Zero) =
        controller.onTransformGesture(centroid, pan, zoom)

    // ---------- Valores iniciales ----------

    @Test
    fun sessionStartsWithOpacityModeAnd50PercentOpacity() {
        val fresh = TraceState()
        assertEquals(MainMode.Opacity, fresh.mainMode)
        assertEquals(0.5f, fresh.opacity, 1e-6f)
        assertTrue(fresh.controlsVisible)
    }

    @Test
    fun opacityIsClampedAndOnlyChangesOpacity() {
        state.updateOpacity(1.7f)
        assertEquals(1f, state.opacity, 1e-6f)
        state.updateOpacity(-3f)
        assertEquals(0f, state.opacity, 1e-6f)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(1f, state.imageScale, 1e-6f)
        assertEquals(1f, state.detailZoom, 1e-6f)
        assertEquals(0, camera.calls)
    }

    @Test
    fun gesturesAreIgnoredInOpacityMode() {
        state.chooseMainMode(MainMode.Opacity)
        pinch(2f)
        assertEquals(1f, state.detailZoom, 1e-6f)
        assertEquals(1f, state.imageScale, 1e-6f)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(0, camera.calls)
    }

    // ---------- MODO DETALLAR ----------

    @Test
    fun detailModeChangesOnlyDetailAndNeverTouchesCameraOrImage() {
        state.chooseScaleMode(ScaleMode.Detail)
        pinch(2.5f)

        assertEquals(2.5f, state.detailZoom, 1e-4f)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(1f, state.imageScale, 1e-6f)
        assertEquals(Offset.Zero, state.imageOffset)
        assertEquals("Detallar no debe llamar a CameraControl.setZoomRatio", 0, camera.calls)
    }

    // ---------- MODO CÁMARA ----------

    @Test
    fun cameraModeChangesOnlyTheRealCameraZoom() {
        state.chooseScaleMode(ScaleMode.Camera)
        pinch(2f, pan = Offset(50f, 50f))

        assertEquals(2f, state.cameraZoom, 1e-4f)
        assertEquals(1, camera.calls)
        assertEquals(1f, state.imageScale, 1e-6f)
        assertEquals(Offset.Zero, state.imageOffset)
        assertEquals(1f, state.detailZoom, 1e-6f)
        assertEquals(Offset.Zero, state.detailOffset)
        assertEquals(0.5f, state.opacity, 1e-6f)
    }

    @Test
    fun cameraZoomRespectsDeviceLimits() {
        state.chooseScaleMode(ScaleMode.Camera)
        repeat(10) { pinch(2f) }
        assertEquals(8f, state.cameraZoom, 1e-4f)
        repeat(10) { pinch(0.5f) }
        assertEquals(1f, state.cameraZoom, 1e-4f)
    }

    @Test
    fun cameraModeWaitsUntilCameraIsReady() {
        camera.zoomLimits = null
        state.chooseScaleMode(ScaleMode.Camera)
        pinch(2f)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(0, camera.calls)
    }

    @Test
    fun cameraModeIgnoresPlainPan() {
        state.chooseScaleMode(ScaleMode.Camera)
        pinch(1f, pan = Offset(100f, 100f))
        assertEquals(0, camera.calls)
        assertEquals(1f, state.cameraZoom, 1e-6f)
    }

    // ---------- MODO IMAGEN ----------

    @Test
    fun imageModeChangesOnlyTheImageAndNeverTouchesTheCamera() {
        state.chooseScaleMode(ScaleMode.Image)
        pinch(2f, pan = Offset(30f, -20f))

        assertEquals(2f, state.imageScale, 1e-4f)
        assertTrue(state.imageOffset != Offset.Zero)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(1f, state.detailZoom, 1e-6f)
        assertEquals(Offset.Zero, state.detailOffset)
        assertEquals("Imagen no debe tocar la cámara", 0, camera.calls)
        assertNull(camera.lastRequested)
    }

    @Test
    fun imageModeFollowsFingersEvenWithDetailZoomActive() {
        state.chooseScaleMode(ScaleMode.Detail)
        pinch(3f, centroid = Offset(500f, 1000f))
        val detailZoom = state.detailZoom
        val detailOffset = state.detailOffset

        state.chooseScaleMode(ScaleMode.Image)
        // Con zoom 3x en pantalla, un arrastre de 90 px equivale a 30 px del contenedor.
        controller.onTransformGesture(Offset(500f, 1000f), Offset(90f, 0f), 1f)

        assertEquals(30f, state.imageOffset.x, 1e-3f)
        assertEquals(detailZoom, state.detailZoom, 1e-6f)
        assertEquals(detailOffset, state.detailOffset)
    }

    // ---------- INDEPENDENCIA ENTRE MODOS ----------

    @Test
    fun switchingModesKeepsEachModesOwnSettings() {
        state.chooseScaleMode(ScaleMode.Camera)
        pinch(2f)
        state.chooseScaleMode(ScaleMode.Image)
        pinch(1.5f, pan = Offset(20f, 10f))
        state.chooseScaleMode(ScaleMode.Detail)
        pinch(2f)

        val camZoom = state.cameraZoom
        val imgScale = state.imageScale
        val imgOffset = state.imageOffset
        val detZoom = state.detailZoom

        // Volver a cada modo sin gestos no cambia nada.
        state.chooseScaleMode(ScaleMode.Camera)
        state.chooseScaleMode(ScaleMode.Image)
        state.chooseScaleMode(ScaleMode.Detail)
        state.chooseMainMode(MainMode.Opacity)
        state.chooseMainMode(MainMode.Scale)

        assertEquals(camZoom, state.cameraZoom, 1e-6f)
        assertEquals(imgScale, state.imageScale, 1e-6f)
        assertEquals(imgOffset, state.imageOffset)
        assertEquals(detZoom, state.detailZoom, 1e-6f)
        assertEquals(2f, camZoom, 1e-4f)
        assertEquals(1.5f, imgScale, 1e-4f)
        assertEquals(2f, detZoom, 1e-4f)
    }

    @Test
    fun detailZoomPreservesOriginalCameraAndImageValues() {
        // Ejemplo de la especificación: cámara 2x, imagen 1.5x, y luego Detallar.
        state.chooseScaleMode(ScaleMode.Camera)
        pinch(2f)
        state.chooseScaleMode(ScaleMode.Image)
        pinch(1.5f)
        val camBefore = state.cameraZoom
        val imgBefore = state.imageScale
        val callsBefore = camera.calls

        state.chooseScaleMode(ScaleMode.Detail)
        pinch(3f)

        assertEquals(3f, state.detailZoom, 1e-4f)
        assertEquals(camBefore, state.cameraZoom, 1e-6f)
        assertEquals(imgBefore, state.imageScale, 1e-6f)
        assertEquals(callsBefore, camera.calls)
        assertEquals(2f, camBefore, 1e-4f)
        assertEquals(1.5f, imgBefore, 1e-4f)
    }

    // ---------- Paneles y fin de sesión ----------

    @Test
    fun hidingControlsDoesNotAffectTransformations() {
        state.chooseScaleMode(ScaleMode.Image)
        pinch(2f)
        val scale = state.imageScale
        state.updateControlsVisible(false)
        assertFalse(state.controlsVisible)
        assertEquals(scale, state.imageScale, 1e-6f)
        pinch(1.1f) // sigue funcionando con el panel oculto
        assertEquals(scale * 1.1f, state.imageScale, 1e-3f)
    }

    @Test
    fun resetRestoresEveryTemporaryValue() {
        state.chooseScaleMode(ScaleMode.Image); pinch(2f, pan = Offset(10f, 10f))
        state.chooseScaleMode(ScaleMode.Camera); pinch(2f)
        state.chooseScaleMode(ScaleMode.Detail); pinch(2f)
        state.updateOpacity(0.9f)
        state.updateControlsVisible(false)

        state.reset()

        assertNull(state.image)
        assertFalse(state.hasImage)
        assertEquals(0.5f, state.opacity, 1e-6f)
        assertEquals(MainMode.Opacity, state.mainMode)
        assertEquals(ScaleMode.Detail, state.scaleMode)
        assertEquals(1f, state.cameraZoom, 1e-6f)
        assertEquals(1f, state.imageScale, 1e-6f)
        assertEquals(Offset.Zero, state.imageOffset)
        assertEquals(1f, state.detailZoom, 1e-6f)
        assertEquals(Offset.Zero, state.detailOffset)
        assertTrue(state.controlsVisible)
    }

    @Test
    fun orientationChangeReclampsStoredOffsets() {
        state.chooseScaleMode(ScaleMode.Detail)
        pinch(4f, centroid = Offset(1000f, 2000f), pan = Offset(-10_000f, -10_000f))
        controller.onContainerSizeChanged(Size(500f, 800f))
        // El desplazamiento debe seguir siendo válido para el nuevo tamaño.
        assertTrue(state.detailOffset.x >= 500f * (1f - 4f) - 1e-3f)
        assertTrue(state.detailOffset.y >= 800f * (1f - 4f) - 1e-3f)
    }
}
