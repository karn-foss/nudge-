package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.ThemeStyle

private val BotanicalDarkColorScheme =
  darkColorScheme(
    primary = BotanicalPrimaryDark,
    onPrimary = BotanicalOnPrimaryDark,
    primaryContainer = BotanicalPrimaryContainerDark,
    onPrimaryContainer = BotanicalOnPrimaryContainerDark,
    secondary = BotanicalSecondaryDark,
    onSecondary = BotanicalOnSecondaryDark,
    secondaryContainer = BotanicalSecondaryContainerDark,
    onSecondaryContainer = BotanicalOnSecondaryContainerDark,
    tertiary = BotanicalTertiaryDark,
    onTertiary = BotanicalOnTertiaryDark,
    tertiaryContainer = BotanicalTertiaryContainerDark,
    onTertiaryContainer = BotanicalOnTertiaryContainerDark,
    error = BotanicalErrorDark,
    onError = BotanicalOnErrorDark,
    errorContainer = BotanicalErrorContainerDark,
    onErrorContainer = BotanicalOnErrorContainerDark,
    background = BotanicalBackgroundDark,
    onBackground = BotanicalOnBackgroundDark,
    surface = BotanicalSurfaceDark,
    onSurface = BotanicalOnSurfaceDark,
    surfaceVariant = BotanicalSurfaceVariantDark,
    onSurfaceVariant = BotanicalOnSurfaceVariantDark,
    outline = BotanicalOutlineDark,
    outlineVariant = BotanicalOutlineVariantDark,
    surfaceContainerLowest = BotanicalSurfaceContainerLowestDark,
    surfaceContainerLow = BotanicalSurfaceContainerLowDark,
    surfaceContainer = BotanicalSurfaceContainerDark,
    surfaceContainerHigh = BotanicalSurfaceContainerHighDark,
    surfaceContainerHighest = BotanicalSurfaceContainerHighestDark,
  )

private val BotanicalLightColorScheme =
  lightColorScheme(
    primary = BotanicalPrimaryLight,
    onPrimary = BotanicalOnPrimaryLight,
    primaryContainer = BotanicalPrimaryContainerLight,
    onPrimaryContainer = BotanicalOnPrimaryContainerLight,
    secondary = BotanicalSecondaryLight,
    onSecondary = BotanicalOnSecondaryLight,
    secondaryContainer = BotanicalSecondaryContainerLight,
    onSecondaryContainer = BotanicalOnSecondaryContainerLight,
    tertiary = BotanicalTertiaryLight,
    onTertiary = BotanicalOnTertiaryLight,
    tertiaryContainer = BotanicalTertiaryContainerLight,
    onTertiaryContainer = BotanicalOnTertiaryContainerLight,
    error = BotanicalErrorLight,
    onError = BotanicalOnErrorLight,
    errorContainer = BotanicalErrorContainerLight,
    onErrorContainer = BotanicalOnErrorContainerLight,
    background = BotanicalBackgroundLight,
    onBackground = BotanicalOnBackgroundLight,
    surface = BotanicalSurfaceLight,
    onSurface = BotanicalOnSurfaceLight,
    surfaceVariant = BotanicalSurfaceVariantLight,
    onSurfaceVariant = BotanicalOnSurfaceVariantLight,
    outline = BotanicalOutlineLight,
    outlineVariant = BotanicalOutlineVariantLight,
    surfaceContainerLowest = BotanicalSurfaceContainerLowestLight,
    surfaceContainerLow = BotanicalSurfaceContainerLowLight,
    surfaceContainer = BotanicalSurfaceContainerLight,
    surfaceContainerHigh = BotanicalSurfaceContainerHighLight,
    surfaceContainerHighest = BotanicalSurfaceContainerHighestLight,
  )

