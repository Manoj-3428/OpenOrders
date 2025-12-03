package com.example.openorders.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Blue70,
    onPrimary = TextOnBlue,
    primaryContainer = Blue80,
    onPrimaryContainer = TextPrimary,
    secondary = Cyan60,
    onSecondary = TextOnBlue,
    secondaryContainer = Cyan80,
    onSecondaryContainer = TextPrimary,
    tertiary = LightBlue60,
    onTertiary = TextOnBlue,
    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFE0E0E0),
    surface = Color(0xFF2A2A2A),
    onSurface = Color(0xFFE0E0E0),
    surfaceVariant = Color(0xFF3A3A3A),
    onSurfaceVariant = Color(0xFFB0B0B0),
    error = Color(0xFFCF6679),
    onError = TextOnBlue
)

private val LightColorScheme = lightColorScheme(
    primary = Blue60,
    onPrimary = TextOnBlue,
    primaryContainer = LightBlue80,
    onPrimaryContainer = Blue40,
    secondary = Cyan60,
    onSecondary = TextOnBlue,
    secondaryContainer = Cyan80,
    onSecondaryContainer = Cyan40,
    tertiary = LightBlue50,
    onTertiary = TextOnBlue,
    background = BackgroundBlue,
    onBackground = TextPrimary,
    surface = CardBlue,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceBlue,
    onSurfaceVariant = TextSecondary,
    error = Color(0xFFB00020),
    onError = TextOnBlue,
    outline = Color(0xFFBDBDBD),
    outlineVariant = Color(0xFFE0E0E0)
)

@Composable
fun OpenOrdersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disabled to use our custom blue theme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
