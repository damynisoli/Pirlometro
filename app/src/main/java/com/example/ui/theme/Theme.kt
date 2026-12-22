package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val JarvisDarkColorScheme =
  darkColorScheme(
    primary = ArcCyan,
    onPrimary = HudVoidDeep,
    primaryContainer = HudPanelElevated,
    onPrimaryContainer = ArcCyanBright,
    secondary = ReactorGold,
    onSecondary = HudVoidDeep,
    secondaryContainer = Color(0xFF2B2004),
    onSecondaryContainer = ReactorGoldBright,
    tertiary = JarvisEmerald,
    onTertiary = HudVoidDeep,
    background = HudVoidDeep,
    onBackground = HudTextPrimary,
    surface = HudPanelGlass,
    onSurface = HudTextPrimary,
    surfaceVariant = HudPanelElevated,
    onSurfaceVariant = HudTextSecondary,
    outline = HudBorderCyan,
    error = JarvisCrimson,
    onError = Color.White,
  )

private val HudShapes =
  Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
  )

@Composable
fun PirlometroTheme(
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalInstrumentColors provides JarvisInstrumentColors) {
    MaterialTheme(
      colorScheme = JarvisDarkColorScheme,
      typography = AppTypography,
      shapes = HudShapes,
      content = content,
    )
  }
}