private val LiquidGlassLightColorScheme =
  lightColorScheme(
    primary = GlassPrimaryLight,
    onPrimary = GlassOnPrimaryLight,
    primaryContainer = GlassPrimaryContainerLight,
    onPrimaryContainer = GlassOnPrimaryContainerLight,
    secondary = GlassSecondaryLight,
    onSecondary = GlassOnSecondaryLight,
    secondaryContainer = GlassSecondaryContainerLight,
    onSecondaryContainer = GlassOnSecondaryContainerLight,
    tertiary = GlassTertiaryLight,
    onTertiary = GlassOnTertiaryLight,
    tertiaryContainer = GlassTertiaryContainerLight,
    onTertiaryContainer = GlassOnTertiaryContainerLight,
    error = BotanicalErrorLight,
    onError = BotanicalOnErrorLight,
    errorContainer = BotanicalErrorContainerLight,
    onErrorContainer = BotanicalOnErrorContainerLight,
    background = GlassBackgroundLight,
    onBackground = GlassOnBackgroundLight,
    surface = GlassSurfaceLight,
    onSurface = GlassOnSurfaceLight,
    surfaceVariant = GlassSurfaceVariantLight,
    onSurfaceVariant = GlassOnSurfaceVariantLight,
    outline = GlassOutlineLight,
    outlineVariant = GlassOutlineVariantLight,
    surfaceContainerLowest = GlassSurfaceContainerLowestLight,
    surfaceContainerLow = GlassSurfaceContainerLowLight,
    surfaceContainer = GlassSurfaceContainerLight,
    surfaceContainerHigh = GlassSurfaceContainerHighLight,
    surfaceContainerHighest = GlassSurfaceContainerHighestLight,
  )

private val LiquidGlassDarkColorScheme =
  darkColorScheme(
    primary = GlassPrimaryDark,
    onPrimary = GlassOnPrimaryDark,
    primaryContainer = GlassPrimaryContainerDark,
    onPrimaryContainer = GlassOnPrimaryContainerDark,
    secondary = GlassSecondaryDark,
    onSecondary = GlassOnSecondaryDark,
    secondaryContainer = GlassSecondaryContainerDark,
    onSecondaryContainer = GlassOnSecondaryContainerDark,
    tertiary = GlassTertiaryDark,
    onTertiary = GlassOnTertiaryDark,
    tertiaryContainer = GlassTertiaryContainerDark,
    onTertiaryContainer = GlassOnTertiaryContainerDark,
    error = BotanicalErrorDark,
    onError = BotanicalOnErrorDark,
    errorContainer = BotanicalErrorContainerDark,
    onErrorContainer = BotanicalOnErrorContainerDark,
    background = GlassBackgroundDark,
    onBackground = GlassOnBackgroundDark,
    surface = GlassSurfaceDark,
    onSurface = GlassOnSurfaceDark,
    surfaceVariant = GlassSurfaceVariantDark,
    onSurfaceVariant = GlassOnSurfaceVariantDark,
    outline = GlassOutlineDark,
    outlineVariant = GlassOutlineVariantDark,
    surfaceContainerLowest = GlassSurfaceContainerLowestDark,
    surfaceContainerLow = GlassSurfaceContainerLowDark,
    surfaceContainer = GlassSurfaceContainerDark,
    surfaceContainerHigh = GlassSurfaceContainerHighDark,
    surfaceContainerHighest = GlassSurfaceContainerHighestDark,
  )

private val RetroLightColorScheme =
  lightColorScheme(
    primary = RetroPrimaryLight,
    onPrimary = RetroOnPrimaryLight,
    primaryContainer = RetroPrimaryContainerLight,
    onPrimaryContainer = RetroOnPrimaryContainerLight,
    secondary = RetroSecondaryLight,
    onSecondary = RetroOnSecondaryLight,
    secondaryContainer = RetroSecondaryContainerLight,
    onSecondaryContainer = RetroOnSecondaryContainerLight,
    tertiary = RetroTertiaryLight,
    onTertiary = RetroOnTertiaryLight,
    tertiaryContainer = RetroTertiaryContainerLight,
    onTertiaryContainer = RetroOnTertiaryContainerLight,
    error = BotanicalErrorLight,
    onError = BotanicalOnErrorLight,
    errorContainer = BotanicalErrorContainerLight,
    onErrorContainer = BotanicalOnErrorContainerLight,
    background = RetroBackgroundLight,
    onBackground = RetroOnBackgroundLight,
    surface = RetroSurfaceLight,
    onSurface = RetroOnSurfaceLight,
    surfaceVariant = RetroSurfaceVariantLight,
    onSurfaceVariant = RetroOnSurfaceVariantLight,
    outline = RetroOutlineLight,
    outlineVariant = RetroOutlineVariantLight,
    surfaceContainerLowest = RetroSurfaceContainerLowestLight,
    surfaceContainerLow = RetroSurfaceContainerLowLight,
    surfaceContainer = RetroSurfaceContainerLight,
    surfaceContainerHigh = RetroSurfaceContainerHighLight,
    surfaceContainerHighest = RetroSurfaceContainerHighestLight,
  )

