package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class CalendarExtendedColors(
  val headerGradientStart: Color,
  val headerGradientEnd: Color,
  val goldAccent: Color,
  val weekendRed: Color,
  val observanceGreen: Color,
  val noteDot: Color,
)

val LocalCalendarColors =
  staticCompositionLocalOf {
    CalendarExtendedColors(
      headerGradientStart = DeepSapphire,
      headerGradientEnd = RoyalBlue,
      goldAccent = CrownGold,
      weekendRed = RibbonCrimson,
      observanceGreen = EmeraldLeaf,
      noteDot = CrownGold,
    )
  }

private val LightColorScheme =
  lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = DeepSapphire,
    secondary = CrownGold,
    onSecondary = Color(0xFF2B1E00),
    secondaryContainer = Color(0xFFFFF2C6),
    onSecondaryContainer = Color(0xFF4A3500),
    tertiary = RibbonCrimson,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.6f),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = BrightSkyBlue,
    onPrimary = Color(0xFF04173D),
    primaryContainer = Color(0xFF173A7A),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = SoftGold,
    onSecondary = Color(0xFF2B1E00),
    secondaryContainer = Color(0xFF3E3007),
    onSecondaryContainer = SoftGold,
    tertiary = SoftCrimson,
    onTertiary = Color(0xFF3B0606),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.7f),
  )

@Composable
fun RSCalendarTheme(
  darkTheme: Boolean,
  isBengali: Boolean,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors =
    if (darkTheme) {
      CalendarExtendedColors(
        headerGradientStart = Color(0xFF091B4D),
        headerGradientEnd = Color(0xFF133896),
        goldAccent = SoftGold,
        weekendRed = SoftCrimson,
        observanceGreen = SoftEmerald,
        noteDot = SoftGold,
      )
    } else {
      CalendarExtendedColors(
        headerGradientStart = DeepSapphire,
        headerGradientEnd = RoyalBlue,
        goldAccent = CrownGold,
        weekendRed = RibbonCrimson,
        observanceGreen = EmeraldLeaf,
        noteDot = CrownGold,
      )
    }

  CompositionLocalProvider(LocalCalendarColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = buildAppTypography(isBengali = isBengali),
      content = content,
    )
  }
}
