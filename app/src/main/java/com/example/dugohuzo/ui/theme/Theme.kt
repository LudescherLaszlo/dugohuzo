package com.example.dugohuzo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.example.dugohuzo.viewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController


private val DarkColorPalette = darkColors(
    background = Cyan900,
    surface = Tenger,
    onSurface = White,
    primary = Grey900,
    onPrimary = White,
    secondary = Grey50
)

private val LightColorPalette = lightColors(
    background = Green100,
    surface = Homok,
    onSurface = Grey900,
    primary = Grey50,
    onPrimary = Grey900,
    secondary = Tenger2
)

@Composable
fun DugohuzoTheme( content: @Composable () -> Unit) {

    val darkTheme = viewModel.darkMode.collectAsState()
    val systemUiController = rememberSystemUiController()
    systemUiController.setSystemBarsColor(
        color = StatusBarColor
    )
    val colors = if (darkTheme.value) {
        DarkColorPalette
    } else {
        LightColorPalette
    }
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialTheme(
            colors = colors,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}