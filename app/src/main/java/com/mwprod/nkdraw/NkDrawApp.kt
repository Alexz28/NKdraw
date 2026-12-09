package com.mwprod.nkdraw

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mwprod.nkdraw.camera.findActivity
import com.mwprod.nkdraw.camera.hasCameraPermission
import com.mwprod.nkdraw.camera.openAppSettings
import com.mwprod.nkdraw.components.CameraPermissionDialog
import com.mwprod.nkdraw.components.ImageErrorDialog
import com.mwprod.nkdraw.gallery.rememberImagePicker
import com.mwprod.nkdraw.screens.HomeScreen
import com.mwprod.nkdraw.screens.SettingsScreen
import com.mwprod.nkdraw.screens.TraceScreen
import com.mwprod.nkdraw.state.AppScreen
import com.mwprod.nkdraw.state.NkDrawViewModel
import com.mwprod.nkdraw.state.SessionPhase
import com.mwprod.nkdraw.ui.theme.NkTextMuted
import com.mwprod.nkdraw.ui.theme.NkVioletDeep
import com.mwprod.nkdraw.ui.theme.NkVioletSoft

/**
 * Raíz de la interfaz. Orquesta el proceso de "Empezar":
 * selector de imágenes -> permiso de cámara -> pantalla de calco.
 */
@Composable
fun NkDrawApp(viewModel: NkDrawViewModel = viewModel()) {
    val context = LocalContext.current

    // El permiso se puede cambiar desde los ajustes del sistema: se vuelve a comprobar al reanudar.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshCameraPermission()
        onPauseOrDispose { }
    }

    val imagePicker = rememberImagePicker(onResult = viewModel::onImagePicked)

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val canAskAgain = context.findActivity()
            ?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ?: false
        viewModel.onCameraPermissionResult(granted, canAskAgain)
    }

    // Imagen lista: si falta el permiso se solicita; si ya está concedido se abre el calco.
    LaunchedEffect(viewModel.phase) {
        if (viewModel.phase == SessionPhase.NeedsPermission) {
            if (context.hasCameraPermission()) {
                viewModel.activateSession()
            } else {
                viewModel.onPermissionRequestStarted()
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // El usuario concedió el permiso desde los ajustes del sistema y volvió a la app.
    LaunchedEffect(viewModel.cameraPermissionGranted, viewModel.phase) {
        if (viewModel.phase == SessionPhase.PermissionDenied && viewModel.cameraPermissionGranted) {
            viewModel.activateSession()
        }
    }

    when (viewModel.screen) {
        AppScreen.Trace -> TraceScreen(
            state = viewModel.trace,
            onFinish = viewModel::finishSession,
        )

        AppScreen.Home, AppScreen.Settings -> {
            BackHandler(enabled = viewModel.screen == AppScreen.Settings) {
                viewModel.navigateTo(AppScreen.Home)
            }
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NkDrawNavigationBar(
                        current = viewModel.screen,
                        onNavigate = viewModel::navigateTo,
                    )
                },
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                if (viewModel.screen == AppScreen.Home) {
                    HomeScreen(
                        isBusy = viewModel.phase != SessionPhase.Idle,
                        onStart = imagePicker::launch,
                        modifier = contentModifier,
                    )
                } else {
                    SettingsScreen(
                        cameraPermissionGranted = viewModel.cameraPermissionGranted,
                        modifier = contentModifier,
                    )
                }
            }
        }
    }

    if (viewModel.phase == SessionPhase.PermissionDenied) {
        CameraPermissionDialog(
            canRetry = viewModel.canAskCameraPermissionAgain,
            onRetry = {
                viewModel.onPermissionRequestStarted()
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onOpenSettings = { context.openAppSettings() },
            onCancel = viewModel::cancelSession,
        )
    }

    if (viewModel.showImageError) {
        ImageErrorDialog(onDismiss = viewModel::dismissImageError)
    }
}

/** Barra inferior con Inicio y Configuración; la sección activa se distingue visualmente. */
@Composable
private fun NkDrawNavigationBar(
    current: AppScreen,
    onNavigate: (AppScreen) -> Unit,
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = NkVioletSoft,
        selectedTextColor = NkVioletSoft,
        indicatorColor = NkVioletDeep,
        unselectedIconColor = NkTextMuted,
        unselectedTextColor = NkTextMuted,
    )
    NavigationBar {
        NavigationBarItem(
            selected = current == AppScreen.Home,
            onClick = { onNavigate(AppScreen.Home) },
            icon = { Icon(painterResource(R.drawable.ic_home), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = itemColors,
        )
        NavigationBarItem(
            selected = current == AppScreen.Settings,
            onClick = { onNavigate(AppScreen.Settings) },
            icon = { Icon(painterResource(R.drawable.ic_settings), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = itemColors,
        )
    }
}
