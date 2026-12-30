package com.saralhome.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B1220)
val SurfaceDark = Color(0xFF151F32)
val SurfaceElevated = Color(0xFF1E2B44)
val BorderSubtle = Color(0xFF2D3F5E)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFCBD5E1)
val TextMuted = Color(0xFF94A3B8)
val AccentGreen = Color(0xFF22C55E)
val AccentAmber = Color(0xFFF59E0B)
val AccentRed = Color(0xFFEF4444)
val AccentBlue = Color(0xFF3B82F6)

private val SaralColorScheme = darkColorScheme(
    primary = AccentGreen,
    onPrimary = Color.Black,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = AccentRed,
    onError = Color.White,
    outline = BorderSubtle
)

@Composable
fun SaralHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SaralColorScheme,
        content = content
    )
}
