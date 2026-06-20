package com.fridgemate.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// CookHelp.ru inspired color palette - warm, food-friendly
val Primary = Color(0xFFE85D04)
val PrimaryDark = Color(0xFFD45103)
val PrimaryLight = Color(0xFFFF8A3D)
val Accent = Color(0xFF2D6A4F)
val AccentLight = Color(0xFF40916C)
val Surface = Color(0xFFFFFBF5)
val Background = Color(0xFFFFFFFF)
val CardBackground = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF6B6B6B)
val ExpiringWarning = Color(0xFFDC2626)
val ExpiringSoon = Color(0xFFF59E0B)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = TextPrimary,
    secondary = Accent,
    onSecondary = Color.White,
    surface = Surface,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    background = Background,
    onBackground = TextPrimary,
    error = ExpiringWarning,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = TextPrimary,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = AccentLight,
    onSecondary = TextPrimary,
    surface = Color(0xFF1A1A1A),
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFB0B0B0),
    background = Color(0xFF121212),
    onBackground = Color.White,
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Composable
fun FridgeMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Status bar appearance is handled by enableEdgeToEdge + per-screen insets; avoid opaque scrim.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
