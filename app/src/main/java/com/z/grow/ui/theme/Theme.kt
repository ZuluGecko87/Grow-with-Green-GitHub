package com.z.grow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A clean, iOS-inspired look: grouped grey backgrounds with white cards (black and dark grey in
// dark mode), a single green tint for interactive things, grey secondary text and hairline
// separators.

/** Green used for tints, switches and selected tabs. */
val TintGreenLight = Color(0xFF2FA84F)
val TintGreenDark = Color(0xFF30D158)

private val LightColors = lightColorScheme(
    primary = TintGreenLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF3E3),
    onPrimaryContainer = Color(0xFF0E4A1F),
    secondary = Color(0xFF5C8D3A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F4EA),
    onSecondaryContainer = Color(0xFF173A1F),
    tertiary = Color(0xFF007AFF),
    // Set explicitly so nothing falls back to Material's default (a pinkish-brown).
    tertiaryContainer = Color(0xFFE6F4EA),
    onTertiaryContainer = Color(0xFF173A1F),
    background = Color(0xFFF2F2F7),
    onBackground = Color.Black,
    surface = Color(0xFFF2F2F7),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF8A8A8E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF9F9F9),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    outline = Color(0xFFC6C6C8),
    outlineVariant = Color(0xFFD8D8DC),
    error = Color(0xFFFF3B30),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E3),
    scrim = Color.Black,
)

private val DarkColors = darkColorScheme(
    primary = TintGreenDark,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF1E3A26),
    onPrimaryContainer = Color(0xFFBDEBC9),
    secondary = Color(0xFF9CCC7A),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1F2E22),
    onSecondaryContainer = Color(0xFFCFE8D5),
    tertiary = Color(0xFF0A84FF),
    tertiaryContainer = Color(0xFF1F2E22),
    onTertiaryContainer = Color(0xFFCFE8D5),
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF98989F),
    surfaceContainerLowest = Color(0xFF1C1C1E),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF161618),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = Color(0xFF1C1C1E),
    outline = Color(0xFF48484A),
    outlineVariant = Color(0xFF38383A),
    error = Color(0xFFFF453A),
    onError = Color.White,
    errorContainer = Color(0xFF3A1714),
    scrim = Color.Black,
)

/** Rounded, continuous-looking corners: 10 for fields and chips, 12 for cards, 14 for sheets and alerts. */
private val GrowShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(14.dp),
)

private fun style(size: Int, weight: FontWeight, line: Int, tracking: Double = 0.0) =
    TextStyle(fontSize = size.sp, fontWeight = weight, lineHeight = line.sp, letterSpacing = tracking.sp)

/** Sizes follow the iOS text styles: large title 34, headline 17 semibold, body 17, subheadline 15, footnote 13. */
private val GrowTypography = Typography(
    displayLarge = style(48, FontWeight.Bold, 56),
    displayMedium = style(40, FontWeight.Bold, 48),
    displaySmall = style(34, FontWeight.Bold, 41),
    headlineLarge = style(34, FontWeight.Bold, 41),
    headlineMedium = style(28, FontWeight.Bold, 34),
    headlineSmall = style(22, FontWeight.Bold, 28),
    titleLarge = style(20, FontWeight.SemiBold, 25),
    titleMedium = style(17, FontWeight.SemiBold, 22),
    titleSmall = style(15, FontWeight.SemiBold, 20),
    bodyLarge = style(17, FontWeight.Normal, 22),
    bodyMedium = style(15, FontWeight.Normal, 20),
    bodySmall = style(13, FontWeight.Normal, 18),
    labelLarge = style(16, FontWeight.SemiBold, 21),
    labelMedium = style(13, FontWeight.Medium, 18),
    labelSmall = style(11, FontWeight.Medium, 13),
)

@Composable
fun GrowTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = GrowShapes,
        typography = GrowTypography,
        content = content,
    )
}
