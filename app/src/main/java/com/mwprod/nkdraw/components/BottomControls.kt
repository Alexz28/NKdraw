package com.mwprod.nkdraw.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mwprod.nkdraw.R
import com.mwprod.nkdraw.state.MainMode
import com.mwprod.nkdraw.state.ScaleMode
import com.mwprod.nkdraw.ui.theme.NkOverlayPanel
import com.mwprod.nkdraw.ui.theme.NkTextMuted
import com.mwprod.nkdraw.ui.theme.NkTextPrimary
import com.mwprod.nkdraw.ui.theme.NkViolet
import com.mwprod.nkdraw.ui.theme.NkVioletDeep
import com.mwprod.nkdraw.ui.theme.NkVioletMid
import com.mwprod.nkdraw.ui.theme.NkVioletSoft
import kotlin.math.roundToInt

/**
 * Panel inferior de la pantalla de calco (capa 3).
 *
 * De arriba abajo: botón discreto para ocultar/mostrar, controles contextuales
 * (barra de opacidad o los tres modos de escala) y las dos opciones principales.
 * Es semitransparente para no tapar el papel ni la imagen.
 */
@Composable
fun BottomControls(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    mainMode: MainMode,
    onMainModeChange: (MainMode) -> Unit,
    scaleMode: ScaleMode,
    onScaleModeChange: (ScaleMode) -> Unit,
    opacity: Float,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PanelToggle(expanded = expanded, onClick = { onExpandedChange(!expanded) })

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Surface(
                color = NkOverlayPanel,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (mainMode) {
                        MainMode.Opacity -> OpacityControl(opacity = opacity, onOpacityChange = onOpacityChange)
                        MainMode.Scale -> ScaleSelector(selected = scaleMode, onSelected = onScaleModeChange)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ModeTab(
                            iconRes = R.drawable.ic_scale,
                            label = stringResource(R.string.mode_scale),
                            selected = mainMode == MainMode.Scale,
                            onClick = { onMainModeChange(MainMode.Scale) },
                            modifier = Modifier.weight(1f),
                        )
                        ModeTab(
                            iconRes = R.drawable.ic_opacity,
                            label = stringResource(R.string.mode_opacity),
                            selected = mainMode == MainMode.Opacity,
                            onClick = { onMainModeChange(MainMode.Opacity) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Con el panel oculto, el botón de "mostrar" queda por encima de la barra de navegación.
        if (!expanded) {
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun PanelToggle(expanded: Boolean, onClick: () -> Unit) {
    val description = stringResource(if (expanded) R.string.controls_hide else R.string.controls_show)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(NkOverlayPanel),
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .width(64.dp)
                .heightIn(min = 36.dp)
                .semantics { contentDescription = description },
        ) {
            Icon(
                painter = painterResource(if (expanded) R.drawable.ic_chevron_down else R.drawable.ic_chevron_up),
                contentDescription = null,
                tint = NkTextMuted,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun OpacityControl(opacity: Float, onOpacityChange: (Float) -> Unit) {
    val label = stringResource(R.string.opacity_label)
    val percent = (opacity * 100f).roundToInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Slider(
            value = opacity,
            onValueChange = onOpacityChange,
            valueRange = 0f..1f,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = label },
            colors = SliderDefaults.colors(
                thumbColor = NkViolet,
                activeTrackColor = NkVioletMid,
                inactiveTrackColor = NkVioletDeep,
            ),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.opacity_value, percent),
            color = NkTextPrimary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(44.dp),
        )
    }
}

@Composable
private fun ModeTab(
    @DrawableRes iconRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val contentColor = if (selected) NkVioletSoft else NkTextMuted

    Row(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(container)
            .then(if (selected) Modifier.border(1.dp, NkViolet, shape) else Modifier)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = label, color = contentColor, style = MaterialTheme.typography.labelLarge)
    }
}
