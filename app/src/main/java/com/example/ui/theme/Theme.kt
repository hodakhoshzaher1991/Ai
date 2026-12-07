package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppThemeStyle

@Immutable
data class AppPalette(
  val style: AppThemeStyle,
  val isDarkBackdrop: Boolean,
  val bgTop: Color,
  val bgMid: Color,
  val bgBottom: Color,
  val primaryAccent: Color,
  val secondaryAccent: Color,
  val glowAccent: Color,
  val englishCardBg: Color,
  val englishCardBorderStart: Color,
  val englishCardBorderEnd: Color,
  val persianCardBg: Color,
  val persianCardBorderStart: Color,
  val persianCardBorderEnd: Color,
  val sheetBg: Color,
  val sheetText: Color,
  val sheetMutedText: Color,
  val topBarText: Color,
  val topBarContainer: Color,
)

private val RoyalBluePalette =
  AppPalette(
    style = AppThemeStyle.ROYAL_BLUE,
    isDarkBackdrop = true,
    bgTop = DeepRoyalBlue,
    bgMid = SapphireBlue,
    bgBottom = DeepRoyalBlue,
    primaryAccent = ElectricBlue,
    secondaryAccent = GoldBright,
    glowAccent = CyanGlow,
    englishCardBg = EnglishCardBg,
    englishCardBorderStart = GoldDeep,
    englishCardBorderEnd = GoldBright,
    persianCardBg = PersianCardBg,
    persianCardBorderStart = PersianCardBorder,
    persianCardBorderEnd = GoldBright,
    sheetBg = EnglishCardBg,
    sheetText = DarkNavyText,
    sheetMutedText = MutedNavyText,
    topBarText = Color.White,
    topBarContainer = DeepRoyalBlue.copy(alpha = 0.82f),
  )

private val DarkMidnightPalette =
  AppPalette(
    style = AppThemeStyle.DARK_MIDNIGHT,
    isDarkBackdrop = true,
    bgTop = Color(0xFF060A14),
    bgMid = Color(0xFF0F172A),
    bgBottom = Color(0xFF090D16),
    primaryAccent = Color(0xFF38BDF8),
    secondaryAccent = Color(0xFFFBBF24),
    glowAccent = Color(0xFF22D3EE),
    englishCardBg = Color(0xFF1E293B),
    englishCardBorderStart = Color(0xFF38BDF8),
    englishCardBorderEnd = Color(0xFF818CF8),
    persianCardBg = Color(0xFF0F172A),
    persianCardBorderStart = Color(0xFFF59E0B),
    persianCardBorderEnd = Color(0xFF38BDF8),
    sheetBg = Color(0xFF1E293B),
    sheetText = Color(0xFFF8FAFC),
    sheetMutedText = Color(0xFF94A3B8),
    topBarText = Color(0xFFF8FAFC),
    topBarContainer = Color(0xFF0F172A).copy(alpha = 0.88f),
  )

private val CleanLightPalette =
  AppPalette(
    style = AppThemeStyle.CLEAN_LIGHT,
    isDarkBackdrop = false,
    bgTop = Color(0xFFE0ECFF),
    bgMid = Color(0xFFF4F8FF),
    bgBottom = Color(0xFFDCE7FE),
    primaryAccent = Color(0xFF1D4ED8),
    secondaryAccent = Color(0xFFD97706),
    glowAccent = Color(0xFF0284C7),
    englishCardBg = Color(0xFFFFFFFF),
    englishCardBorderStart = Color(0xFF2563EB),
    englishCardBorderEnd = Color(0xFFF59E0B),
    persianCardBg = Color(0xFFF8FAFC),
    persianCardBorderStart = Color(0xFF0284C7),
    persianCardBorderEnd = Color(0xFF2563EB),
    sheetBg = Color(0xFFFFFFFF),
    sheetText = Color(0xFF0F172A),
    sheetMutedText = Color(0xFF475569),
    topBarText = Color(0xFF0F172A),
    topBarContainer = Color.White.copy(alpha = 0.9f),
  )

private val EmeraldTechPalette =
  AppPalette(
    style = AppThemeStyle.EMERALD_TECH,
    isDarkBackdrop = true,
    bgTop = Color(0xFF022C22),
    bgMid = Color(0xFF065F46),
    bgBottom = Color(0xFF022C22),
    primaryAccent = Color(0xFF10B981),
    secondaryAccent = Color(0xFFFCD34D),
    glowAccent = Color(0xFF5EEAD4),
    englishCardBg = Color(0xFFF0FDF4),
    englishCardBorderStart = Color(0xFF059669),
    englishCardBorderEnd = Color(0xFFFBBF24),
    persianCardBg = Color(0xFFECFDF5),
    persianCardBorderStart = Color(0xFF0D9488),
    persianCardBorderEnd = Color(0xFF34D399),
    sheetBg = Color(0xFFF0FDF4),
    sheetText = Color(0xFF064E3B),
    sheetMutedText = Color(0xFF047857),
    topBarText = Color.White,
    topBarContainer = Color(0xFF022C22).copy(alpha = 0.85f),
  )

fun paletteFor(style: AppThemeStyle): AppPalette =
  when (style) {
    AppThemeStyle.ROYAL_BLUE -> RoyalBluePalette
    AppThemeStyle.DARK_MIDNIGHT -> DarkMidnightPalette
    AppThemeStyle.CLEAN_LIGHT -> CleanLightPalette
    AppThemeStyle.EMERALD_TECH -> EmeraldTechPalette
  }

val LocalAppPalette = staticCompositionLocalOf { RoyalBluePalette }

@Composable
fun ComputerEngineeringTheme(
  themeStyle: AppThemeStyle = AppThemeStyle.ROYAL_BLUE,
  content: @Composable () -> Unit,
) {
  val palette = paletteFor(themeStyle)
  val colorScheme =
    if (themeStyle == AppThemeStyle.DARK_MIDNIGHT) {
      darkColorScheme(
        primary = palette.primaryAccent,
        onPrimary = Color(0xFF061021),
        secondary = palette.secondaryAccent,
        onSecondary = Color(0xFF061021),
        tertiary = palette.glowAccent,
        background = palette.bgTop,
        onBackground = palette.topBarText,
        surface = palette.sheetBg,
        onSurface = palette.sheetText,
        surfaceVariant = palette.persianCardBg,
        onSurfaceVariant = palette.sheetMutedText,
      )
    } else {
      lightColorScheme(
        primary = palette.primaryAccent,
        onPrimary = Color.White,
        secondary = palette.secondaryAccent,
        onSecondary = DarkNavyText,
        tertiary = palette.glowAccent,
        background = palette.bgTop,
        onBackground = palette.topBarText,
        surface = palette.sheetBg,
        onSurface = palette.sheetText,
        surfaceVariant = palette.persianCardBg,
        onSurfaceVariant = palette.sheetMutedText,
      )
    }

  CompositionLocalProvider(LocalAppPalette provides palette) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
