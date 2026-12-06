package com.rey.vinilo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/// Naranja de Vinilo: el mismo acento de la app de iOS.
val ViniloOrange = Color(0xFFC2410C)
val ViniloOrangeDark = Color(0xFFFF9A6B)

/// Colores del sistema de iOS.
val IosSecondaryLabel = Color(0xFF8E8E93)
val IosSeparatorLight = Color(0xFFC6C6C8)
val IosSeparatorDark = Color(0xFF38383A)
val IosGray6Light = Color(0xFFF2F2F7)
val IosGray6Dark = Color(0xFF1C1C1E)

private val LightColors = lightColorScheme(
    primary = ViniloOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5D8),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = IosSecondaryLabel,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = IosGray6Light,
    onSurfaceVariant = IosSecondaryLabel,
    outline = IosSeparatorLight,
    error = Color(0xFFFF3B30),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = ViniloOrangeDark,
    onPrimary = Color(0xFF3A1200),
    primaryContainer = Color(0xFF5C2008),
    onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = IosSecondaryLabel,
    onSecondary = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = IosGray6Dark,
    onSurfaceVariant = IosSecondaryLabel,
    outline = IosSeparatorDark,
    error = Color(0xFFFF453A),
    onError = Color.White
)

/// Tipografía con los tamaños y pesos de iOS.
private val ViniloTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 34.sp,
        lineHeight = 41.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 13.sp)
)

/// Fondo de una pantalla agrupada (Ajustes).
@Composable
fun iosGroupedBackground(): Color =
    if (isSystemInDarkTheme()) Color.Black else IosGray6Light

/// Fondo de una tarjeta dentro de una pantalla agrupada.
@Composable
fun iosCardBackground(): Color =
    if (isSystemInDarkTheme()) IosGray6Dark else Color.White

@Composable
fun ViniloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ViniloTypography,
        content = content
    )
}
