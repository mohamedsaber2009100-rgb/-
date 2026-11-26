package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.model.NoorColorPalette
import com.example.model.NoorFontScale
import com.example.model.NoorThemeMode

@Composable
fun NoorTheme(
    themeMode: NoorThemeMode = NoorThemeMode.SYSTEM,
    colorPalette: NoorColorPalette = NoorColorPalette.EMERALD,
    fontScale: NoorFontScale = NoorFontScale.MEDIUM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        NoorThemeMode.SYSTEM -> isSystemInDarkTheme()
        NoorThemeMode.LIGHT -> false
        NoorThemeMode.DARK -> true
    }

    val colorScheme = when (colorPalette) {
        NoorColorPalette.EMERALD ->
            if (isDark) NoorEmeraldDarkColorScheme else NoorEmeraldLightColorScheme
        NoorColorPalette.TURQUOISE ->
            if (isDark) NoorTurquoiseDarkColorScheme else NoorTurquoiseLightColorScheme
        NoorColorPalette.GOLD ->
            if (isDark) NoorGoldDarkColorScheme else NoorGoldLightColorScheme
    }

    val typography = remember(fontScale) {
        createNoorTypography(fontScale.scaleFactor)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
