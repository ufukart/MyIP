package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ZumboExtendedColors(
  val ambientGlowPrimary: Color,
  val ambientGlowSecondary: Color,
  val cardBorder: Color,
  val statusConnected: Color,
  val statusConnectedContainer: Color,
  val statusLoading: Color,
  val statusLoadingContainer: Color,
  val statusError: Color,
  val statusErrorContainer: Color
)

val LocalZumboColors =
  staticCompositionLocalOf {
    ZumboExtendedColors(
      ambientGlowPrimary = ElectricCyan,
      ambientGlowSecondary = BrightTeal,
      cardBorder = ConsoleBorder,
      statusConnected = EmeraldLive,
      statusConnectedContainer = EmeraldContainer,
      statusLoading = AmberLoading,
      statusLoadingContainer = AmberContainer,
      statusError = CoralError,
      statusErrorContainer = CoralContainer
    )
  }

private val ZumboDarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBackground,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = StarlightWhite,
    secondary = BrightTeal,
    onSecondary = ObsidianBackground,
    secondaryContainer = ConsoleSurfaceElevated,
    onSecondaryContainer = SoftSlate,
    background = ObsidianBackground,
    onBackground = StarlightWhite,
    surface = ConsoleSurface,
    onSurface = StarlightWhite,
    surfaceVariant = ConsoleSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = ConsoleBorder,
    outlineVariant = MidnightNavy,
    error = CoralError,
    onError = ObsidianBackground,
    errorContainer = CoralContainer,
    onErrorContainer = StarlightWhite
  )

@Composable
fun ZumboIpTheme(content: @Composable () -> Unit) {
  val extendedColors =
    ZumboExtendedColors(
      ambientGlowPrimary = ElectricCyan,
      ambientGlowSecondary = BrightTeal,
      cardBorder = ConsoleBorder,
      statusConnected = EmeraldLive,
      statusConnectedContainer = EmeraldContainer,
      statusLoading = AmberLoading,
      statusLoadingContainer = AmberContainer,
      statusError = CoralError,
      statusErrorContainer = CoralContainer
    )

  CompositionLocalProvider(LocalZumboColors provides extendedColors) {
    MaterialTheme(
      colorScheme = ZumboDarkColorScheme,
      typography = AppTypography,
      content = content
    )
  }
}

object ZumboTheme {
  val extendedColors: ZumboExtendedColors
    @Composable get() = LocalZumboColors.current
}
