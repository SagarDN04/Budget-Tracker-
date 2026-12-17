package com.example.solospend.ui.theme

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

val PrimaryDeep = Color(0xFF0A4D68)
val PrimaryMid = Color(0xFF1A6B8C)
val PrimaryLight = Color(0xFF2E8B9A)
val AccentTurquoise = Color(0xFF4AB8C2)
val AccentSage = Color(0xFF7AB8A3)

private val DarkColorScheme = darkColorScheme(
    primary = AccentTurquoise,
    secondary = AccentSage,
    tertiary = PrimaryLight,
    background = Color(0xFF050505),
    surface = Color(0xFF0A0A0A)
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryDeep,
    secondary = PrimaryMid,
    tertiary = PrimaryLight
)

@Composable
fun SoloSpendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
