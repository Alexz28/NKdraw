package com.mwprod.nkdraw.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mwprod.nkdraw.R
import com.mwprod.nkdraw.camera.CameraManager
import com.mwprod.nkdraw.camera.CameraPreview
import com.mwprod.nkdraw.components.BottomControls
import com.mwprod.nkdraw.components.BrandLogo
import com.mwprod.nkdraw.components.FinishSessionDialog
import com.mwprod.nkdraw.state.TraceState
import com.mwprod.nkdraw.tracing.ImageOverlay
import com.mwprod.nkdraw.tracing.TraceController
import com.mwprod.nkdraw.ui.theme.NkOverlayPanel
import com.mwprod.nkdraw.ui.theme.NkTextPrimary

/**
 * Pantalla de calco. Tres capas:
 *  1. Vista previa en vivo de la cámara trasera.
 *  2. Imagen seleccionada, superpuesta.
 *  3. Controles de NKdraw.
 *
 * Las capas 1 y 2 viven dentro de un MISMO contenedor; el zoom de "Detallar" es un graphicsLayer
 * sobre ese contenedor (estado independiente `detailZoom`), de modo que amplía cámara e imagen
 * a la vez sin tocar el zoom real de CameraX ni la escala/posición de la imagen.
 */
@Composable
fun TraceScreen(
    state: TraceState,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cameraManager = remember { CameraManager(context.applicationContext, state.cameraZoom) }
    val controller = remember(state, cameraManager) { TraceController(state, cameraManager) }
    val zoomLimits by cameraManager.zoomLimitsFlow.collectAsStateWithLifecycle()
    val cameraError by cameraManager.cameraError.collectAsStateWithLifecycle()
    var showFinishDialog by rememberSaveable { mutableStateOf(false) }

    KeepScreenOn()
    BackHandler { showFinishDialog = true }

    // Mantiene el zoom guardado dentro del rango que informa el dispositivo.
    LaunchedEffect(zoomLimits) {
        zoomLimits?.let { limits -> state.updateCameraZoom(limits.coerce(state.cameraZoom)) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { size ->
                controller.onContainerSizeChanged(Size(size.width.toFloat(), size.height.toFloat()))
            },
    ) {
        // Capas 1 y 2: contenedor común que recibe el zoom de "Detallar".
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = state.detailZoom
                    scaleY = state.detailZoom
                    translationX = state.detailOffset.x
                    translationY = state.detailOffset.y
                },
        ) {
            CameraPreview(cameraManager = cameraManager, modifier = Modifier.fillMaxSize())
            state.image?.let { image ->
                ImageOverlay(
                    image = image,
                    scale = { state.imageScale },
                    offset = { state.imageOffset },
                    opacity = { state.opacity },
                )
            }
        }

        // Receptor de gestos multitáctiles (según el modo activo, el controlador decide qué se modifica).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(controller) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        controller.onTransformGesture(centroid, pan, zoom)
                    }
                },
        )

        if (cameraError) {
            Text(
                text = stringResource(R.string.camera_error),
                color = NkTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
            )
        }

        // Capa 3: controles discretos.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                ),
        ) {
            TraceTopBar(onFinishClick = { showFinishDialog = true })
            Spacer(Modifier.weight(1f))
            BottomControls(
                expanded = state.controlsVisible,
                onExpandedChange = state::updateControlsVisible,
                mainMode = state.mainMode,
                onMainModeChange = state::chooseMainMode,
                scaleMode = state.scaleMode,
                onScaleModeChange = state::chooseScaleMode,
                opacity = state.opacity,
                onOpacityChange = state::updateOpacity,
            )
        }
    }

    if (showFinishDialog) {
        FinishSessionDialog(
            onKeepDrawing = { showFinishDialog = false },
            onFinish = {
                showFinishDialog = false
                onFinish()
            },
        )
    }
}

/** Marca discreta a la izquierda y botón "Finalizar" a la derecha. Siempre accesibles. */
@Composable
private fun TraceTopBar(onFinishClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .background(NkOverlayPanel, RoundedCornerShape(14.dp))
                .padding(4.dp),
        ) {
            BrandLogo(size = 34.dp)
        }
        Button(
            onClick = onFinishClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = NkOverlayPanel,
                contentColor = NkTextPrimary,
            ),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.trace_finish))
        }
    }
}

/** Mantiene la pantalla encendida mientras haya una sesión de calco activa. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
