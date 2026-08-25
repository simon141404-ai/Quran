package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = IslamicGoldAccent,
    onPrimary = IslamicEmeraldDark,
    primaryContainer = IslamicEmeraldDark,
    onPrimaryContainer = IslamicGoldLight,
    secondary = IslamicEmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = IslamicSurfaceVariantDark,
    onSecondaryContainer = IslamicOnSurfaceDark,
    tertiary = IslamicGold,
    onTertiary = Color.Black,
    background = IslamicBackgroundDark,
    onBackground = IslamicOnSurfaceDark,
    surface = IslamicSurfaceDark,
    onSurface = IslamicOnSurfaceDark,
    surfaceVariant = IslamicSurfaceVariantDark,
    onSurfaceVariant = IslamicTextSecondaryDark,
    outline = IslamicBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = IslamicEmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = IslamicEmeraldContainer,
    onPrimaryContainer = IslamicOnEmeraldContainer,
    secondary = IslamicGoldDark,
    onSecondary = Color.White,
    secondaryContainer = IslamicGoldLight,
    onSecondaryContainer = IslamicGoldDark,
    tertiary = IslamicGold,
    onTertiary = Color.White,
    background = IslamicBackgroundLight,
    onBackground = IslamicOnSurfaceLight,
    surface = IslamicSurfaceLight,
    onSurface = IslamicOnSurfaceLight,
    surfaceVariant = IslamicSurfaceVariantLight,
    onSurfaceVariant = IslamicTextSecondaryLight,
    outline = IslamicBorderLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve Islamic branding palette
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
