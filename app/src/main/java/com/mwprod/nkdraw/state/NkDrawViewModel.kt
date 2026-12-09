package com.mwprod.nkdraw.state

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mwprod.nkdraw.camera.hasCameraPermission
import com.mwprod.nkdraw.gallery.ImageLoader
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Estado de la aplicación. Sobrevive a los cambios de orientación (la Activity se recrea,
 * este objeto no), y se limpia por completo al finalizar la sesión.
 */
class NkDrawViewModel(application: Application) : AndroidViewModel(application) {

    var screen by mutableStateOf(AppScreen.Home)
        private set

    var phase by mutableStateOf(SessionPhase.Idle)
        private set

    var cameraPermissionGranted by mutableStateOf(application.hasCameraPermission())
        private set

    /** false cuando el sistema ya no mostrará el diálogo de permiso (hay que ir a ajustes). */
    var canAskCameraPermissionAgain by mutableStateOf(true)
        private set

    var showImageError by mutableStateOf(false)
        private set

    /** Estado de la sesión de calco (imagen, opacidad, modos, zooms, posiciones, panel). */
    val trace = TraceState()

    private var loadJob: Job? = null

    fun navigateTo(target: AppScreen) {
        if (target == AppScreen.Trace) return // a la sesión solo se entra con activateSession()
        screen = target
    }

    fun refreshCameraPermission() {
        cameraPermissionGranted = getApplication<Application>().hasCameraPermission()
    }

    /** Paso 1: el usuario eligió una imagen (o canceló: uri == null y no pasa nada). */
    fun onImagePicked(uri: Uri?) {
        if (uri == null || phase != SessionPhase.Idle) return
        phase = SessionPhase.LoadingImage

        val app = getApplication<Application>()
        loadJob = viewModelScope.launch {
            ImageLoader.load(app, uri, ImageLoader.recommendedMaxSide(app))
                .onSuccess { bitmap ->
                    trace.start(bitmap.asImageBitmap())
                    phase = SessionPhase.NeedsPermission
                }
                .onFailure {
                    phase = SessionPhase.Idle
                    showImageError = true
                }
        }
    }

    /** Paso 2: se está por mostrar el diálogo de permiso del sistema. */
    fun onPermissionRequestStarted() {
        phase = SessionPhase.AwaitingPermission
    }

    fun onCameraPermissionResult(granted: Boolean, canAskAgain: Boolean) {
        cameraPermissionGranted = granted
        if (granted) {
            activateSession()
        } else {
            canAskCameraPermissionAgain = canAskAgain
            phase = SessionPhase.PermissionDenied
        }
    }

    /** Paso 3: imagen lista y permiso concedido -> abre la pantalla de calco. */
    fun activateSession() {
        if (!trace.hasImage) {
            cancelSession()
            return
        }
        phase = SessionPhase.Active
        screen = AppScreen.Trace
    }

    /** Termina la sesión: libera la imagen, restablece todos los estados y vuelve al inicio. */
    fun finishSession() {
        loadJob?.cancel()
        loadJob = null
        trace.reset()
        canAskCameraPermissionAgain = true
        phase = SessionPhase.Idle
        screen = AppScreen.Home
    }

    /** El usuario desistió (p. ej. canceló el diálogo de permiso): no se inicia ninguna sesión. */
    fun cancelSession() = finishSession()

    fun dismissImageError() {
        showImageError = false
    }

    override fun onCleared() {
        loadJob?.cancel()
        super.onCleared()
    }
}
