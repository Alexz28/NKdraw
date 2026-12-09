package com.mwprod.nkdraw.tracing

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale

/**
 * Imagen superpuesta a la cámara (capa 2).
 *
 * Se dibuja con ContentScale.Fit y centrada, así que conserva su proporción original.
 * Escala, desplazamiento y opacidad se leen dentro de `graphicsLayer`, por lo que cada
 * cambio de gesto o de la barra de opacidad NO provoca recomposición.
 * La opacidad solo afecta a esta imagen: no toca el brillo ni la exposición de la cámara.
 */
@Composable
fun ImageOverlay(
    image: ImageBitmap,
    scale: () -> Float,
    offset: () -> Offset,
    opacity: () -> Float,
    modifier: Modifier = Modifier,
) {
    Image(
        bitmap = image,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.Medium,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
                val o = offset()
                translationX = o.x
                translationY = o.y
                alpha = opacity()
                compositingStrategy = CompositingStrategy.ModulateAlpha
            },
    )
}