private val RetroDarkColorScheme =
  darkColorScheme(
    primary = RetroPrimaryDark,
    onPrimary = RetroOnPrimaryDark,
    primaryContainer = RetroPrimaryContainerDark,
    onPrimaryContainer = RetroOnPrimaryContainerDark,
    secondary = RetroSecondaryDark,
    onSecondary = RetroOnSecondaryDark,
    secondaryContainer = RetroSecondaryContainerDark,
    onSecondaryContainer = RetroOnSecondaryContainerDark,
    tertiary = RetroTertiaryDark,
    onTertiary = RetroOnTertiaryDark,
    tertiaryContainer = RetroTertiaryContainerDark,
    onTertiaryContainer = RetroOnTertiaryContainerDark,
    error = BotanicalErrorDark,
    onError = BotanicalOnErrorDark,
    errorContainer = BotanicalErrorContainerDark,
    onErrorContainer = BotanicalOnErrorContainerDark,
    background = RetroBackgroundDark,
    onBackground = RetroOnBackgroundDark,
    surface = RetroSurfaceDark,
    onSurface = RetroOnSurfaceDark,
    surfaceVariant = RetroSurfaceVariantDark,
    onSurfaceVariant = RetroOnSurfaceVariantDark,
    outline = RetroOutlineDark,
    outlineVariant = RetroOutlineVariantDark,
    surfaceContainerLowest = RetroSurfaceContainerLowestDark,
    surfaceContainerLow = RetroSurfaceContainerLowDark,
    surfaceContainer = RetroSurfaceContainerDark,
    surfaceContainerHigh = RetroSurfaceContainerHighDark,
    surfaceContainerHighest = RetroSurfaceContainerHighestDark,
  )

private val CyberLightColorScheme =
  lightColorScheme(
    primary = CyberPrimaryLight,
    onPrimary = CyberOnPrimaryLight,
    primaryContainer = CyberPrimaryContainerLight,
    onPrimaryContainer = CyberOnPrimaryContainerLight,
    secondary = CyberSecondaryLight,
    onSecondary = CyberOnSecondaryLight,
    secondaryContainer = CyberSecondaryContainerLight,
    onSecondaryContainer = CyberOnSecondaryContainerLight,
    tertiary = CyberTertiaryLight,
    onTertiary = CyberOnTertiaryLight,
    tertiaryContainer = CyberTertiaryContainerLight,
    onTertiaryContainer = CyberOnTertiaryContainerLight,
    error = BotanicalErrorLight,
    onError = BotanicalOnErrorLight,
    errorContainer = BotanicalErrorContainerLight,
    onErrorContainer = BotanicalOnErrorContainerLight,
    background = CyberBackgroundLight,
    onBackground = CyberOnBackgroundLight,
    surface = CyberSurfaceLight,
    onSurface = CyberOnSurfaceLight,
    surfaceVariant = CyberSurfaceVariantLight,
    onSurfaceVariant = CyberOnSurfaceVariantLight,
    outline = CyberOutlineLight,
    outlineVariant = CyberOutlineVariantLight,
    surfaceContainerLowest = CyberSurfaceContainerLowestLight,
    surfaceContainerLow = CyberSurfaceContainerLowLight,
    surfaceContainer = CyberSurfaceContainerLight,
    surfaceContainerHigh = CyberSurfaceContainerHighLight,
    surfaceContainerHighest = CyberSurfaceContainerHighestLight,
  )

