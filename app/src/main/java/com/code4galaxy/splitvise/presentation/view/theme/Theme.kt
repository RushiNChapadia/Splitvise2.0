package com.code4galaxy.splitvise.presentation.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ------------------------------------------------------------
// DARK THEME COLOR SCHEME
// ------------------------------------------------------------
private val DarkColorScheme = darkColorScheme(
    // BRAND COLORS
    primary = PrimaryGreen500,
    onPrimary = Color.Black,
    primaryContainer = PrimaryGreen700,
    onPrimaryContainer = Color.White,

    secondary = SecondaryYellow500,
    onSecondary = Color.Black,
    secondaryContainer = SecondaryYellow700,
    onSecondaryContainer = Color.White,

    tertiary = PrimaryGreen300,
    onTertiary = Color.Black,
    tertiaryContainer = PrimaryGreen700,
    onTertiaryContainer = Color.White,

    // BACKGROUND & SURFACES
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,

    // BORDERS / OUTLINE
    outline = DarkBorder,

    // ERROR
    error = ErrorRed,
    onError = Color.Black,
    errorContainer = ErrorRed,
    onErrorContainer = Color.White
)


// ------------------------------------------------------------
// LIGHT THEME COLOR SCHEME
// ------------------------------------------------------------
private val LightColorScheme = lightColorScheme(
    // BRAND COLORS
    primary = PrimaryGreen500,
    onPrimary = Color.White,
    primaryContainer = PrimaryGreen300,
    onPrimaryContainer = Color.Black,

    secondary = SecondaryYellow500,
    onSecondary = Color.Black,
    secondaryContainer = SecondaryYellow300,
    onSecondaryContainer = Color.Black,

    tertiary = PrimaryGreen300,
    onTertiary = Color.Black,
    tertiaryContainer = PrimaryGreen500.copy(alpha = 0.2f),
    onTertiaryContainer = Color.Black,

    // BACKGROUND & SURFACES
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,

    // BORDER / OUTLINE
    outline = LightBorder,

    // ERROR
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRed.copy(alpha = 0.15f),
    onErrorContainer = Color.Black
)


// ------------------------------------------------------------
// THEME WRAPPER
// ------------------------------------------------------------
@Composable
fun SplitViseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CustomTypography,
        content = content
    )
}
