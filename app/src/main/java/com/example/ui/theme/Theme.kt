package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CelestialDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = MidnightCosmos,
    primaryContainer = GoldDeepContainer,
    onPrimaryContainer = SoftGoldTint,
    secondary = EmeraldTeal,
    onSecondary = MidnightCosmos,
    secondaryContainer = DeepEmeraldContainer,
    onSecondaryContainer = Color(0xFFB7F4E1),
    tertiary = CelestialAzure,
    onTertiary = MidnightCosmos,
    background = MidnightCosmos,
    onBackground = IvoryText,
    surface = DeepAstrolabeNavy,
    onSurface = IvoryText,
    surfaceVariant = ElevatedCosmosSurface,
    onSurfaceVariant = MutedCelestialText,
    surfaceContainerLowest = MidnightCosmos,
    surfaceContainerLow = DeepAstrolabeNavy,
    surfaceContainer = ElevatedCosmosSurface,
    surfaceContainerHigh = HighestCosmosSurface,
    outline = SubtleCosmosBorder,
    outlineVariant = SubtleCosmosBorder,
    error = CrimsonRose
)

private val ManuscriptLightColorScheme = lightColorScheme(
    primary = RoyalEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = Color(0xFF063B2C),
    secondary = AntiqueBronze,
    onSecondary = Color.White,
    secondaryContainer = BronzeLightContainer,
    onSecondaryContainer = Color(0xFF442E04),
    tertiary = Color(0xFF1F5D99),
    onTertiary = Color.White,
    background = ManuscriptCream,
    onBackground = InkCharcoal,
    surface = ManuscriptCard,
    onSurface = InkCharcoal,
    surfaceVariant = ManuscriptElevated,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ManuscriptCream,
    surfaceContainer = ManuscriptCard,
    surfaceContainerHigh = ManuscriptElevated,
    outline = ManuscriptBorder,
    outlineVariant = ManuscriptBorder,
    error = Color(0xFFB3261E)
)

val NoorFalakShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NoorFalakTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CelestialDarkColorScheme else ManuscriptLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NoorFalakTypography,
        shapes = NoorFalakShapes,
        content = content
    )
}
