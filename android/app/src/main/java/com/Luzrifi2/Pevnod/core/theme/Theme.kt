package com.Luzrifi2.Pevnod.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LabColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = TextPrimary,
    primaryContainer = AccentPrimaryDeep,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = BgDeep,
    secondaryContainer = SurfaceAlt,
    onSecondaryContainer = TextSecondary,
    tertiary = AccentTertiary,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = SurfaceHud,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = LockTint,
    outlineVariant = TrackIdle,
    error = AccentPrimaryEdge,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LabColorScheme,
        typography = AppTypography,
        content = content
    )
}
