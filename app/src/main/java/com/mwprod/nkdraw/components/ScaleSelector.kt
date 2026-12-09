package com.mwprod.nkdraw.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mwprod.nkdraw.R
import com.mwprod.nkdraw.state.ScaleMode
import com.mwprod.nkdraw.ui.theme.NkTextMuted
import com.mwprod.nkdraw.ui.theme.NkViolet
import com.mwprod.nkdraw.ui.theme.NkVioletSoft

/** Tres modos de transformación independientes: Detallar, Cámara e Imagen. */
@Composable
fun ScaleSelector(
    selected: ScaleMode,
    onSelected: (ScaleMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScaleChip(R.string.scale_detail, selected == ScaleMode.Detail, { onSelected(ScaleMode.Detail) }, Modifier.weight(1f))
        ScaleChip(R.string.scale_camera, selected == ScaleMode.Camera, { onSelected(ScaleMode.Camera) }, Modifier.weight(1f))
        ScaleChip(R.string.scale_image, selected == ScaleMode.Image, { onSelected(ScaleMode.Image) }, Modifier.weight(1f))
    }
}

@Composable
private fun ScaleChip(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val borderColor = if (selected) NkViolet else MaterialTheme.colorScheme.outline
    val contentColor = if (selected) NkVioletSoft else NkTextMuted

    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(container)
            .border(1.dp, borderColor, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(labelRes),
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
