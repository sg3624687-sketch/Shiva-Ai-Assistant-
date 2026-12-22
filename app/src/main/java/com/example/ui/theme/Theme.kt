package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ShivaLightColorScheme = lightColorScheme(
    primary = ElectricAzure,
    onPrimary = CardWhiteSolid,
    primaryContainer = SoftSkyTint,
    onPrimaryContainer = ElectricAzureDark,
    secondary = SoftVioletWave,
    onSecondary = CardWhiteSolid,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = MidnightNavy,
    tertiary = BlushHeart,
    onTertiary = CardWhiteSolid,
    background = FrostSkyTop,
    onBackground = MidnightNavy,
    surface = CardWhiteSolid,
    onSurface = MidnightNavy,
    surfaceVariant = SoftSkyTint,
    onSurfaceVariant = SlateBlueText,
    outline = CardBorderSky,
    outlineVariant = CardBorderSubtle,
    error = StatusErrorRed,
    onError = CardWhiteSolid,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusErrorRed
)

val ShivaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ShivaAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShivaLightColorScheme,
        typography = ShivaTypography,
        shapes = ShivaShapes,
        content = content
    )
}
