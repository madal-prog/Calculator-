package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Immutable
data class CraftCalcColors(
    val digitContainer: Color,
    val digitContent: Color,
    val operatorContainer: Color,
    val operatorContent: Color,
    val actionContainer: Color,
    val actionContent: Color,
    val clearContainer: Color,
    val clearContent: Color,
    val equalsContainer: Color,
    val equalsContent: Color,
    val scientificContainer: Color,
    val scientificContent: Color,
    val goldAccent: Color,
    val cardBorder: Color,
    val displayGlowStart: Color,
    val displayGlowEnd: Color,
)

private val LightCraftCalcColors = CraftCalcColors(
    digitContainer = PearlSurfaceHigh,
    digitContent = InkCharcoal,
    operatorContainer = SapphireContainer,
    operatorContent = RoyalBluePrimary,
    actionContainer = Color(0xFFEDE3D4),
    actionContent = InkCharcoal,
    clearContainer = RoseRibbonContainer,
    clearContent = CrimsonSecondary,
    equalsContainer = EmeraldTertiary,
    equalsContent = OnEmerald,
    scientificContainer = Color(0xFFEAE2D5),
    scientificContent = RoyalBluePrimary,
    goldAccent = GoldAccentLight,
    cardBorder = WarmBorderLight,
    displayGlowStart = Color(0xFFFFFBF4),
    displayGlowEnd = Color(0xFFF3E9DB),
)

private val DarkCraftCalcColors = CraftCalcColors(
    digitContainer = NavyElevatedDark,
    digitContent = IvoryTextDark,
    operatorContainer = SapphireContainerDark,
    operatorContent = SapphireEyeSecondary,
    actionContainer = GoldContainerDark,
    actionContent = OnGoldContainerDark,
    clearContainer = CrimsonContainerDark,
    clearContent = CrimsonGlowDark,
    equalsContainer = EmeraldBroochDark,
    equalsContent = OnEmeraldBroochDark,
    scientificContainer = Color(0xFF1E263A),
    scientificContent = LuminousGoldPrimary,
    goldAccent = LuminousGoldPrimary,
    cardBorder = NavyBorderDark,
    displayGlowStart = Color(0xFF1E2538),
    displayGlowEnd = Color(0xFF151B29),
)

val LocalCraftCalcColors = staticCompositionLocalOf { LightCraftCalcColors }

private val DarkColorScheme = darkColorScheme(
    primary = LuminousGoldPrimary,
    onPrimary = OnLuminousGold,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = OnGoldContainerDark,
    secondary = SapphireEyeSecondary,
    onSecondary = OnSapphireEye,
    secondaryContainer = SapphireContainerDark,
    onSecondaryContainer = OnSapphireContainerDark,
    tertiary = EmeraldBroochDark,
    onTertiary = OnEmeraldBroochDark,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = MidnightInkDark,
    onBackground = IvoryTextDark,
    surface = NavySurfaceDark,
    onSurface = IvoryTextDark,
    surfaceVariant = NavyElevatedDark,
    onSurfaceVariant = MutedSlateDark,
    outline = NavyBorderDark,
    error = CrimsonGlowDark,
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBluePrimary,
    onPrimary = OnRoyalBlue,
    primaryContainer = SapphireContainer,
    onPrimaryContainer = OnSapphireContainer,
    secondary = CrimsonSecondary,
    onSecondary = OnCrimson,
    secondaryContainer = RoseRibbonContainer,
    onSecondaryContainer = OnRoseRibbonContainer,
    tertiary = EmeraldTertiary,
    onTertiary = OnEmerald,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = ParchmentLight,
    onBackground = InkCharcoal,
    surface = CreamSurface,
    onSurface = InkCharcoal,
    surfaceVariant = PearlSurfaceHigh,
    onSurfaceVariant = InkMuted,
    outline = WarmBorderLight,
    error = CrimsonSecondary,
)

@Composable
fun CraftCalculatorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val craftColors = if (isDark) DarkCraftCalcColors else LightCraftCalcColors

    CompositionLocalProvider(LocalCraftCalcColors provides craftColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CraftTypography,
            content = content,
        )
    }
}
