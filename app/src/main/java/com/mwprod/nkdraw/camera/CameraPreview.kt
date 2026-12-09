package com.mwprod.nkdraw.camera

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.viewfinder.core.ImplementationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Vista previa en vivo de la cámara trasera, a pantalla completa (recortada, sin deformar).
 *
 * Se usa ImplementationMode.EMBEDDED (TextureView) porque la vista previa se amplía junto con
 * la imagen mediante `graphicsLayer` en el modo Detallar; con SurfaceView esas transformaciones
 * de Compose no son fiables.
 */
@Composable
fun CameraPreview(
    cameraManager: CameraManager,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Se cancela al salir de composición: eso libera la cámara.
    LaunchedEffect(cameraManager, lifecycleOwner) {
        cameraManager.bind(lifecycleOwner)
    }

    val surfaceRequest by cameraManager.surfaceRequest.collectAsStateWithLifecycle()
    surfaceRequest?.let { request ->
        CameraXViewfinder(
            surfaceRequest = request,
            modifier = modifier,
            implementationMode = ImplementationMode.EMBEDDED,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
        )
    }
}
