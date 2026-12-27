package com.burpdroid.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BurpDroidDarkColors = darkColorScheme(
    primary = PrimaryCyan,
    onPrimary = DarkBackground,
    primaryContainer = PrimaryCyanDark,
    onPrimaryContainer = TextPrimary,
    secondary = SecondaryGreen,
    onSecondary = DarkBackground,
    tertiary = InfoBlue,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = TextPrimary
)

@Composable
fun BurpDroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BurpDroidDarkColors,
        typography = BurpDroidTypography,
        content = content
    )
}
