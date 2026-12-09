package com.mwprod.nkdraw.camera

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.ZoomState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Gestiona la cámara trasera con CameraX: vista previa en vivo y zoom real (CameraControl).
 *
 * El ciclo de vida lo controla [bind]: se suspende hasta que se cancela la corrutina
 * (al salir de la pantalla de calco) y entonces libera la cámara. Mientras la app está en
 * segundo plano CameraX detiene y reanuda la cámara solo, porque está atada al LifecycleOwner.
 */
class CameraManager(
    private val appContext: Context,
    initialZoom: Float = 1f,
) : CameraZoomControl {

    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    val surfaceRequest: StateFlow<SurfaceRequest?> = _surfaceRequest.asStateFlow()

    private val preview: Preview = Preview.Builder().build().also { useCase ->
        // Cada SurfaceRequest se publica como estado para que Compose cree/actualice el visor.
        useCase.setSurfaceProvider { request -> _surfaceRequest.value = request }
    }

    private val _zoomLimits = MutableStateFlow<ZoomLimits?>(null)
    val zoomLimitsFlow: StateFlow<ZoomLimits?> = _zoomLimits.asStateFlow()

    private val _cameraError = MutableStateFlow(false)
    val cameraError: StateFlow<Boolean> = _cameraError.asStateFlow()

    override val zoomLimits: ZoomLimits? get() = _zoomLimits.value

    private var camera: Camera? = null
    private var requestedZoom: Float = if (initialZoom.isFinite() && initialZoom > 0f) initialZoom else 1f

    private val zoomObserver = Observer<ZoomState> { state ->
        val limits = ZoomLimits(state.minZoomRatio, state.maxZoomRatio)
        _zoomLimits.value = limits
        val clamped = limits.coerce(requestedZoom)
        if (clamped != requestedZoom) {
            requestedZoom = clamped
            camera?.cameraControl?.setZoomRatio(clamped)
        }
    }

    // Cuando la cámara vuelve a abrirse (p. ej. al volver del segundo plano) se reaplica el zoom pedido.
    private val cameraStateObserver = Observer<CameraState> { state ->
        if (state.type == CameraState.Type.OPEN) {
            camera?.cameraControl?.setZoomRatio(requestedZoom)
        }
    }

    // Si la pantalla gira 180° la Activity no se recrea: hay que actualizar la rotación de la vista previa.
    private val displayManager: DisplayManager? = appContext.getSystemService(DisplayManager::class.java)
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            if (displayId == Display.DEFAULT_DISPLAY) updatePreviewRotation()
        }
    }

    private fun updatePreviewRotation() {
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        preview.targetRotation = display.rotation
    }

    override fun setZoom(ratio: Float): Float {
        val limits = _zoomLimits.value
        val target = when {
            limits != null -> limits.coerce(ratio)
            ratio.isFinite() && ratio > 0f -> ratio
            else -> requestedZoom
        }
        requestedZoom = target
        camera?.cameraControl?.setZoomRatio(target)
        return target
    }

    /**
     * Enlaza la cámara trasera al [lifecycleOwner] y permanece activa hasta que la corrutina
     * se cancela. Al terminar libera la cámara y limpia el estado.
     */
    suspend fun bind(lifecycleOwner: LifecycleOwner) {
        _cameraError.value = false
        val cameraProvider = try {
            ProcessCameraProvider.awaitInstance(appContext)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _cameraError.value = true
            return
        }

        val sessionConfig = SessionConfig(preview)
        var zoomLiveData: LiveData<ZoomState>? = null
        var stateLiveData: LiveData<CameraState>? = null
        try {
            updatePreviewRotation()
            displayManager?.registerDisplayListener(displayListener, Handler(Looper.getMainLooper()))

            val boundCamera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                sessionConfig,
            )
            camera = boundCamera
            zoomLiveData = boundCamera.cameraInfo.zoomState.also { it.observeForever(zoomObserver) }
            stateLiveData = boundCamera.cameraInfo.cameraState.also { it.observeForever(cameraStateObserver) }

            awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Por ejemplo, dispositivo sin cámara trasera o cámara en uso por otra app.
            _cameraError.value = true
        } finally {
            zoomLiveData?.removeObserver(zoomObserver)
            stateLiveData?.removeObserver(cameraStateObserver)
            displayManager?.unregisterDisplayListener(displayListener)
            camera = null
            try {
                cameraProvider.unbind(sessionConfig)
            } catch (_: Exception) {
                // La cámara ya estaba liberada.
            }
            _surfaceRequest.value = null
            _zoomLimits.value = null
        }
    }
}
