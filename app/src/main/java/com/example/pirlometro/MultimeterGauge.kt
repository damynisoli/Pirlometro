package com.example.pirlometro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalInstrumentColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val SCALE_START_ANGLE = 200f
private const val SCALE_SWEEP_ANGLE = 140f
private val MAJOR_TICKS = listOf(1, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100)

fun valueToDialAngle(value: Float): Float {
  val clamped = value.coerceIn(1f, 100f)
  val fraction = (clamped - 1f) / 99f
  return SCALE_START_ANGLE + fraction * SCALE_SWEEP_ANGLE
}

@Composable
fun MultimeterGauge(
  needleValue: Float,
  phase: ScanPhase,
  modifier: Modifier = Modifier,
  dialAspectRatio: Float = 1.44f,
  compact: Boolean = false,
) {
  val instrument = LocalInstrumentColors.current
  val textMeasurer = rememberTextMeasurer()
  val isScanning = phase is ScanPhase.Scanning

  val animatedNeedleValue by
    animateFloatAsState(
      targetValue = needleValue,
      animationSpec =
        if (isScanning) {
          spring(
            dampingRatio = 0.42f,
            stiffness = 280f,
          )
        } else {
          spring(
            dampingRatio = 0.56f,
            stiffness = Spring.StiffnessLow,
          )
        },
      label = "needle_value",
    )

  val ledColor by
    animateColorAsState(
      targetValue =
        when (phase) {
          is ScanPhase.Idle -> instrument.ledReady
          is ScanPhase.Scanning -> instrument.ledScanning
          is ScanPhase.Result ->
            when (phase.verdict.severity) {
              SeverityLevel.LOW -> instrument.ledReady
              SeverityLevel.MEDIUM -> instrument.ledScanning
              SeverityLevel.HIGH -> instrument.ledAlert
            }
        },
      animationSpec = tween(250),
      label = "led_color",
    )

  val statusText =
    when (phase) {
      is ScanPhase.Idle -> stringResource(R.string.status_standby)
      is ScanPhase.Scanning -> stringResource(R.string.status_scanning)
      is ScanPhase.Result -> stringResource(R.string.status_result)
    }

  val digitalDisplay =
    when (phase) {
      is ScanPhase.Idle -> "---"
      is ScanPhase.Scanning -> phase.liveScore.toString().padStart(2, '0')
      is ScanPhase.Result -> phase.score.toString().padStart(2, '0')
    }

  val gaugeDescription =
    when (phase) {
      is ScanPhase.Idle -> "Scala del Pirlometro da 1 a 100, pronto per la misurazione"
      is ScanPhase.Scanning -> "Misurazione in corso, valore istantaneo ${phase.liveScore}"
      is ScanPhase.Result -> "Risultato Pirlometro: ${phase.score} su 100, ${phase.verdict.title}"
    }

  val outerCorner = if (compact) 22.dp else 28.dp
  val innerPadding = if (compact) 11.dp else 16.dp
  val oledVerticalPad = if (compact) 8.dp else 12.dp
  val digitalFontSize = if (compact) 30.sp else 38.sp

  Surface(
    modifier = modifier.semantics { contentDescription = gaugeDescription },
    shape = RoundedCornerShape(outerCorner),
    color = instrument.chassisInner,
    border = BorderStroke(1.5.dp, instrument.hairlineBorder),
    tonalElevation = 6.dp,
    shadowElevation = 12.dp,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(instrument.bezel.copy(alpha = 0.45f), instrument.chassisInner)
            )
          )
          .padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top analog dial window adapts to available gauge width
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(dialAspectRatio)
            .clip(RoundedCornerShape(if (compact) 16.dp else 20.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(instrument.dialFaceCenter, instrument.dialFaceEdge)
              )
            )
            .border(
              2.dp,
              instrument.hairlineBorder,
              RoundedCornerShape(if (compact) 16.dp else 20.dp),
            )
      ) {
        val dialScale = (maxWidth / 320.dp).coerceIn(0.75f, 1.35f)
        val labelFontSp = (11f * dialScale).coerceIn(8.5f, 14f).sp
        val unitFontSp = (9f * dialScale).coerceIn(7.5f, 11.5f).sp

        val labelTextStyle =
          TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = labelFontSp,
            color = instrument.dialInk,
          )
        val unitTextStyle =
          TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = unitFontSp,
            letterSpacing = 1.1.sp,
            color = instrument.dialSubtleInk,
          )

        Canvas(modifier = Modifier.fillMaxSize()) {
          drawVintageModernDial(
            needleValue = animatedNeedleValue,
            textMeasurer = textMeasurer,
            labelTextStyle = labelTextStyle,
            unitTextStyle = unitTextStyle,
            dialInk = instrument.dialInk,
            dialSubtleInk = instrument.dialSubtleInk,
            zoneLow = instrument.zoneLow,
            zoneMid = instrument.zoneMid,
            zoneHigh = instrument.zoneHigh,
            needleColor = instrument.needle,
            needleGlow = instrument.needleGlow,
            bezelColor = instrument.bezel,
            borderColor = instrument.hairlineBorder,
          )
        }
      }

      Spacer(modifier = Modifier.height(if (compact) 10.dp else 14.dp))

      // Bottom recessed OLED digital readout strip
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(instrument.oledBackground)
            .border(1.dp, instrument.oledBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = oledVerticalPad)
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier.size(9.dp)
                      .clip(CircleShape)
                      .background(ledColor)
                      .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = statusText,
                  style = MaterialTheme.typography.labelMedium,
                  color = ledColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Text(
                text =
                  when (phase) {
                    is ScanPhase.Scanning -> phase.statusCaption
                    is ScanPhase.Result -> phase.verdict.tierLabel
                    is ScanPhase.Idle -> stringResource(R.string.scale_unit)
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = digitalDisplay,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = digitalFontSize),
                color =
                  when (phase) {
                    is ScanPhase.Idle -> MaterialTheme.colorScheme.onSurfaceVariant
                    is ScanPhase.Scanning -> instrument.ledScanning
                    is ScanPhase.Result -> ledColor
                  },
                maxLines = 1,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "/100",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(bottom = if (compact) 5.dp else 7.dp),
              )
            }
          }

          if (phase is ScanPhase.Scanning) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { phase.progress },
              modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
              color = instrument.ledScanning,
              trackColor = instrument.oledBorder,
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawVintageModernDial(
  needleValue: Float,
  textMeasurer: TextMeasurer,
  labelTextStyle: TextStyle,
  unitTextStyle: TextStyle,
  dialInk: Color,
  dialSubtleInk: Color,
  zoneLow: Color,
  zoneMid: Color,
  zoneHigh: Color,
  needleColor: Color,
  needleGlow: Color,
  bezelColor: Color,
  borderColor: Color,
) {
  val centerX = size.width * 0.5f
  val pivotY = size.height * 0.85f
  // Constrain radius so the 200°..340° arc + outer labels always fit comfortably in any aspect ratio
  val radius = min(size.width * 0.40f, size.height * 0.72f)
  val center = Offset(centerX, pivotY)

  // Subtle corner mounting screws inside dial frame
  val screwInset = (min(size.width, size.height) * 0.065f).coerceIn(8.dp.toPx(), 16.dp.toPx())
  val screwRadius = (radius * 0.025f).coerceIn(2.dp.toPx(), 4.dp.toPx())
  listOf(
      Offset(screwInset, screwInset),
      Offset(size.width - screwInset, screwInset),
      Offset(screwInset, size.height - screwInset),
      Offset(size.width - screwInset, size.height - screwInset),
    )
    .forEach { pos ->
      drawCircle(color = dialSubtleInk.copy(alpha = 0.25f), radius = screwRadius, center = pos)
      drawLine(
        color = dialSubtleInk.copy(alpha = 0.45f),
        start = Offset(pos.x - screwRadius * 0.6f, pos.y - screwRadius * 0.6f),
        end = Offset(pos.x + screwRadius * 0.6f, pos.y + screwRadius * 0.6f),
        strokeWidth = 1.dp.toPx(),
      )
    }

  // Color-coded zone arcs (1-30 green, 30-65 amber, 65-100 red)
  val zoneArcRadius = radius * 0.72f
  val zoneStrokeWidth = (radius * 0.065f).coerceAtLeast(4.dp.toPx())
  val angle1 = valueToDialAngle(1f)
  val angle30 = valueToDialAngle(30f)
  val angle65 = valueToDialAngle(65f)
  val angle100 = valueToDialAngle(100f)

  drawArcSegment(
    center = center,
    radius = zoneArcRadius,
    startAngle = angle1,
    sweepAngle = angle30 - angle1,
    color = zoneLow.copy(alpha = 0.85f),
    strokeWidth = zoneStrokeWidth,
  )
  drawArcSegment(
    center = center,
    radius = zoneArcRadius,
    startAngle = angle30,
    sweepAngle = angle65 - angle30,
    color = zoneMid.copy(alpha = 0.90f),
    strokeWidth = zoneStrokeWidth,
  )
  drawArcSegment(
    center = center,
    radius = zoneArcRadius,
    startAngle = angle65,
    sweepAngle = angle100 - angle65,
    color = zoneHigh.copy(alpha = 0.90f),
    strokeWidth = zoneStrokeWidth,
  )

  // Classic multimeter anti-parallax mirror arc inside the colored zones
  val mirrorRadius = radius * 0.61f
  drawArcSegment(
    center = center,
    radius = mirrorRadius,
    startAngle = SCALE_START_ANGLE + 1f,
    sweepAngle = SCALE_SWEEP_ANGLE - 2f,
    color = Color(0xFFB5BFC9).copy(alpha = 0.55f),
    strokeWidth = (radius * 0.045f).coerceAtLeast(3.dp.toPx()),
  )
  drawArcSegment(
    center = center,
    radius = mirrorRadius,
    startAngle = SCALE_START_ANGLE + 1f,
    sweepAngle = SCALE_SWEEP_ANGLE - 2f,
    color = dialSubtleInk.copy(alpha = 0.25f),
    strokeWidth = 1.dp.toPx(),
  )

  // Outer crisp scale baseline arc
  val tickBaseRadius = radius * 0.81f
  drawArcSegment(
    center = center,
    radius = tickBaseRadius,
    startAngle = SCALE_START_ANGLE,
    sweepAngle = SCALE_SWEEP_ANGLE,
    color = dialInk,
    strokeWidth = (radius * 0.015f).coerceIn(1.2.dp.toPx(), 2.5.dp.toPx()),
  )

  // Minor & medium ticks across 1..100
  for (v in 2..98 step 2) {
    if (v % 10 == 0) continue
    val isMidFive = (v % 5 == 0)
    val rad = valueToDialAngle(v.toFloat()) * (PI / 180.0)
    val innerR = tickBaseRadius - radius * if (isMidFive) 0.055f else 0.032f
    val outerR = tickBaseRadius + radius * if (isMidFive) 0.05f else 0.03f
    val start = Offset(centerX + (innerR * cos(rad)).toFloat(), pivotY + (innerR * sin(rad)).toFloat())
    val end = Offset(centerX + (outerR * cos(rad)).toFloat(), pivotY + (outerR * sin(rad)).toFloat())
    drawLine(
      color = dialInk.copy(alpha = if (isMidFive) 0.72f else 0.45f),
      start = start,
      end = end,
      strokeWidth = if (isMidFive) 1.4.dp.toPx() else 0.9.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }

  // Major labeled ticks: 1, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100
  MAJOR_TICKS.forEach { tickValue ->
    val rad = valueToDialAngle(tickValue.toFloat()) * (PI / 180.0)
    val innerR = tickBaseRadius - radius * 0.075f
    val outerR = tickBaseRadius + radius * 0.075f
    val start = Offset(centerX + (innerR * cos(rad)).toFloat(), pivotY + (innerR * sin(rad)).toFloat())
    val end = Offset(centerX + (outerR * cos(rad)).toFloat(), pivotY + (outerR * sin(rad)).toFloat())

    val tickColor =
      when {
        tickValue >= 70 -> zoneHigh
        tickValue == 1 -> zoneLow
        else -> dialInk
      }
    drawLine(
      color = tickColor,
      start = start,
      end = end,
      strokeWidth = (radius * 0.018f).coerceIn(1.5.dp.toPx(), 2.8.dp.toPx()),
      cap = StrokeCap.Round,
    )

    // Draw tick number cleanly outside outerR
    val labelText = tickValue.toString()
    val measured = textMeasurer.measure(text = labelText, style = labelTextStyle.copy(color = tickColor))
    val labelRadius = tickBaseRadius + radius * 0.175f
    val lx = centerX + (labelRadius * cos(rad)).toFloat() - measured.size.width / 2f
    val ly = pivotY + (labelRadius * sin(rad)).toFloat() - measured.size.height / 2f
    drawText(textLayoutResult = measured, topLeft = Offset(lx, ly))
  }

  // Dial center stamp ("PRL ×100")
  val stampMeasured = textMeasurer.measure(text = "PRL ×100", style = unitTextStyle)
  drawText(
    textLayoutResult = stampMeasured,
    topLeft =
      Offset(
        centerX - stampMeasured.size.width / 2f,
        pivotY - radius * 0.40f - stampMeasured.size.height / 2f,
      ),
  )

  // Needle geometry scaled proportionally to radius
  val needleAngleRad = valueToDialAngle(needleValue) * (PI / 180.0)
  val cosA = cos(needleAngleRad).toFloat()
  val sinA = sin(needleAngleRad).toFloat()
  val perpX = -sinA
  val perpY = cosA

  val needleLength = radius * 0.87f
  val tailLength = radius * 0.12f
  val tip = Offset(centerX + needleLength * cosA, pivotY + needleLength * sinA)
  val tail = Offset(centerX - tailLength * cosA, pivotY - tailLength * sinA)

  // Soft dial shadow behind needle
  val shadowOffset = Offset(2.5.dp.toPx(), 3.5.dp.toPx())
  drawLine(
    color = Color.Black.copy(alpha = 0.20f),
    start = tail + shadowOffset,
    end = tip + shadowOffset,
    strokeWidth = (radius * 0.03f).coerceIn(2.5.dp.toPx(), 4.5.dp.toPx()),
    cap = StrokeCap.Round,
  )

  // Needle glow halo
  drawLine(
    color = needleGlow,
    start = center,
    end = tip,
    strokeWidth = (radius * 0.06f).coerceIn(5.dp.toPx(), 9.dp.toPx()),
    cap = StrokeCap.Round,
  )

  // Tapered needle polygon
  val baseHalfWidth = (radius * 0.025f).coerceIn(2.dp.toPx(), 4.dp.toPx())
  val tipHalfWidth = (radius * 0.007f).coerceIn(0.6.dp.toPx(), 1.2.dp.toPx())
  val needlePath =
    Path().apply {
      moveTo(tail.x + perpX * baseHalfWidth, tail.y + perpY * baseHalfWidth)
      lineTo(tip.x + perpX * tipHalfWidth, tip.y + perpY * tipHalfWidth)
      lineTo(tip.x - perpX * tipHalfWidth, tip.y - perpY * tipHalfWidth)
      lineTo(tail.x - perpX * baseHalfWidth, tail.y - perpY * baseHalfWidth)
      close()
    }
  drawPath(path = needlePath, color = needleColor)

  // Center pivot cap proportional to dial radius
  val pivotRadius = (radius * 0.105f).coerceIn(9.dp.toPx(), 16.dp.toPx())
  drawCircle(
    color = Color.Black.copy(alpha = 0.25f),
    radius = pivotRadius + 1.dp.toPx(),
    center = center + Offset(0f, 2.dp.toPx()),
  )
  drawCircle(color = bezelColor, radius = pivotRadius, center = center)
  drawCircle(
    color = borderColor,
    radius = pivotRadius,
    center = center,
    style = Stroke(width = 1.5.dp.toPx()),
  )
  drawCircle(color = needleColor, radius = pivotRadius * 0.43f, center = center)

  // Subtle retro glass sheen across upper dial
  val sheenPath =
    Path().apply {
      moveTo(0f, 0f)
      lineTo(size.width * 0.55f, 0f)
      lineTo(size.width * 0.20f, size.height)
      lineTo(0f, size.height)
      close()
    }
  drawPath(
    path = sheenPath,
    brush =
      Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.0f)),
        start = Offset.Zero,
        end = Offset(size.width * 0.45f, size.height * 0.85f),
      ),
  )

  // Subtle bottom bezel lip over pivot base
  drawRoundRect(
    color = bezelColor.copy(alpha = 0.14f),
    topLeft = Offset(0f, size.height - 6.dp.toPx()),
    size = Size(size.width, 6.dp.toPx()),
    cornerRadius = CornerRadius(0f, 0f),
  )
}

private fun DrawScope.drawArcSegment(
  center: Offset,
  radius: Float,
  startAngle: Float,
  sweepAngle: Float,
  color: Color,
  strokeWidth: Float,
) {
  drawArc(
    color = color,
    startAngle = startAngle,
    sweepAngle = sweepAngle,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2f, radius * 2f),
    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
  )
}
