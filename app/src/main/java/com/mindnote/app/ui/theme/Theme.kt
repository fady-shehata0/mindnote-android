package com.mindnote.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mindnote.app.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF175C5B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9E3DF),
    onPrimaryContainer = Color(0xFF102B2B),
    secondary = Color(0xFF7A4D00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDFA8),
    onSecondaryContainer = Color(0xFF3A2400),
    background = Color(0xFFFFFBF5),
    onBackground = Color(0xFF231F1A),
    surface = Color(0xFFFFFBF5),
    onSurface = Color(0xFF231F1A),
    surfaceVariant = Color(0xFFE8E1D8),
    onSurfaceVariant = Color(0xFF4B463F),
    outline = Color(0xFF7B756D)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CD5CF),
    onPrimary = Color(0xFF003735),
    primaryContainer = Color(0xFF0C4644),
    onPrimaryContainer = Color(0xFFB9E3DF),
    secondary = Color(0xFFFFBA65),
    onSecondary = Color(0xFF412C00),
    secondaryContainer = Color(0xFF5C4100),
    onSecondaryContainer = Color(0xFFFFDFA8),
    background = Color(0xFF171411),
    onBackground = Color(0xFFECE5DC),
    surface = Color(0xFF171411),
    onSurface = Color(0xFFECE5DC),
    surfaceVariant = Color(0xFF4B463F),
    onSurfaceVariant = Color(0xFFCDC5BC),
    outline = Color(0xFF968F86)
)

@Composable
fun MindNoteTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
