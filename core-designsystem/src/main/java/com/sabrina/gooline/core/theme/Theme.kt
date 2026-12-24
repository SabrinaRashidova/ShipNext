package com.sabrina.gooline.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DispatchColors = lightColorScheme(
    primary = GooLinePrimary,
    onPrimary = Color.White,
    primaryContainer = GooLineSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = GooLineSecondary,
    onSecondary = Color.White,
    background = GooLineBackground,
    onBackground = TextPrimary,
    surface = GooLineSurface,
    onSurface = TextPrimary,
    surfaceVariant = GooLineSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = GooLineCardBorder,
    error = GooLineError,
    onError = Color.White
)

@Composable
fun GooLineTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = DispatchColors, typography = GooLineTypography, content = content)
}
