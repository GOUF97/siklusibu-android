package id.siklusibu.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarmLightColors = lightColorScheme(
    primary = Color(0xFF70263B),
    onPrimary = Color.White,
    secondary = Color(0xFF60434A),
    onSecondary = Color.White,
    background = Color(0xFFFFF9F6),
    onBackground = Color(0xFF271A1E),
    surface = Color(0xFFFFF9F6),
    onSurface = Color(0xFF271A1E),
    error = Color(0xFF8C1D18),
    onError = Color.White,
)

private val WarmDarkColors = darkColorScheme(
    primary = Color(0xFFFFB1C2),
    onPrimary = Color(0xFF481022),
    secondary = Color(0xFFE4BDC5),
    onSecondary = Color(0xFF3E292E),
    background = Color(0xFF1D1115),
    onBackground = Color(0xFFF4DEE3),
    surface = Color(0xFF1D1115),
    onSurface = Color(0xFFF4DEE3),
)

@Composable
fun SiklusIbuTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) WarmDarkColors else WarmLightColors
    MaterialTheme(colorScheme = colors, content = content)
}
