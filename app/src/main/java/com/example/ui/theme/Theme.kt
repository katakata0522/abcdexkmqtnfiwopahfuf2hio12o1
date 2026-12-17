package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val inflationRed: Color,
    val inflationContainer: Color,
    val onInflationContainer: Color,
    val valueGreen: Color,
    val valueContainer: Color,
    val onValueContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val heroBannerBg: Color,
)

private val LightSemanticColors = SemanticColors(
    inflationRed = Vermilion,
    inflationContainer = VermilionContainer,
    onInflationContainer = OnVermilionContainer,
    valueGreen = EmeraldValue,
    valueContainer = EmeraldContainer,
    onValueContainer = OnEmeraldContainer,
    goldAccent = GoldHedge,
    goldContainer = GoldContainer,
    onGoldContainer = OnGoldContainer,
    heroBannerBg = InkNavy,
)

private val DarkSemanticColors = SemanticColors(
    inflationRed = VermilionSoftDark,
    inflationContainer = VermilionContainerDark,
    onInflationContainer = Color(0xFFFFD8D0),
    valueGreen = EmeraldSoftDark,
    valueContainer = EmeraldContainerDark,
    onValueContainer = Color(0xFFC5F5E8),
    goldAccent = GoldSoftDark,
    goldContainer = GoldContainerDark,
    onGoldContainer = Color(0xFFFFE7B8),
    heroBannerBg = Color(0xFF111C30),
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = InkNavy,
    onPrimary = Color.White,
    primaryContainer = InkNavyContainer,
    onPrimaryContainer = OnInkNavyContainer,
    secondary = EmeraldValue,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = OnEmeraldContainer,
    tertiary = Vermilion,
    onTertiary = Color.White,
    tertiaryContainer = VermilionContainer,
    onTertiaryContainer = OnVermilionContainer,
    background = AlabasterBg,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceWarmVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineSubtle,
    outlineVariant = Color(0xFFE6E1D7),
    error = VermilionDark,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9EC0FF),
    onPrimary = Color(0xFF0A1B38),
    primaryContainer = InkNavyLight,
    onPrimaryContainer = Color(0xFFE3ECFF),
    secondary = EmeraldSoftDark,
    onSecondary = Color(0xFF022B21),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFC5F5E8),
    tertiary = VermilionSoftDark,
    onTertiary = Color(0xFF420D05),
    tertiaryContainer = VermilionContainerDark,
    onTertiaryContainer = Color(0xFFFFD8D0),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = Color(0xFF253249),
    error = VermilionSoftDark,
    onError = Color(0xFF420D05),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun InfureTaikanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
