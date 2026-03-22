package com.chargelink.worker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Orange600,
    onPrimary = White,
    secondary = Gray100,
    onSecondary = Gray900,
    tertiary = Blue600,
    background = Gray50,
    onBackground = Gray900,
    surface = White,
    onSurface = Gray900,
    error = Red600,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = Orange600,
    onPrimary = White,
    secondary = Gray700,
    onSecondary = White,
    tertiary = Blue600,
    background = Gray900,
    onBackground = White,
    surface = Gray700,
    onSurface = White,
    error = Red600,
    onError = White
)

@Composable
fun ChargeLinkWorkerAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

