package org3.sport.timemarker.v1.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Brand {
    val Navy = Color(0xFF0E2239)
    val Deep = Color(0xFF163A6B)
    val Blue = Color(0xFF2F6FDB)
    val Sky = Color(0xFF6CA0DC)
    val Ice = Color(0xFFE3EEFF)

    val heroGradient = Brush.linearGradient(listOf(Navy, Deep, Blue))
    val heroGradientPressed = Brush.linearGradient(listOf(Deep, Blue, Sky))
    val buttonGradient = Brush.horizontalGradient(listOf(Color(0xFF2563D8), Color(0xFF4C8DF6)))
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6FDB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E4FF),
    onPrimaryContainer = Color(0xFF001A43),
    secondary = Color(0xFF555F71),
    secondaryContainer = Color(0xFFD9E3F8),
    onSecondaryContainer = Color(0xFF121C2B),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE0E2EC),
    onSurfaceVariant = Color(0xFF44474F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    surfaceContainerHighest = Color(0xFFE1E2E8),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DB6FF),
    onPrimary = Color(0xFF002E6A),
    primaryContainer = Color(0xFF1C4A9A),
    onPrimaryContainer = Color(0xFFD8E4FF),
    secondary = Color(0xFFBDC7DC),
    secondaryContainer = Color(0xFF3E4759),
    onSecondaryContainer = Color(0xFFD9E3F8),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE1E2E9),
    surface = Color(0xFF0B1220),
    onSurface = Color(0xFFE1E2E9),
    surfaceVariant = Color(0xFF44474F),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceContainerLowest = Color(0xFF070D18),
    surfaceContainerLow = Color(0xFF121A2A),
    surfaceContainer = Color(0xFF172033),
    surfaceContainerHigh = Color(0xFF1E283C),
    surfaceContainerHighest = Color(0xFF263045),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474F),
    error = Color(0xFFFFB4AB),
)

/** Tabular figures keep digits from jumping around while the clock is running. */
val TabularNumbers = TextStyle(fontFeatureSettings = "tnum")

val ClockTextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Light,
    fontSize = 60.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum",
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun TimeMarkerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        shapes = AppShapes,
        content = content,
    )
}
