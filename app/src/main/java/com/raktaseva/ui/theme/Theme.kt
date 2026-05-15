package com.raktaseva.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryRed = Color(0xFFD32F2F)
val PrimaryRedDark = Color(0xFFB71C1C)
val PrimaryRedLight = Color(0xFFEF5350)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF5F5F5)
val DarkGray = Color(0xFF424242)
val Green = Color(0xFF4CAF50)
val Orange = Color(0xFFFF9800)
val BackgroundWhite = Color(0xFFFFFBFE)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRed,
    onPrimary = White,
    primaryContainer = PrimaryRedLight,
    secondary = Green,
    background = BackgroundWhite,
    surface = White,
    onBackground = DarkGray,
    onSurface = DarkGray,
    error = Color(0xFFB00020)
)

@Composable
fun RaktaSevaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}
