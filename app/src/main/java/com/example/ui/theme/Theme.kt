package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixSurface = androidx.compose.ui.graphics.Color(0xFF35353C)

val VektorPlayfulDarkScheme = darkColorScheme(
    primary = BuddyMintLight,
    onPrimary = CharcoalInk,
    primaryContainer = BuddyLavenderTop,
    onPrimaryContainer = WarmWhite,
    secondary = BuddyPinkTop,
    onSecondary = WarmWhite,
    secondaryContainer = CharcoalSurfaceHigh,
    onSecondaryContainer = WarmWhite,
    tertiary = BuddyOrangeTop,
    onTertiary = CharcoalInk,
    tertiaryContainer = PillPeach,
    onTertiaryContainer = CharcoalInk,
    background = CharcoalCanvas,
    onBackground = WarmWhite,
    surface = CharcoalSurface,
    onSurface = WarmWhite,
    surfaceVariant = CharcoalSurfaceHigh,
    onSurfaceVariant = MutedMist,
    surfaceContainerLowest = CharcoalCanvas,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalSurfaceHigh,
    surfaceContainerHighest = ColorMixSurface,
    outline = CharcoalHairline,
    outlineVariant = CharcoalHairline,
    error = ErrorCrimson,
    onError = WarmWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorCrimson
)

// Lush soft rounded pill & card corners matching the playful reference UI
val VektorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun VektorTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VektorPlayfulDarkScheme,
        typography = VektorTypography,
        shapes = VektorShapes,
        content = content
    )
}
