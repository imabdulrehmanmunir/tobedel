package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SoftHeartColor,
    onPrimary = Color.White,
    secondary = RomanticPink,
    onSecondary = CustomTextDark,
    tertiary = WarmPeach,
    onTertiary = CustomTextDark,
    background = CreamBackground,
    onBackground = CustomTextDark,
    surface = CutePink,
    onSurface = CustomTextDark,
)

// Since it's a romantic pastel theme made specifically with pinks and warm peaches,
// we will keep it consistently beautiful and eye-safe across both light and dark modes.
private val DarkColorScheme = lightColorScheme(
    primary = SoftHeartColor,
    onPrimary = Color.White,
    secondary = RomanticPink,
    onSecondary = CustomTextDark,
    tertiary = WarmPeach,
    onTertiary = CustomTextDark,
    background = CreamBackground,
    onBackground = CustomTextDark,
    surface = CutePink,
    onSurface = CustomTextDark,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
