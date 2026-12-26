package com.example.myapplication.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KinetixDarkColorScheme = darkColorScheme(
    primary = KinetixColors.PrimaryBlue,
    onPrimary = KinetixColors.TextPrimary,
    primaryContainer = KinetixColors.PrimaryBlue.copy(alpha = 0.22f),
    onPrimaryContainer = KinetixColors.BlueText,
    secondary = KinetixColors.Purple,
    onSecondary = KinetixColors.TextPrimary,
    secondaryContainer = KinetixColors.Purple.copy(alpha = 0.22f),
    onSecondaryContainer = KinetixColors.TextPrimary,
    tertiary = KinetixColors.Magenta,
    onTertiary = KinetixColors.TextPrimary,
    background = KinetixColors.Background,
    onBackground = KinetixColors.TextPrimary,
    surface = KinetixColors.Surface,
    onSurface = KinetixColors.TextPrimary,
    surfaceVariant = KinetixColors.Card,
    onSurfaceVariant = KinetixColors.TextMuted,
    outline = KinetixColors.BorderStrong,
    outlineVariant = KinetixColors.BorderSubtle,
    error = KinetixColors.Error,
    onError = KinetixColors.Background,
)

private val KinetixMaterialShapes = Shapes(
    small = KinetixShapes.Button,
    medium = KinetixShapes.Card,
    large = KinetixShapes.CardLarge,
)

@Composable
fun KinetixTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KinetixDarkColorScheme,
        typography = KinetixTypography,
        shapes = KinetixMaterialShapes,
        content = content,
    )
}