private val CyberDarkColorScheme =
  darkColorScheme(
    primary = CyberPrimaryDark,
    onPrimary = CyberOnPrimaryDark,
    primaryContainer = CyberPrimaryContainerDark,
    onPrimaryContainer = CyberOnPrimaryContainerDark,
    secondary = CyberSecondaryDark,
    onSecondary = CyberOnSecondaryDark,
    secondaryContainer = CyberSecondaryContainerDark,
    onSecondaryContainer = CyberOnSecondaryContainerDark,
    tertiary = CyberTertiaryDark,
    onTertiary = CyberOnTertiaryDark,
    tertiaryContainer = CyberTertiaryContainerDark,
    onTertiaryContainer = CyberOnTertiaryContainerDark,
    error = BotanicalErrorDark,
    onError = BotanicalOnErrorDark,
    errorContainer = BotanicalErrorContainerDark,
    onErrorContainer = BotanicalOnErrorContainerDark,
    background = CyberBackgroundDark,
    onBackground = CyberOnBackgroundDark,
    surface = CyberSurfaceDark,
    onSurface = CyberOnBackgroundDark,
    surfaceVariant = CyberSurfaceVariantDark,
    onSurfaceVariant = CyberOnSurfaceVariantDark,
    outline = CyberOutlineDark,
    outlineVariant = CyberOutlineVariantDark,
    surfaceContainerLowest = CyberSurfaceContainerLowestDark,
    surfaceContainerLow = CyberSurfaceContainerLowDark,
    surfaceContainer = CyberSurfaceContainerDark,
    surfaceContainerHigh = CyberSurfaceContainerHighDark,
    surfaceContainerHighest = CyberSurfaceContainerHighestDark,
  )

val ExpressiveShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
  )

private val LiquidGlassShapes =
  Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
  )

private val RetroShapes =
  Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp),
  )

private val CyberShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Immutable
data class ExpressiveAccents(
  val errandsAccent: Color,
  val errandsContainer: Color,
)

@Immutable
data class NudgeThemeSpec(
  val style: ThemeStyle,
  val isDark: Boolean,
  val cardCornerRadius: Dp,
  val pinnedCornerRadius: Dp,
  val completedCornerRadius: Dp,
  val cardBorderWidth: Dp,
  val glassAlpha: Float,
  val customBorderColor: Color?,
  val backdropTop: Color,
  val backdropBottom: Color,
  val useRetroMonospaceMeta: Boolean,
)

val LocalExpressiveAccents =
  staticCompositionLocalOf {
    ExpressiveAccents(
      errandsAccent = ExpressiveAmberLight,
      errandsContainer = ExpressiveAmberContainerLight,
    )
  }

val LocalNudgeThemeSpec =
  staticCompositionLocalOf {
    NudgeThemeSpec(
      style = ThemeStyle.BOTANICAL,
      isDark = false,
      cardCornerRadius = 22.dp,
      pinnedCornerRadius = 28.dp,
      completedCornerRadius = 16.dp,
      cardBorderWidth = 1.dp,
      glassAlpha = 1f,
      customBorderColor = null,
      backdropTop = BotanicalBackgroundLight,
      backdropBottom = BotanicalBackgroundLight,
      useRetroMonospaceMeta = false,
    )
  }

fun colorSchemeForStyle(style: ThemeStyle, darkTheme: Boolean): ColorScheme =
  when (style) {
    ThemeStyle.LIQUID_GLASS -> if (darkTheme) LiquidGlassDarkColorScheme else LiquidGlassLightColorScheme
    ThemeStyle.RETRO -> if (darkTheme) RetroDarkColorScheme else RetroLightColorScheme
    ThemeStyle.CYBER_SYNTH -> if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme
    ThemeStyle.BOTANICAL -> if (darkTheme) BotanicalDarkColorScheme else BotanicalLightColorScheme
  }

