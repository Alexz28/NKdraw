package com.mwprod.nkdraw.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mwprod.nkdraw.R

/** Confirmación al pulsar "Finalizar" (o el botón atrás) durante un calco. */
@Composable
fun FinishSessionDialog(
    onKeepDrawing: () -> Unit,
    onFinish: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeepDrawing,
        text = { Text(stringResource(R.string.finish_dialog_message)) },
        dismissButton = {
            TextButton(onClick = onKeepDrawing) { Text(stringResource(R.string.finish_keep_drawing)) }
        },
        confirmButton = {
            TextButton(onClick = onFinish) { Text(stringResource(R.string.finish_confirm)) }
        },
    )
}

/**
 * Explica por qué hace falta la cámara. Si el sistema todavía permite volver a preguntar se ofrece
 * "Reintentar"; si el usuario marcó "no volver a preguntar", se ofrece abrir los ajustes.
 */
@Composable
fun CameraPermissionDialog(
    canRetry: Boolean,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.permission_title)) },
        text = {
            Text(
                stringResource(
                    if (canRetry) R.string.permission_rationale else R.string.permission_denied_settings,
                ),
            )
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.permission_cancel)) }
        },
        confirmButton = {
            if (canRetry) {
                TextButton(onClick = onRetry) { Text(stringResource(R.string.permission_retry)) }
            } else {
                TextButton(onClick = onOpenSettings) { Text(stringResource(R.string.permission_open_settings)) }
            }
        },
    )
}

/** Se muestra si la imagen elegida no se pudo leer. */
@Composable
fun ImageErrorDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.image_error_title)) },
        text = { Text(stringResource(R.string.image_error_message)) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accept)) }
        },
    )
}
