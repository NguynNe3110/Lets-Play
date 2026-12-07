package com.uzuu.letplay.resources.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = SoftGreen,
    onPrimaryContainer = PrimaryGreen,
    secondary = SecondaryAccent,
    onSecondary = SurfaceWhite,
    secondaryContainer = Color(0xFFD8EED5),
    onSecondaryContainer = Color(0xFF0A3912),
    tertiary = AccentRust,
    onTertiary = SurfaceWhite,
    tertiaryContainer = Peach,
    onTertiaryContainer = Color(0xFF5E1B0F),
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    outlineVariant = Color(0xFFC7CAC2),
    error = Color(0xFFBA1A1A),
    onError = SurfaceWhite
)

val DarkColorScheme = darkColorScheme(
    primary = SecondaryAccent,
    onPrimary = DarkSurface,
    primaryContainer = PrimaryGreen,
    onPrimaryContainer = Color(0xFFD8EED5),
    secondary = PhotoAccent,
    onSecondary = DarkSurface,
    secondaryContainer = Color(0xFF2E4E2C),
    onSecondaryContainer = PhotoAccent,
    tertiary = PhotoAccent,
    onTertiary = DarkSurface,
    background = DarkBackground,
    onBackground = TextLight,
    surface = DarkSurface,
    onSurface = TextLight,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextMutedDark,
    outline = Color(0xFF38433C),
    outlineVariant = Color(0xFF4C5850),
    error = PhotoError,
    onError = DarkBackground
)

@Immutable
data class LetsPlayExtendedColors(
    val paper: Color = IvoryWhite,
    val paleGreen: Color = SoftGreen,
    val primaryDark: Color = Green450,
    val tertiaryText: Color = Neutral450,
    val line: Color = Neutral150,
    val inputBorder: Color = Neutral250,
    val subtleBorder: Color = Neutral200,
    val orange: Color = AccentRust,
    val dangerSurface: Color = Orange50,
    val dangerBorder: Color = Orange150,
    val peach: Color = Peach,
    val onPeach: Color = Orange350,
    val purple: Color = Lavender,
    val onPurple: Color = Purple150,
    val reactionMineBackground: Color = Green100,
    val reactionMineBorder: Color = Green200,
    val scrim: Color = ScrimLight,
    val photoOverlay: Color = PhotoOverlayLight,
    val cameraStage: Color = Neutral200,
    val navBarBackground: Color = NavBarBgLight,
    val navBarBorder: Color = NavBarBorderLight,
    val shadow: Color = ShadowLight,
    val avatarPalette: List<Color> = LightAvatarPalette
)

private val LightAvatarPalette = listOf(
    Green150,
    Peach,
    Lavender,
    Teal50,
    Sand50,
    Brown50
)

private val DarkAvatarPalette = listOf(
    Green400,
    Brown150,
    Purple200,
    Teal100,
    Sand100,
    Brown100
)

val LightLetsPlayColors = LetsPlayExtendedColors()

val DarkLetsPlayColors = LetsPlayExtendedColors(
    paper = Neutral800,
    paleGreen = Green500,
    primaryDark = GreenMedium,
    tertiaryText = Neutral300,
    line = Neutral600,
    inputBorder = Neutral500,
    subtleBorder = Neutral550,
    orange = Orange250,
    dangerSurface = Orange450,
    dangerBorder = Orange400,
    peach = Brown200,
    onPeach = Orange200,
    purple = Purple250,
    onPurple = Purple100,
    reactionMineBackground = Green350,
    reactionMineBorder = Green250,
    scrim = ScrimDark,
    photoOverlay = PhotoOverlayDark,
    cameraStage = Neutral750,
    navBarBackground = NavBarBgDark,
    navBarBorder = NavBarBorderDark,
    shadow = ShadowDark,
    avatarPalette = DarkAvatarPalette
)

val LocalLetsPlayColors = staticCompositionLocalOf { LightLetsPlayColors }

object LetsPlayThemeTokens {
    val colors: LetsPlayExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalLetsPlayColors.current
}

@Composable
fun LetsPlayTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkLetsPlayColors else LightLetsPlayColors

    CompositionLocalProvider(LocalLetsPlayColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

/**
 * BaseTheme provides backward compatibility for existing screens and callers.
 */
@Composable
fun BaseTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    LetsPlayTheme(darkTheme = darkTheme, content = content)
