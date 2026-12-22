package com.example.pirlometro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import com.example.ui.theme.LocalInstrumentColors
import com.example.ui.theme.ShareTechMonoFontFamily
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

  val infiniteTransition = rememberInfiniteTransition(label = "hud_reactor")
  val ringRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = if (isScanning) 3200 else 16000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "ring_rotation",
    )

  val animatedNeedleValue by
    animateFloatAsState(
      targetValue = needleValue,
      animationSpec =
        if (isScanning) {
          spring(dampingRatio = 0.42f, stiffness = 280f)
        } else {
          spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessLow)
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
              SeverityLevel.LOW -> instrument.zoneLow
              SeverityLevel.MEDIUM -> instrument.zoneMid
              SeverityLevel.HIGH -> instrument.zoneHigh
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
      is ScanPhase.Idle -> "--"
      is ScanPhase.Scanning -> phase.liveScore.toString().padStart(2, '0')
      is ScanPhase.Result -> phase.score.toString().padStart(2, '0')
    }

  val gaugeDescription =
    when (phase) {
      is ScanPhase.Idle -> "Scala olografica del Pirlometro da 1 a 100, pronto per la misurazione"
      is ScanPhase.Scanning -> "Misurazione in corso, valore istantaneo ${phase.liveScore}"
      is ScanPhase.Result -> "Risultato Pirlometro: ${phase.score} su 100, ${phase.verdict.title}"
    }

  val outerCorner = if (compact) 10.dp else 14.dp
  val innerPadding = if (compact) 10.dp else 14.dp
  val oledVerticalPad = if (compact) 8.dp else 11.dp
  val digitalFontSize = if (compact) 28.sp else 36.sp

  Surface(
    modifier = modifier.semantics { contentDescription = gaugeDescription },
    shape = RoundedCornerShape(outerCorner),
    color = instrument.chassisInner,
    border = BorderStroke(1.2.dp, ledColor.copy(alpha = 0.45f)),
    tonalElevation = 4.dp,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .hudCornerBrackets(color = ledColor.copy(alpha = 0.9f), bracketLength = 16.dp)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  instrument.arcPrimary.copy(alpha = 0.08f),
                  instrument.chassisInner,
                )
            )
          )
          .padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Holographic Arc-Reactor analog dial window
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(dialAspectRatio)
            .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(instrument.dialFaceCenter, instrument.dialFaceEdge),
                radius = 650f,
              )
            )
            .border(
              1.dp,
              instrument.arcPrimary.copy(alpha = 0.45f),
              RoundedCornerShape(if (compact) 8.dp else 10.dp),
            )
      ) {
        val dialScale = (maxWidth / 320.dp).coerceIn(0.75f, 1.35f)
        val labelFontSp = (11f * dialScale).coerceIn(8.5f, 14f).sp
        val unitFontSp = (9.5f * dialScale).coerceIn(7.5f, 12f).sp

        val labelTextStyle =
          TextStyle(
            fontFamily = ShareTechMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = labelFontSp,
            color = instrument.dialInk,
          )
        val unitTextStyle =
          TextStyle(
            fontFamily = ShareTechMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = unitFontSp,
            letterSpacing = 1.6.sp,
            color = instrument.dialSubtleInk,
          )

        Canvas(modifier = Modifier.fillMaxSize()) {
          drawJarvisDial(
            needleValue = animatedNeedleValue,
            ringRotation = ringRotation,
            isScanning = isScanning,
            activeColor = ledColor,
            textMeasurer = textMeasurer,
            labelTextStyle = labelTextStyle,
            unitTextStyle = unitTextStyle,
            arcPrimary = instrument.arcPrimary,
            arcGold = instrument.arcGold,
            dialInk = instrument.dialInk,
            zoneLow = instrument.zoneLow,
            zoneMid = instrument.zoneMid,
            zoneHigh = instrument.zoneHigh,
            needleColor = instrument.needle,
            needleGlow = instrument.needleGlow,
          )
        }
      }

      Spacer(modifier = Modifier.height(if (compact) 10.dp else 12.dp))

      // Holographic telemetry readout bar
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(instrument.oledBackground)
            .border(1.dp, instrument.oledBorder, RoundedCornerShape(8.dp))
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
                    Modifier.size(8.dp)
                      .clip(CircleShape)
                      .background(ledColor)
                      .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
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
                    is ScanPhase.Idle -> instrument.arcPrimary.copy(alpha = 0.7f)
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
                modifier = Modifier.padding(bottom = if (compact) 4.dp else 6.dp),
              )
            }
          }

          if (phase is ScanPhase.Scanning) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { phase.progress },
              modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
              color = instrument.ledScanning,
              trackColor = instrument.arcPrimary.copy(alpha = 0.18f),
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawJarvisDial(
  needleValue: Float,
  ringRotation: Float,
  isScanning: Boolean,
  activeColor: Color,
  textMeasurer: TextMeasurer,
  labelTextStyle: TextStyle,
  unitTextStyle: TextStyle,
  arcPrimary: Color,
  arcGold: Color,
  dialInk: Color,
  zoneLow: Color,
  zoneMid: Color,
  zoneHigh: Color,
  needleColor: Color,
  needleGlow: Color,
) {
  val centerX = size.width * 0.5f
  val pivotY = size.height * 0.85f
  val radius = min(size.width * 0.40f, size.height * 0.72f)
  val center = Offset(centerX, pivotY)

  // Faint radial crosshair lines behind dial
  drawLine(
    color = arcPrimary.copy(alpha = 0.10f),
    start = Offset(centerX, 0f),
    end = Offset(centerX, size.height),
    strokeWidth = 1.dp.toPx(),
  )
  drawLine(
    color = arcPrimary.copy(alpha = 0.10f),
    start = Offset(0f, pivotY),
    end = Offset(size.width, pivotY),
    strokeWidth = 1.dp.toPx(),
  )

  // Rotating holographic dashed rings (Arc Reactor style)
  val outerHoloR = radius * 0.55f
  val segmentCount = 6
  for (i in 0 until segmentCount) {
    val start = ringRotation + i * (360f / segmentCount)
    drawArcSegment(
      center = center,
      radius = outerHoloR,
      startAngle = start,
      sweepAngle = 32f,
      color = arcPrimary.copy(alpha = if (isScanning) 0.55f else 0.25f),
      strokeWidth = (radius * 0.018f).coerceAtLeast(1.5.dp.toPx()),
    )
  }

  // Counter-rotating inner segmented ring
  val innerHoloR = radius * 0.42f
  for (i in 0 until 4) {
    val start = -ringRotation * 1.4f + i * 90f
    drawArcSegment(
      center = center,
      radius = innerHoloR,
      startAngle = start,
      sweepAngle = 48f,
      color = arcGold.copy(alpha = if (isScanning) 0.5f else 0.22f),
      strokeWidth = (radius * 0.015f).coerceAtLeast(1.2.dp.toPx()),
    )
  }

  // Subtle corner coordinate reticles inside dial window
  val inset = 10.dp.toPx()
  val markLen = 8.dp.toPx()
  val markColor = arcPrimary.copy(alpha = 0.5f)
  listOf(
      Pair(Offset(inset, inset), Pair(1f, 1f)),
      Pair(Offset(size.width - inset, inset), Pair(-1f, 1f)),
      Pair(Offset(inset, size.height - inset), Pair(1f, -1f)),
      Pair(Offset(size.width - inset, size.height - inset), Pair(-1f, -1f)),
    )
    .forEach { (pt, dir) ->
      drawLine(markColor, pt, Offset(pt.x + markLen * dir.first, pt.y), 1.2.dp.toPx())
      drawLine(markColor, pt, Offset(pt.x, pt.y + markLen * dir.second), 1.2.dp.toPx())
    }

  // Outer glowing cyan zone track
  val zoneArcRadius = radius * 0.72f
  val zoneStrokeWidth = (radius * 0.06f).coerceAtLeast(4.dp.toPx())
  val angle1 = valueToDialAngle(1f)
  val angle30 = valueToDialAngle(30f)
  val angle65 = valueToDialAngle(65f)
  val angle100 = valueToDialAngle(100f)

  // Subtle glow backing behind colored arcs
  drawArcSegment(
    center = center,
    radius = zoneArcRadius,
    startAngle = angle1,
    sweepAngle = angle100 - angle1,
    color = arcPrimary.copy(alpha = 0.14f),
    strokeWidth = zoneStrokeWidth * 2.1f,
  )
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
    color = zoneMid.copy(alpha = 0.88f),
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

  // Dynamic illuminated arc sweep following needle
  val needleAngle = valueToDialAngle(needleValue)
  drawArcSegment(
    center = center,
    radius = radius * 0.62f,
    startAngle = angle1,
    sweepAngle = (needleAngle - angle1).coerceAtLeast(1f),
    color = activeColor.copy(alpha = 0.65f),
    strokeWidth = (radius * 0.028f).coerceAtLeast(2.dp.toPx()),
  )

  // Crisp outer holographic baseline arc
  val tickBaseRadius = radius * 0.81f
  drawArcSegment(
    center = center,
    radius = tickBaseRadius,
    startAngle = SCALE_START_ANGLE,
    sweepAngle = SCALE_SWEEP_ANGLE,
    color = arcPrimary.copy(alpha = 0.65f),
    strokeWidth = (radius * 0.012f).coerceIn(1.dp.toPx(), 2.dp.toPx()),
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
      color = arcPrimary.copy(alpha = if (isMidFive) 0.72f else 0.35f),
      start = start,
      end = end,
      strokeWidth = if (isMidFive) 1.3.dp.toPx() else 0.8.dp.toPx(),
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
        tickValue in 30..60 -> arcGold
        else -> dialInk
      }
    drawLine(
      color = tickColor,
      start = start,
      end = end,
      strokeWidth = (radius * 0.018f).coerceIn(1.5.dp.toPx(), 2.6.dp.toPx()),
      cap = StrokeCap.Round,
    )

    val labelText = tickValue.toString()
    val measured = textMeasurer.measure(text = labelText, style = labelTextStyle.copy(color = tickColor))
    val labelRadius = tickBaseRadius + radius * 0.175f
    val lx = centerX + (labelRadius * cos(rad)).toFloat() - measured.size.width / 2f
    val ly = pivotY + (labelRadius * sin(rad)).toFloat() - measured.size.height / 2f
    drawText(textLayoutResult = measured, topLeft = Offset(lx, ly))
  }

  // Dial center HUD telemetry stamp
  val stampMeasured = textMeasurer.measure(text = "MARK-PR100 // PRL", style = unitTextStyle)
  drawText(
    textLayoutResult = stampMeasured,
    topLeft =
      Offset(
        centerX - stampMeasured.size.width / 2f,
        pivotY - radius * 0.34f - stampMeasured.size.height / 2f,
      ),
  )

  // Glowing laser needle
  val needleAngleRad = needleAngle * (PI / 180.0)
  val cosA = cos(needleAngleRad).toFloat()
  val sinA = sin(needleAngleRad).toFloat()
  val perpX = -sinA
  val perpY = cosA

  val needleLength = radius * 0.87f
  val tailLength = radius * 0.10f
  val tip = Offset(centerX + needleLength * cosA, pivotY + needleLength * sinA)
  val tail = Offset(centerX - tailLength * cosA, pivotY - tailLength * sinA)

  // Outer needle bloom
  drawLine(
    color = needleGlow,
    start = center,
    end = tip,
    strokeWidth = (radius * 0.07f).coerceIn(5.dp.toPx(), 10.dp.toPx()),
    cap = StrokeCap.Round,
  )

  // Tapered needle polygon
  val baseHalfWidth = (radius * 0.022f).coerceIn(1.8.dp.toPx(), 3.6.dp.toPx())
  val tipHalfWidth = (radius * 0.006f).coerceIn(0.6.dp.toPx(), 1.1.dp.toPx())
  val needlePath =
    Path().apply {
      moveTo(tail.x + perpX * baseHalfWidth, tail.y + perpY * baseHalfWidth)
      lineTo(tip.x + perpX * tipHalfWidth, tip.y + perpY * tipHalfWidth)
      lineTo(tip.x - perpX * tipHalfWidth, tip.y - perpY * tipHalfWidth)
      lineTo(tail.x - perpX * baseHalfWidth, tail.y - perpY * baseHalfWidth)
      close()
    }
  drawPath(path = needlePath, color = needleColor)

  // Precision tip beacon dot
  drawCircle(color = Color.White, radius = (radius * 0.016f).coerceAtLeast(1.8.dp.toPx()), center = tip)

  // Concentric Arc Reactor pivot core
  val pivotRadius = (radius * 0.115f).coerceIn(10.dp.toPx(), 17.dp.toPx())
  drawCircle(color = arcPrimary.copy(alpha = 0.25f), radius = pivotRadius * 1.4f, center = center)
  drawCircle(color = Color(0xFF041424), radius = pivotRadius, center = center)
  drawCircle(
    color = arcPrimary,
    radius = pivotRadius,
    center = center,
    style = Stroke(width = 1.6.dp.toPx()),
  )
  drawCircle(
    color = arcGold,
    radius = pivotRadius * 0.62f,
    center = center,
    style = Stroke(width = 1.2.dp.toPx()),
  )
  drawCircle(color = Color(0xFFB5F9FF), radius = pivotRadius * 0.34f, center = center)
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
