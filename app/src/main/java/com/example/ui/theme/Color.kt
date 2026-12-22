package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// J.A.R.V.I.S. / Iron Man holographic HUD palette
val HudVoidDeep = Color(0xFF020812)
val HudVoidMid = Color(0xFF051120)
val HudPanelGlass = Color(0xD9071A2E)
val HudPanelElevated = Color(0xE60B243D)
val HudBorderCyan = Color(0xFF1D6A8A)

val ArcCyan = Color(0xFF00E5FF)
val ArcCyanBright = Color(0xFF6EF7FF)
val ArcCyanDim = Color(0xFF008BA3)
val ReactorGold = Color(0xFFFFB300)
val ReactorGoldBright = Color(0xFFFFD54F)
val ReactorGoldDim = Color(0xFF7A5200)
val JarvisCrimson = Color(0xFFFF2E4C)
val JarvisEmerald = Color(0xFF00F0B5)

val HudTextPrimary = Color(0xFFE6FAFF)
val HudTextSecondary = Color(0xFF83B8CA)
val HudGridLine = Color(0x1800E5FF)

@Immutable
data class InstrumentColors(
  val chassisOuter: Color,
  val chassisInner: Color,
  val bezel: Color,
  val hairlineBorder: Color,
  val dialFaceCenter: Color,
  val dialFaceEdge: Color,
  val dialInk: Color,
  val dialSubtleInk: Color,
  val zoneLow: Color,
  val zoneMid: Color,
  val zoneHigh: Color,
  val needle: Color,
  val needleGlow: Color,
  val oledBackground: Color,
  val oledBorder: Color,
  val ledReady: Color,
  val ledScanning: Color,
  val ledAlert: Color,
  val arcPrimary: Color,
  val arcGold: Color,
  val gridLine: Color,
)

val JarvisInstrumentColors =
  InstrumentColors(
    chassisOuter = HudVoidDeep,
    chassisInner = HudPanelGlass,
    bezel = HudPanelElevated,
    hairlineBorder = HudBorderCyan,
    dialFaceCenter = Color(0xFF07233B),
    dialFaceEdge = Color(0xFF020B16),
    dialInk = ArcCyanBright,
    dialSubtleInk = HudTextSecondary,
    zoneLow = JarvisEmerald,
    zoneMid = ReactorGold,
    zoneHigh = JarvisCrimson,
    needle = ReactorGoldBright,
    needleGlow = ReactorGold.copy(alpha = 0.45f),
    oledBackground = Color(0xCC020914),
    oledBorder = ArcCyan.copy(alpha = 0.45f),
    ledReady = ArcCyan,
    ledScanning = ReactorGold,
    ledAlert = JarvisCrimson,
    arcPrimary = ArcCyan,
    arcGold = ReactorGold,
    gridLine = HudGridLine,
  )

// Keep aliases for backward compatibility inside Theme.kt
val DarkInstrumentColors = JarvisInstrumentColors
val LightInstrumentColors = JarvisInstrumentColors

val LocalInstrumentColors = staticCompositionLocalOf { JarvisInstrumentColors }
