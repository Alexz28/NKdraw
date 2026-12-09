package com.mwprod.nkdraw.gallery

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * Selector de imágenes del sistema (Android Photo Picker).
 * No requiere READ_MEDIA_IMAGES: la app solo recibe acceso a la imagen elegida.
 */
class ImagePicker internal constructor(
    private val launcher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
) {
    fun launch() {
        try {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } catch (_: ActivityNotFoundException) {
            // Sin selector disponible en este dispositivo: no se inicia ninguna sesión.
        }
    }
}

/** @param onResult recibe la Uri elegida, o null si el usuario canceló. */
@Composable
fun rememberImagePicker(onResult: (Uri?) -> Unit): ImagePicker {
    val currentOnResult by rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        currentOnResult(uri)
    }
    return remember(launcher) { ImagePicker(launcher) }
}
