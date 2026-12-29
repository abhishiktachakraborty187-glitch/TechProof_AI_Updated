package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TechProofLightColorScheme = lightColorScheme(
    primary = DeepTealPrimary,
    onPrimary = Color.White,
    primaryContainer = SecondaryBackground,
    onPrimaryContainer = DarkNavyTeal,
    secondary = AccentBlue,
    onSecondary = Color.White,
    secondaryContainer = AccentBlueSoft,
    onSecondaryContainer = DarkNavyTeal,
    tertiary = DarkNavyTeal,
    onTertiary = Color.White,
    tertiaryContainer = SecondaryBackground,
    onTertiaryContainer = DarkNavyTeal,
    background = MainBackground,
    onBackground = MainText,
    surface = CardSurface,
    onSurface = MainText,
    surfaceVariant = SecondaryBackground,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = Color(0xFFFAFDFE),
    surfaceContainer = SecondaryBackground,
    surfaceContainerHigh = Color(0xFFE2ECEF),
    surfaceContainerHighest = Color(0xFFDCE6EA),
    outline = BorderSlate,
    outlineVariant = BorderSubtle,
    error = ValidationError,
    onError = Color.White,
    errorContainer = ValidationErrorContainer,
    onErrorContainer = ValidationError,
)

val TechProofShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val HeaderTealGradient: Brush
    get() = Brush.linearGradient(
        colors = listOf(DarkNavyTeal, DeepTealPrimary, Color(0xFF1F6378))
    )

val SubtleHeaderOverlay: Brush
    get() = Brush.horizontalGradient(
        colors = listOf(
            DarkNavyTeal.copy(alpha = 0.94f),
            DeepTealPrimary.copy(alpha = 0.86f),
            DeepTealPrimary.copy(alpha = 0.45f),
        )
    )

val SecondaryTintGradient: Brush
    get() = Brush.verticalGradient(
        colors = listOf(SecondaryBackground, MainBackground)
    )

@Composable
fun TechProofTheme(
    content: @Composable () -> Unit,
) {
    // Always apply the deliberate Blue-Deep Teal corporate palette (never override with dynamic colors).
    MaterialTheme(
        colorScheme = TechProofLightColorScheme,
        typography = TechProofTypography,
        shapes = TechProofShapes,
        content = content,
    )
}
