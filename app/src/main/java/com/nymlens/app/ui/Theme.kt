package com.nymlens.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Colours. Every text colour here is checked against [Surface2] (the lightest card colour):
 * [Text] is about 14:1 and [Muted] about 8:1 and [Faint] 5.5:1, all above WCAG AA (4.5:1).
 */
object NymColors {
    val Bg = Color(0xFF0B0F14)
    val Surface = Color(0xFF131A23)
    val Surface2 = Color(0xFF1B2431)
    val Surface3 = Color(0xFF253041)
    val Mint = Color(0xFF6EE7D2)
    val Lavender = Color(0xFFC4A8FA)
    val Text = Color(0xFFEEF2F7)
    val Muted = Color(0xFFB3BFCD)
    val Faint = Color(0xFF8E9AAA)
    val Outline = Color(0xFF3A4757)
    val Warn = Color(0xFFFFC27A)
    val Danger = Color(0xFFFF8A94)
    val OnMint = Color(0xFF00201A)
}

/** The phone's own font (no bundled font files: smaller app, every script covered). */
val AppFont = FontFamily.Default

private val scheme = darkColorScheme(
    primary = NymColors.Mint,
    onPrimary = NymColors.OnMint,
    primaryContainer = Color(0xFF16443C),
    onPrimaryContainer = Color(0xFFB8F5EA),
    secondary = NymColors.Lavender,
    onSecondary = Color(0xFF241245),
    secondaryContainer = Color(0xFF33285A),
    onSecondaryContainer = Color(0xFFEADDFF),
    tertiary = NymColors.Warn,
    background = NymColors.Bg,
    onBackground = NymColors.Text,
    surface = NymColors.Surface,
    onSurface = NymColors.Text,
    surfaceVariant = NymColors.Surface2,
    onSurfaceVariant = NymColors.Muted,
    surfaceContainerLowest = NymColors.Bg,
    surfaceContainerLow = NymColors.Surface,
    surfaceContainer = NymColors.Surface,
    surfaceContainerHigh = NymColors.Surface2,
    surfaceContainerHighest = NymColors.Surface3,
    inverseSurface = NymColors.Text,
    inverseOnSurface = NymColors.Bg,
    outline = NymColors.Outline,
    outlineVariant = Color(0xFF2A3544),
    error = NymColors.Danger,
    onError = Color(0xFF3B0A10),
    scrim = Color(0xCC000000),
)

private fun style(size: Int, line: Int, weight: FontWeight, spacing: Float = 0f) =
    TextStyle(fontFamily = AppFont, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp)

/** Material 3 type scale, slightly tighter tracking than the defaults. */
val NymType = Typography(
    displaySmall = style(32, 40, FontWeight.SemiBold, -0.4f),
    headlineMedium = style(26, 32, FontWeight.SemiBold, -0.3f),
    headlineSmall = style(22, 28, FontWeight.SemiBold, -0.2f),
    titleLarge = style(20, 26, FontWeight.SemiBold, -0.1f),
    titleMedium = style(16, 22, FontWeight.SemiBold),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(13, 18, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.Medium),
    labelMedium = style(13, 16, FontWeight.Medium),
    labelSmall = style(12, 16, FontWeight.Medium, 0.2f),
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp), extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NymTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, typography = NymType, shapes = shapes, content = content)
