package com.wearremote.wear.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import androidx.compose.runtime.Composable

object WearPalette {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF161A1D)
    val SurfaceElevated = Color(0xFF20262B)
    val Primary = Color(0xFF2DD4BF)
    val OnPrimary = Color(0xFF042F2E)
    val Amber = Color(0xFFF59E0B)
    val Error = Color(0xFFF87171)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val MutedBorder = Color(0xFF2C353D)
}

private val WearColors = Colors(
    primary = WearPalette.Primary,
    primaryVariant = Color(0xFF14B8A6),
    secondary = WearPalette.Amber,
    secondaryVariant = Color(0xFFD97706),
    background = WearPalette.Background,
    surface = WearPalette.Surface,
    error = WearPalette.Error,
    onPrimary = WearPalette.OnPrimary,
    onSecondary = Color.Black,
    onBackground = WearPalette.TextPrimary,
    onSurface = WearPalette.TextPrimary,
    onSurfaceVariant = WearPalette.TextSecondary,
    onError = Color.Black
)

@Composable
fun WearRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = WearColors,
        content = content
    )
}
