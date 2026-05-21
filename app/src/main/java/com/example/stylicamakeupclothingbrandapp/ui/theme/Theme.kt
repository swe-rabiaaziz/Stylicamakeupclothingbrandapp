package com.example.stylicamakeupclothingbrandapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = YellowAccent,
    onPrimary = AppBlack,
    secondary = DarkBrown,
    onSecondary = AppWhite,
    background = BackgroundBrown,
    onBackground = AppBlack,
    surface = AppWhite,
    onSurface = AppBlack,
    error = RedAccent,
    onError = AppWhite
)

@Composable
fun StylicaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        content = content
    )
}