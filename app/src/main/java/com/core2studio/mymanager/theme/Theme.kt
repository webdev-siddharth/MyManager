package com.core2studio.mymanager.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MyManagerColorScheme = lightColorScheme(
    primary = HeartwoodPrimary,
    onPrimary = White,
    primaryContainer = HeartwoodPrimaryContainer,
    onPrimaryContainer = HeartwoodTextPrimary,
    secondary = HeartwoodSecondary,
    onSecondary = White,
    secondaryContainer = HeartwoodSecondaryContainer,
    onSecondaryContainer = HeartwoodOnSecondaryContainer,
    tertiary = HeartwoodTertiary,
    onTertiary = White,
    background = HeartwoodBackground,
    onBackground = HeartwoodTextPrimary,
    surface = HeartwoodSurface,
    onSurface = HeartwoodTextPrimary,
    surfaceVariant = HeartwoodSurface,
    onSurfaceVariant = HeartwoodTextMuted,
    surfaceContainerLowest = HeartwoodSurfaceContainerLowest,
    surfaceContainerLow = HeartwoodSurfaceContainerLow,
    surfaceContainer = HeartwoodSurfaceContainerLow,
    surfaceContainerHigh = HeartwoodSurfaceContainerHigh,
    surfaceContainerHighest = HeartwoodSurfaceContainerHighest,
    error = ErrorRed,
    onError = White,
    outline = HeartwoodBorder,
    outlineVariant = HeartwoodTextMuted,
    inverseSurface = HeartwoodTextPrimary,
    inverseOnSurface = HeartwoodDarkTextPrimary,
    inversePrimary = HeartwoodInversePrimary
)

private val MyManagerDarkColorScheme = darkColorScheme(
    primary = HeartwoodDarkPrimary,
    onPrimary = HeartwoodDarkBackground,
    primaryContainer = HeartwoodDarkPrimaryContainer,
    onPrimaryContainer = HeartwoodDarkOnPrimaryContainer,
    secondary = HeartwoodDarkSecondary,
    onSecondary = HeartwoodDarkBackground,
    secondaryContainer = HeartwoodDarkSecondaryContainer,
    onSecondaryContainer = HeartwoodDarkOnSecondaryContainer,
    tertiary = HeartwoodDarkPrimary,
    onTertiary = HeartwoodDarkBackground,
    background = HeartwoodDarkBackground,
    onBackground = HeartwoodDarkTextPrimary,
    surface = HeartwoodDarkSurface,
    onSurface = HeartwoodDarkTextPrimary,
    surfaceVariant = HeartwoodDarkSurface,
    onSurfaceVariant = HeartwoodDarkTextMuted,
    surfaceContainerLowest = HeartwoodDarkSurfaceContainerLowest,
    surfaceContainerLow = HeartwoodDarkSurfaceContainerLow,
    surfaceContainer = HeartwoodDarkSurface,
    surfaceContainerHigh = HeartwoodDarkSurfaceContainerHigh,
    surfaceContainerHighest = HeartwoodDarkSurfaceContainerHighest,
    error = DarkError,
    onError = White,
    outline = HeartwoodDarkBorder,
    outlineVariant = HeartwoodDarkTextMuted,
    inverseSurface = HeartwoodDarkTextPrimary,
    inverseOnSurface = HeartwoodTextPrimary,
    inversePrimary = HeartwoodPrimary
)

private val MyManagerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun MyManagerTheme(
    themeMode: Int = 0,
    content: @Composable () -> Unit
) {
    val isDark = if (themeMode == 0) isSystemInDarkTheme() else themeMode == 2
    val colorScheme = if (isDark) MyManagerDarkColorScheme else MyManagerColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = MyManagerShapes,
        typography = Typography,
        content = content
    )
}
