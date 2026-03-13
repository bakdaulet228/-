package com.example.languagelearner.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme()

// Небольшая "ocean"-палитра поверх стандартной светлой
private val OceanColors: ColorScheme = LightColors.copy(
    primary = Color(0xFF006494),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0F4C75),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF3282B8),
    onSecondary = Color.White,
)

val LocalFontScale = staticCompositionLocalOf { 1.0f }

@Composable
fun LanguageLearnerTheme(
    theme: String,
    fontScale: Float,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when (theme) {
        "light" -> LightColors
        "dark" -> DarkColors
        "ocean" -> OceanColors
        "system" -> if (systemDark) DarkColors else LightColors
        else -> if (systemDark) DarkColors else LightColors
    }

    CompositionLocalProvider(LocalFontScale provides fontScale.coerceIn(0.8f, 1.4f)) {
        MaterialTheme(
            colorScheme = colors,
            typography = MaterialTheme.typography,
            content = content,
        )
    }
}

