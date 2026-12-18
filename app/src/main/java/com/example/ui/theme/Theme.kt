package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF172D52)

private val AnatomyDarkColorScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = NavyVoid,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanSoft,
    secondary = BlueElectric,
    onSecondary = NavyVoid,
    secondaryContainer = BlueContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentBrain,
    onTertiary = NavyVoid,
    background = NavyVoid,
    onBackground = TextPrimary,
    surface = NavyDeep,
    onSurface = TextPrimary,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyVoid,
    surfaceContainerLow = NavyDeep,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceBright,
    outline = GlassBorder,
    outlineVariant = ColorOutlineSubtle,
    error = ErrorRose,
    onError = TextPrimary
)

val AnatomyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Anatomy3DTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnatomyDarkColorScheme,
        typography = AnatomyTypography,
        shapes = AnatomyShapes,
        content = content
    )
}
