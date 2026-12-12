package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core brand & instrument palette
val ChassisDeep = Color(0xFF0E1117)
val ChassisPanel = Color(0xFF171C25)
val ChassisBezel = Color(0xFF232A37)
val ChassisBorder = Color(0xFF343E52)

val SignalVermilion = Color(0xFFFF4D2D)
val SignalVermilionDark = Color(0xFFD9361A)
val AmberGlow = Color(0xFFFFB020)
val MintLed = Color(0xFF2CE69B)
val CrimsonAlert = Color(0xFFE03131)
val EmeraldSafe = Color(0xFF1F9D55)

val DialCream = Color(0xFFF5EFE0)
val DialCreamEdge = Color(0xFFE4DAC1)
val DialInk = Color(0xFF1A1E26)
val DialMutedInk = Color(0xFF5A6270)

val OledScreenBg = Color(0xFF0A0D12)
val OledScreenBorder = Color(0xFF2B3445)

val TextLightPrimary = Color(0xFFF2F4F8)
val TextLightSecondary = Color(0xFFA7B0C0)

val LightCanvas = Color(0xFFEDEAE2)
val LightPanel = Color(0xFFF9F7F1)
val LightBezel = Color(0xFFE2DDD1)
val LightInk = Color(0xFF161920)
val LightInkSecondary = Color(0xFF525A69)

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
)

val DarkInstrumentColors =
  InstrumentColors(
    chassisOuter = ChassisDeep,
    chassisInner = ChassisPanel,
    bezel = ChassisBezel,
    hairlineBorder = ChassisBorder,
    dialFaceCenter = DialCream,
    dialFaceEdge = DialCreamEdge,
    dialInk = DialInk,
    dialSubtleInk = DialMutedInk,
    zoneLow = EmeraldSafe,
    zoneMid = AmberGlow,
    zoneHigh = CrimsonAlert,
    needle = SignalVermilion,
    needleGlow = SignalVermilion.copy(alpha = 0.35f),
    oledBackground = OledScreenBg,
    oledBorder = OledScreenBorder,
    ledReady = MintLed,
    ledScanning = AmberGlow,
    ledAlert = SignalVermilion,
  )

val LightInstrumentColors =
  InstrumentColors(
    chassisOuter = LightCanvas,
    chassisInner = LightPanel,
    bezel = LightBezel,
    hairlineBorder = Color(0xFFC8C1B2),
    dialFaceCenter = DialCream,
    dialFaceEdge = DialCreamEdge,
    dialInk = DialInk,
    dialSubtleInk = DialMutedInk,
    zoneLow = EmeraldSafe,
    zoneMid = Color(0xFFD98200),
    zoneHigh = CrimsonAlert,
    needle = SignalVermilionDark,
    needleGlow = SignalVermilion.copy(alpha = 0.28f),
    oledBackground = OledScreenBg,
    oledBorder = ChassisBorder,
    ledReady = MintLed,
    ledScanning = AmberGlow,
    ledAlert = CrimsonAlert,
  )

val LocalInstrumentColors = staticCompositionLocalOf { DarkInstrumentColors }
