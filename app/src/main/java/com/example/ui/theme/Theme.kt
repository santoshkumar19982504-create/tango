package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MelaDarkColorScheme = darkColorScheme(
    primary = RaniMagenta,
    onPrimary = TextPrimary,
    primaryContainer = RaniMagentaDeep,
    onPrimaryContainer = TextPrimary,
    secondary = MarigoldSaffron,
    onSecondary = NightVoid,
    secondaryContainer = MarigoldDeep,
    onSecondaryContainer = FestiveGold,
    tertiary = PeacockTeal,
    onTertiary = NightVoid,
    tertiaryContainer = PeacockTealDeep,
    onTertiaryContainer = PeacockTeal,
    background = NightVoid,
    onBackground = TextPrimary,
    surface = NightStage,
    onSurface = TextPrimary,
    surfaceVariant = NightCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NightVoid,
    surfaceContainerLow = NightStage,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightCardElevated,
    surfaceContainerHighest = NightOutlineSubtle,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
    error = LiveCrimson,
    onError = TextPrimary,
)

private val MelaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MelaLiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MelaDarkColorScheme,
        typography = MelaTypography,
        shapes = MelaShapes,
        content = content,
    )
}
