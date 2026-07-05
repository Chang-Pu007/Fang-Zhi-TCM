package com.tcm.casebook.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Ochre,
    onPrimary = Color.White,
    primaryContainer = OchreLight,
    onPrimaryContainer = Ochre,
    secondary = OliveGreen,
    onSecondary = DarkText,
    background = RicePaper,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    error = WarningRed,
    onError = Color.White,
    outline = CardBorder
)

private val DarkColors = darkColorScheme(
    primary = OchreLight,
    onPrimary = DarkText,
    primaryContainer = Ochre,
    onPrimaryContainer = Color.White,
    secondary = OliveGreen,
    onSecondary = DarkText,
    background = DarkBackground,
    onBackground = DarkTextColor,
    surface = DarkSurface,
    onSurface = DarkTextColor,
    error = Color(0xFFFFB4A2),
    onError = Color.Black,
    outline = Color(0xFF4A6B75)
)

@Composable
fun CaseBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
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
