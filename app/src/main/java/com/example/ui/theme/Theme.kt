package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PirlometroDarkColorScheme =
  darkColorScheme(
    primary = SignalVermilion,
    onPrimary = Color.White,
    primaryContainer = ChassisBezel,
    onPrimaryContainer = TextLightPrimary,
    secondary = AmberGlow,
    onSecondary = DialInk,
    secondaryContainer = Color(0xFF332611),
    onSecondaryContainer = AmberGlow,
    tertiary = MintLed,
    onTertiary = DialInk,
    background = ChassisDeep,
    onBackground = TextLightPrimary,
    surface = ChassisPanel,
    onSurface = TextLightPrimary,
    surfaceVariant = ChassisBezel,
    onSurfaceVariant = TextLightSecondary,
    outline = ChassisBorder,
    error = CrimsonAlert,
    onError = Color.White,
  )

private val PirlometroLightColorScheme =
  lightColorScheme(
    primary = SignalVermilionDark,
    onPrimary = Color.White,
    primaryContainer = LightBezel,
    onPrimaryContainer = LightInk,
    secondary = Color(0xFFD98200),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE7C2),
    onSecondaryContainer = Color(0xFF4A2B00),
    tertiary = EmeraldSafe,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightPanel,
    onSurface = LightInk,
    surfaceVariant = LightBezel,
    onSurfaceVariant = LightInkSecondary,
    outline = Color(0xFFC8C1B2),
    error = CrimsonAlert,
    onError = Color.White,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun PirlometroTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) PirlometroDarkColorScheme else PirlometroLightColorScheme
  val instrumentColors = if (darkTheme) DarkInstrumentColors else LightInstrumentColors

  CompositionLocalProvider(LocalInstrumentColors provides instrumentColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
