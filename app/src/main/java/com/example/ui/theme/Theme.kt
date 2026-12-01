package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class OgExtraColors(
    val border: Color,
    val secondaryText: Color,
    val cardSurface: Color,
    val primaryActionBlue: Color,
    val likeRed: Color,
    val closeFriendsGreen: Color,
    val purpleAccent: Color,
    val isDark: Boolean
)

val LocalOgColors = staticCompositionLocalOf {
    OgExtraColors(
        border = BorderDark,
        secondaryText = TextSecondaryDark,
        cardSurface = CardDark,
        primaryActionBlue = IgBlue,
        likeRed = LikeRed,
        closeFriendsGreen = CloseFriendsGreen,
        purpleAccent = ElectricPurple,
        isDark = true
    )
}

val LocalReducedMotion = staticCompositionLocalOf { false }

private val OgDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = PureWhite,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    tertiary = IgMagenta,
    background = PureBlack,
    onBackground = TextPrimaryDark,
    surface = PureBlack,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = CardDark,
    outline = BorderDark,
    error = LikeRed
)

private val OgLightColorScheme = lightColorScheme(
    primary = ElectricPurple,
    onPrimary = PureWhite,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    tertiary = IgMagenta,
    background = PureWhite,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = CardLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = CardLight,
    outline = BorderLight,
    error = LikeRed
)

@Composable
fun OGInstagramTheme(
    darkTheme: Boolean = true,
    textScale: Float = 1.0f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OgDarkColorScheme else OgLightColorScheme
    val extraColors = if (darkTheme) {
        OgExtraColors(
            border = BorderDark,
            secondaryText = TextSecondaryDark,
            cardSurface = CardDark,
            primaryActionBlue = IgBlue,
            likeRed = LikeRed,
            closeFriendsGreen = CloseFriendsGreen,
            purpleAccent = ElectricPurple,
            isDark = true
        )
    } else {
        OgExtraColors(
            border = BorderLight,
            secondaryText = TextSecondaryLight,
            cardSurface = CardLight,
            primaryActionBlue = IgBlue,
            likeRed = LikeRed,
            closeFriendsGreen = CloseFriendsGreen,
            purpleAccent = ElectricPurple,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalOgColors provides extraColors,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ogTypography(textScale.coerceIn(0.85f, 1.35f)),
            content = content
        )
    }
}
