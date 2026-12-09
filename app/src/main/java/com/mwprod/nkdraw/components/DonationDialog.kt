package com.mwprod.nkdraw.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.mwprod.nkdraw.R

/** Alias de donación. Debe respetarse exactamente su escritura. */
const val DONATION_ALIAS = "mw.prod"

/**
 * Ventana exclusivamente informativa: muestra el mensaje y el alias.
 * No hay cobros, transferencias ni integraciones financieras.
 */
@Composable
fun DonationDialog(onDismiss: () -> Unit) {
    val message = stringResource(R.string.donation_message, DONATION_ALIAS)
    val accent = MaterialTheme.colorScheme.primary

    val styledMessage = remember(message, accent) {
        buildAnnotatedString {
            append(message)
            val start = message.indexOf(DONATION_ALIAS)
            if (start >= 0) {
                addStyle(
                    SpanStyle(color = accent, fontWeight = FontWeight.Bold),
                    start,
                    start + DONATION_ALIAS.length,
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text = styledMessage, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
