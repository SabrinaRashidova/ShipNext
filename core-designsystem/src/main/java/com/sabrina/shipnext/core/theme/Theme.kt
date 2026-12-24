package com.sabrina.shipnext.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DispatchColors = lightColorScheme(
    primary = ShipNextPrimary,
    onPrimary = Color.White,
    primaryContainer = ShipNextSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = ShipNextSecondary,
    onSecondary = Color.White,
    background = ShipNextBackground,
    onBackground = TextPrimary,
    surface = ShipNextSurface,
    onSurface = TextPrimary,
    surfaceVariant = ShipNextSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ShipNextCardBorder,
    error = ShipNextError,
    onError = Color.White
)

@Composable
fun ShipNextTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = DispatchColors, typography = ShipNextTypography, content = content)
}
