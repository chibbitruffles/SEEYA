package com.seeya.visualcompanion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SeeyaColors {
    val Obsidian = Color(0xFF0D110C)
    val ObsidianElevated = Color(0xFF171E15)
    val JetBlack = Color(0xFF030303)
    val LuminousLime = Color(0xFFC8F26B)
    val SoftLime = Color(0xFFDDEFB5)
    val LimeTint = Color(0xFFEDF7D6)
    val Alabaster = Color(0xFFF3F3F5)
    val PureWhite = Color(0xFFFFFFFF)
    val MutedInk = Color(0xFF566053)
    val MutedDark = Color(0xFFAAB6A5)
    val BorderLight = Color(0xFFE0E4DD)
    val BorderDark = Color(0xFF283325)
    val Danger = Color(0xFFEF4444)

    // Mode Accent Colors
    val SkyBlue = Color(0xFF38BDF8)
    val Violet = Color(0xFFA78BFA)
    val WarmOrange = Color(0xFFFB923C)
    val Rose = Color(0xFFFB7185)
    val Emerald = Color(0xFF34D399)
}

private val LightColors = lightColorScheme(
    primary = SeeyaColors.Obsidian,
    onPrimary = SeeyaColors.LuminousLime,
    primaryContainer = SeeyaColors.SoftLime,
    onPrimaryContainer = SeeyaColors.JetBlack,
    secondary = SeeyaColors.LuminousLime,
    onSecondary = SeeyaColors.JetBlack,
    background = SeeyaColors.Alabaster,
    onBackground = SeeyaColors.JetBlack,
    surface = SeeyaColors.PureWhite,
    onSurface = SeeyaColors.JetBlack,
    surfaceVariant = Color(0xFFF7F8F6),
    onSurfaceVariant = SeeyaColors.MutedInk,
    outline = SeeyaColors.BorderLight,
    error = SeeyaColors.Danger,
)

private val DarkColors = darkColorScheme(
    primary = SeeyaColors.LuminousLime,
    onPrimary = SeeyaColors.JetBlack,
    primaryContainer = Color(0xFF222E1A),
    onPrimaryContainer = SeeyaColors.LuminousLime,
    secondary = SeeyaColors.SoftLime,
    onSecondary = SeeyaColors.JetBlack,
    background = SeeyaColors.Obsidian,
    onBackground = SeeyaColors.PureWhite,
    surface = SeeyaColors.ObsidianElevated,
    onSurface = SeeyaColors.PureWhite,
    surfaceVariant = Color(0xFF20291D),
    onSurfaceVariant = SeeyaColors.MutedDark,
    outline = SeeyaColors.BorderDark,
    error = Color(0xFFFCA5A5),
)

private fun scaledTypography(scale: Float): Typography {
    return Typography(
        headlineMedium = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = (26f * scale).sp,
            lineHeight = (32f * scale).sp,
            letterSpacing = (-0.4).sp,
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = (20f * scale).sp,
            lineHeight = (26f * scale).sp,
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = (16f * scale).sp,
            lineHeight = (22f * scale).sp,
        ),
        bodyLarge = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = (15f * scale).sp,
            lineHeight = (22f * scale).sp,
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = (13.5f * scale).sp,
            lineHeight = (19.5f * scale).sp,
        ),
        labelLarge = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = (14f * scale).sp,
            lineHeight = (18f * scale).sp,
        ),
        labelSmall = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = (11.5f * scale).sp,
            lineHeight = (15f * scale).sp,
            letterSpacing = 0.6.sp,
        ),
    )
}

@Composable
fun SeeyaTheme(
    darkTheme: Boolean = false,
    largeText: Boolean = false,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseScheme = if (darkTheme) DarkColors else LightColors
    val colorScheme = if (highContrast) {
        if (darkTheme) {
            baseScheme.copy(
                background = Color.Black,
                surface = Color(0xFF10140F),
                outline = SeeyaColors.LuminousLime,
            )
        } else {
            baseScheme.copy(
                background = Color.White,
                onSurfaceVariant = SeeyaColors.JetBlack,
                outline = SeeyaColors.JetBlack,
            )
        }
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography(if (largeText) 1.12f else 1.0f),
        content = content,
    )
}
