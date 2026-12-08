package com.example.temizgaleri.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OledLuxuryColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = OledBlack,
    primaryContainer = ChampagneGoldDim,
    onPrimaryContainer = ChampagneGold,
    secondary = EmeraldSafe,
    onSecondary = OledBlack,
    secondaryContainer = EmeraldSafeDim,
    onSecondaryContainer = EmeraldSafe,
    tertiary = CoralDelete,
    onTertiary = OledBlack,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = OledSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassCard,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = CoralDelete,
    onError = OledBlack
)

@Composable
fun TemizGaleriTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OledLuxuryColorScheme,
        typography = Typography,
        content = content
    )
}
