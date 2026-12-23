package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SafariGreen,
    onPrimary = Color.White,
    primaryContainer = SafariGreenBright,
    onPrimaryContainer = DeepJungle,
    secondary = WoodBrown,
    onSecondary = Color.White,
    secondaryContainer = SafariSand,
    onSecondaryContainer = BarkBrown,
    tertiary = SunAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECB3),
    onTertiaryContainer = BarkBrown,
    background = SafariCream,
    onBackground = BarkBrown,
    surface = Color(0xFFFFFBF2),
    onSurface = BarkBrown,
    surfaceVariant = SafariSand,
    onSurfaceVariant = WoodBrown,
    outline = WoodBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = SafariGreenBright,
    onPrimary = DeepJungle,
    primaryContainer = SafariGreenDeep,
    onPrimaryContainer = Color.White,
    secondary = SunAmber,
    onSecondary = BarkBrown,
    secondaryContainer = NightCard,
    onSecondaryContainer = NightCream,
    tertiary = LagoonLight,
    onTertiary = NightCanopy,
    background = NightCanopy,
    onBackground = NightCream,
    surface = NightBark,
    onSurface = NightCream,
    surfaceVariant = NightCard,
    onSurfaceVariant = Color(0xFFD0C4A8),
    outline = Color(0xFF7D9E7A)
)

val SafariShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp)
)

@Composable
fun SoundSafariTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SafariTypography,
        shapes = SafariShapes,
        content = content
    )
}
