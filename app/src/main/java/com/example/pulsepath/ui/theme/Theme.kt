 package com.example.pulsepath.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PulseGreenDark,
    onPrimary = OnPulseGreenDark,
    primaryContainer = PulseGreenContainerDark,
    onPrimaryContainer = OnPulseGreenContainerDark,
    secondary = PulseBlueDark,
    secondaryContainer = PulseBlueContainerDark,
    background = PulseBackgroundDark,
    surface = PulseSurfaceDark,
    onSurface = PulseOnSurfaceDark,
    outline = PulseOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PulseGreen,
    onPrimary = OnPulseGreen,
    primaryContainer = PulseGreenContainer,
    onPrimaryContainer = OnPulseGreenContainer,
    secondary = PulseBlue,
    secondaryContainer = PulseBlueContainer,
    background = PulseBackground,
    surface = PulseSurface,
    onSurface = PulseOnSurface,
    outline = PulseOutline
)

@Composable
fun A206208_GUOHAIPING_Norizal_Lab05Theme(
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
