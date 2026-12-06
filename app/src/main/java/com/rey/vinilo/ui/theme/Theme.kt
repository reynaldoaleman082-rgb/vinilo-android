package com.rey.vinilo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/// Naranja de Vinilo: el mismo acento de la app de iOS, adaptado a claro y
/// oscuro.
val ViniloOrange = Color(0xFFC2410C)
val ViniloOrangeDark = Color(0xFFFF9A6B)

private val LightColors = lightColorScheme(
    primary = ViniloOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCB),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = Color(0xFF6B5E55),
    onSecondary = Color.White,
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFEFE7DF),
    onSurfaceVariant = Color(0xFF4A4540),
    outline = Color(0xFF7D746C)
)

private val DarkColors = darkColorScheme(
    primary = ViniloOrangeDark,
    onPrimary = Color(0xFF552000),
    primaryContainer = Color(0xFF7A2E0A),
    onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = Color(0xFFD6C3B7),
    onSecondary = Color(0xFF3B2E26),
    background = Color(0xFF0D0B0A),
    onBackground = Color(0xFFEDE0D8),
    surface = Color(0xFF0D0B0A),
    onSurface = Color(0xFFEDE0D8),
    surfaceVariant = Color(0xFF2A2522),
    onSurfaceVariant = Color(0xFFC9BFB7),
    outline = Color(0xFF93877E)
)

/// Tema de la app. Sigue el modo claro/oscuro del sistema, sin color dinámico:
/// el naranja de Vinilo es la identidad.
@Composable
fun ViniloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