@Composable
fun NudgeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  themeStyle: ThemeStyle = ThemeStyle.BOTANICAL,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      else -> colorSchemeForStyle(themeStyle, darkTheme)
    }

  val shapes =
    when (themeStyle) {
      ThemeStyle.LIQUID_GLASS -> LiquidGlassShapes
      ThemeStyle.RETRO -> RetroShapes
      ThemeStyle.CYBER_SYNTH -> CyberShapes
      ThemeStyle.BOTANICAL -> ExpressiveShapes
    }

  val themeSpec =
    when (themeStyle) {
      ThemeStyle.LIQUID_GLASS ->
        NudgeThemeSpec(
          style = themeStyle,
          isDark = darkTheme,
          cardCornerRadius = 26.dp,
          pinnedCornerRadius = 32.dp,
          completedCornerRadius = 20.dp,
          cardBorderWidth = 1.25.dp,
          glassAlpha = if (darkTheme) 0.68f else 0.72f,
          customBorderColor =
            if (darkTheme) Color(0xFF93C5FD).copy(alpha = 0.28f)
            else Color.White.copy(alpha = 0.85f),
          backdropTop = if (darkTheme) Color(0xFF0A1B33) else Color(0xFFD9ECFF),
          backdropBottom = if (darkTheme) Color(0xFF141133) else Color(0xFFEDE8FF),
          useRetroMonospaceMeta = false,
        )
      ThemeStyle.RETRO ->
        NudgeThemeSpec(
          style = themeStyle,
          isDark = darkTheme,
          cardCornerRadius = 8.dp,
          pinnedCornerRadius = 10.dp,
          completedCornerRadius = 6.dp,
          cardBorderWidth = 2.dp,
          glassAlpha = 1f,
          customBorderColor =
            if (darkTheme) RetroOutlineDark.copy(alpha = 0.85f) else RetroOutlineLight,
          backdropTop = if (darkTheme) RetroBackgroundDark else RetroBackgroundLight,
          backdropBottom = if (darkTheme) Color(0xFF1F1B12) else Color(0xFFEBDDC0),
          useRetroMonospaceMeta = true,
        )
      ThemeStyle.CYBER_SYNTH ->
        NudgeThemeSpec(
          style = themeStyle,
          isDark = darkTheme,
          cardCornerRadius = 14.dp,
          pinnedCornerRadius = 18.dp,
          completedCornerRadius = 10.dp,
          cardBorderWidth = 1.5.dp,
          glassAlpha = if (darkTheme) 0.90f else 0.96f,
          customBorderColor =
            if (darkTheme) CyberPrimaryDark.copy(alpha = 0.42f)
            else CyberOutlineLight.copy(alpha = 0.55f),
          backdropTop = if (darkTheme) Color(0xFF160B2E) else Color(0xFFEEE8FF),
          backdropBottom = if (darkTheme) Color(0xFF090B1A) else Color(0xFFE0F4FF),
          useRetroMonospaceMeta = true,
        )
      ThemeStyle.BOTANICAL ->
        NudgeThemeSpec(
          style = themeStyle,
          isDark = darkTheme,
          cardCornerRadius = 22.dp,
          pinnedCornerRadius = 28.dp,
          completedCornerRadius = 16.dp,
          cardBorderWidth = 1.dp,
          glassAlpha = 1f,
          customBorderColor = null,
          backdropTop = colorScheme.background,
          backdropBottom = colorScheme.background,
          useRetroMonospaceMeta = false,
        )
    }

  val accents =
    if (darkTheme) {
      ExpressiveAccents(
        errandsAccent = ExpressiveAmberDark,
        errandsContainer = ExpressiveAmberContainerDark,
      )
    } else {
      ExpressiveAccents(
        errandsAccent = ExpressiveAmberLight,
        errandsContainer = ExpressiveAmberContainerLight,
      )
    }

  CompositionLocalProvider(
    LocalExpressiveAccents provides accents,
    LocalNudgeThemeSpec provides themeSpec,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = shapes,
      content = content,
    )
  }
}
