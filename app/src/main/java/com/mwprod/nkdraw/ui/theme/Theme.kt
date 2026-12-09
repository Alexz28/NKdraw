package com.mwprod.nkdraw.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NkDarkColorScheme = darkColorScheme(
    primary = NkViolet,
    onPrimary = NkOnViolet,
    primaryContainer = NkVioletDeep,
    onPrimaryContainer = NkVioletSoft,
    secondary = NkVioletMid,
    onSecondary = NkTextPrimary,
    secondaryContainer = NkVioletDeep,
    onSecondaryContainer = NkVioletSoft,
    background = NkBlack,
    onBackground = NkTextPrimary,
    surface = NkSurface,
    onSurface = NkTextPrimary,
    surfaceVariant = NkSurfaceHigh,
    onSurfaceVariant = NkTextMuted,
    surfaceContainerLowest = NkBlack,
    surfaceContainerLow = NkSurface,
    surfaceContainer = NkSurface,
    surfaceContainerHigh = NkSurfaceHigh,
    surfaceContainerHighest = NkSurfaceHighest,
    outline = NkOutline,
    outlineVariant = NkOutline,
    error = NkRed,
    onError = NkOnViolet,
)

/** NKdraw usa siempre el tema oscuro: es el que mejor deja ver el papel y la imagen al calcar. */
@Composable
fun NkDrawTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NkDarkColorScheme,
        typography = NkTypography,
        content = content,
    )
}
