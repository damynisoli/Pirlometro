package com.example.pirlometro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalInstrumentColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

private data class BannerMessage(
  val caption: String,
  val subtitle: String,
  val url: String = AppLinks.SALOTTO_DEI_LIBRI_URL,
  val isDonation: Boolean = false,
)

private val bannerMessages =
  listOf(
    BannerMessage(
      caption = "Il salotto dei libri",
      subtitle = "Visita la pagina ufficiale e scopri tutte le novità",
    ),
    BannerMessage(
      caption = "Sfide e Sudoku per tutti",
      subtitle = "Allena la mente su Il salotto dei libri",
    ),
    BannerMessage(
      caption = "Per donazioni:",
      subtitle = "paypal.me/damynisoli • Sostieni il progetto",
      url = AppLinks.DONATIONS_PAYPAL_URL,
      isDonation = true,
    ),
    BannerMessage(
      caption = "Libri e quaderni low-content",
      subtitle = "Sfoglia il catalogo de Il salotto dei libri",
    ),
    BannerMessage(
      caption = "Idee regalo e passatempi",
      subtitle = "Tocca qui per aprire Il salotto dei libri",
    ),
    BannerMessage(
      caption = "Nuove uscite in arrivo",
      subtitle = "Segui la home de Il salotto dei libri",
    ),
  )

// Bright, vivid banner cycle palette: Blue -> Green -> Orange
private val BannerVividBlue = Color(0xFF007BFF)
private val BannerBrightBlue = Color(0xFF18E2FF)
private val BannerVividGreen = Color(0xFF00C853)
private val BannerBrightGreen = Color(0xFF69F0AE)
private val BannerVividOrange = Color(0xFFFF6D00)
private val BannerBrightOrange = Color(0xFFFFD149)

// Distinct donations banner palette: Royal Magenta -> Deep PayPal Indigo -> Warm Gold
private val DonationVividMagenta = Color(0xFFD81B60)
private val DonationBrightGold = Color(0xFFFFE082)
private val DonationVividIndigo = Color(0xFF005EA6)
private val DonationVividAmber = Color(0xFFFF8F00)

private fun sampleBannerColor(phase: Float, primary: Boolean): Color {
  val p = ((phase % 1f) + 1f) % 1f
  val c1 = if (primary) BannerVividBlue else BannerBrightBlue
  val c2 = if (primary) BannerVividGreen else BannerBrightGreen
  val c3 = if (primary) BannerVividOrange else BannerBrightOrange
  return when {
    p < 1f / 3f -> lerp(c1, c2, p * 3f)
    p < 2f / 3f -> lerp(c2, c3, (p - 1f / 3f) * 3f)
    else -> lerp(c3, c1, (p - 2f / 3f) * 3f)
  }
}

private fun sampleDonationBannerColor(phase: Float): Color {
  val p = ((phase % 1f) + 1f) % 1f
  return when {
    p < 1f / 3f -> lerp(DonationVividMagenta, DonationVividIndigo, p * 3f)
    p < 2f / 3f -> lerp(DonationVividIndigo, DonationVividAmber, (p - 1f / 3f) * 3f)
    else -> lerp(DonationVividAmber, DonationVividMagenta, (p - 2f / 3f) * 3f)
  }
}

@Composable
fun HudBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val instrument = LocalInstrumentColors.current
  Box(
    modifier =
      modifier.fillMaxSize()
        .background(instrument.chassisOuter)
        .drawBehind {
          // Subtle holographic radial reactor glow centered near upper third
          drawRect(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    instrument.arcPrimary.copy(alpha = 0.14f),
                    instrument.chassisOuter.copy(alpha = 0.0f),
                  ),
                center = Offset(size.width * 0.5f, size.height * 0.30f),
                radius = size.maxDimension * 0.65f,
              )
          )
          // Faint blueprint grid
          val step = 36.dp.toPx()
          val gridColor = instrument.gridLine
          var x = 0f
          while (x <= size.width) {
            drawLine(
              color = gridColor,
              start = Offset(x, 0f),
              end = Offset(x, size.height),
              strokeWidth = 0.8.dp.toPx(),
            )
            x += step
          }
          var y = 0f
          while (y <= size.height) {
            drawLine(
              color = gridColor,
              start = Offset(0f, y),
              end = Offset(size.width, y),
              strokeWidth = 0.8.dp.toPx(),
            )
            y += step
          }
          // Subtle horizontal scanline bands at edges
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    instrument.arcPrimary.copy(alpha = 0.06f),
                    Color.Transparent,
                    Color.Transparent,
                    instrument.arcGold.copy(alpha = 0.04f),
                  )
              )
          )
        },
    content = content,
  )
}

fun Modifier.hudCornerBrackets(
  color: Color,
  bracketLength: Dp = 14.dp,
  strokeWidth: Dp = 2.dp,
): Modifier = drawWithContent {
  drawContent()
  val len = bracketLength.toPx()
  val stroke = strokeWidth.toPx()
  val half = stroke / 2f
  val w = size.width
  val h = size.height

  // Top-left
  drawLine(color, Offset(half, half), Offset(len, half), stroke, StrokeCap.Square)
  drawLine(color, Offset(half, half), Offset(half, len), stroke, StrokeCap.Square)
  // Top-right
  drawLine(color, Offset(w - len, half), Offset(w - half, half), stroke, StrokeCap.Square)
  drawLine(color, Offset(w - half, half), Offset(w - half, len), stroke, StrokeCap.Square)
  // Bottom-left
  drawLine(color, Offset(half, h - half), Offset(len, h - half), stroke, StrokeCap.Square)
  drawLine(color, Offset(half, h - len), Offset(half, h - half), stroke, StrokeCap.Square)
  // Bottom-right
  drawLine(color, Offset(w - len, h - half), Offset(w - half, h - half), stroke, StrokeCap.Square)
  drawLine(color, Offset(w - half, h - len), Offset(w - half, h - half), stroke, StrokeCap.Square)
}

@Composable
fun HudPanel(
  modifier: Modifier = Modifier,
  accentColor: Color = LocalInstrumentColors.current.arcPrimary,
  content: @Composable BoxScope.() -> Unit,
) {
  val instrument = LocalInstrumentColors.current
  val shape = RoundedCornerShape(10.dp)
  Surface(
    modifier = modifier,
    shape = shape,
    color = instrument.chassisInner,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    tonalElevation = 2.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .hudCornerBrackets(color = accentColor.copy(alpha = 0.85f), bracketLength = 12.dp),
      content = content,
    )
  }
}

/**
 * Fixed bottom dock hosting the vivid animated "Il Salotto Dei Libri." banner
 * so it stays visible at all times regardless of scroll position.
 */
@Composable
fun PinnedBannerBar(
  onClick: (String) -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val instrument = LocalInstrumentColors.current
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                instrument.chassisOuter.copy(alpha = 0.0f),
                instrument.chassisOuter.copy(alpha = 0.92f),
                instrument.chassisOuter,
              )
          )
        )
        .padding(
          horizontal = if (compact) 12.dp else 16.dp,
          vertical = if (compact) 8.dp else 10.dp,
        ),
    contentAlignment = Alignment.Center,
  ) {
    SalottoBanner(
      onClick = onClick,
      compact = compact,
      modifier = Modifier.widthIn(max = 680.dp),
    )
  }
}

@Composable
fun SalottoBanner(
  onClick: (String) -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val shape = RoundedCornerShape(12.dp)

  var messageIndex by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(3500L)
      messageIndex = (messageIndex + 1) % bannerMessages.size
    }
  }
  val currentMessage = bannerMessages[messageIndex]
  val bannerCd =
    stringResource(
      if (currentMessage.isDonation) R.string.cd_open_donations_banner
      else R.string.cd_open_banner
    )

  val infiniteTransition = rememberInfiniteTransition(label = "salotto_banner_anim")
  val colorPhase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(animation = tween(4800, easing = LinearEasing)),
      label = "color_phase",
    )
  val shimmerProgress by
    infiniteTransition.animateFloat(
      initialValue = -0.35f,
      targetValue = 1.35f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "shimmer",
    )
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 0.985f,
      targetValue = 1.015f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse",
    )
  val iconTilt by
    infiniteTransition.animateFloat(
      initialValue = -7f,
      targetValue = 7f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "icon_tilt",
    )

  val isDonation = currentMessage.isDonation
  val heartBeat by
    infiniteTransition.animateFloat(
      initialValue = 0.90f,
      targetValue = 1.18f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(550, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "heart_beat",
    )

  val cornerRadiusDp by
    animateDpAsState(
      targetValue = if (isDonation) 22.dp else 12.dp,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "banner_corner_radius",
    )
  val animatedShape = RoundedCornerShape(cornerRadiusDp)

  val targetStartColor =
    if (isDonation) sampleDonationBannerColor(colorPhase)
    else sampleBannerColor(colorPhase, primary = true)
  val targetEndColor =
    if (isDonation) sampleDonationBannerColor(colorPhase + 0.30f)
    else sampleBannerColor(colorPhase + 0.28f, primary = true)
  val targetBorderGlow =
    if (isDonation) DonationBrightGold
    else sampleBannerColor(colorPhase + 0.14f, primary = false)

  val startColor by
    animateColorAsState(targetStartColor, animationSpec = tween(450), label = "banner_start")
  val endColor by
    animateColorAsState(targetEndColor, animationSpec = tween(450), label = "banner_end")
  val borderGlow by
    animateColorAsState(targetBorderGlow, animationSpec = tween(450), label = "banner_border")
  val bracketColor by
    animateColorAsState(
      if (isDonation) DonationBrightGold else Color.White.copy(alpha = 0.92f),
      animationSpec = tween(450),
      label = "banner_brackets",
    )

  val titleShadow = Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(1f, 2f), blurRadius = 5f)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .scale(pulseScale)
        .clip(animatedShape)
        .clickable(role = Role.Button, onClick = { onClick(currentMessage.url) })
        .semantics { contentDescription = bannerCd }
        .testTag("salotto_banner"),
    shape = animatedShape,
    color = Color.Transparent,
    shadowElevation = if (isDonation) 14.dp else 10.dp,
    border = BorderStroke(if (isDonation) 2.5.dp else 2.dp, borderGlow),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(startColor, endColor),
              start = Offset(0f, 0f),
              end = Offset(900f, 260f),
            )
          )
          .drawWithContent {
            drawContent()
            // Animated diagonal glossy shimmer sweep across banner
            val bandWidth = size.width * 0.26f
            val centerX = shimmerProgress * size.width
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      (if (isDonation) DonationBrightGold else Color.White).copy(alpha = 0.36f),
                      Color.Transparent,
                    ),
                  start = Offset(centerX - bandWidth, 0f),
                  end = Offset(centerX + bandWidth, size.height),
                )
            )
            // Bright animated inner edge glow
            drawRoundRect(
              color = (if (isDonation) DonationBrightGold else Color.White).copy(alpha = 0.32f),
              style = Stroke(width = 1.5.dp.toPx()),
              cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadiusDp.toPx()),
            )
          }
          .hudCornerBrackets(
            color = bracketColor,
            bracketLength = if (isDonation) 14.dp else 12.dp,
            strokeWidth = if (isDonation) 2.6.dp else 2.2.dp,
          )
          .padding(horizontal = 14.dp, vertical = if (compact) 9.dp else 11.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(if (compact) 38.dp else 44.dp)
              .clip(CircleShape)
              .background(
                if (isDonation) DonationBrightGold.copy(alpha = 0.24f)
                else Color.Black.copy(alpha = 0.26f)
              )
              .then(
                if (isDonation) Modifier.border(1.5.dp, DonationBrightGold, CircleShape)
                else Modifier
              )
              .graphicsLayer {
                if (isDonation) {
                  scaleX = heartBeat
                  scaleY = heartBeat
                } else {
                  rotationZ = iconTilt
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isDonation) Icons.Filled.Favorite else Icons.Filled.MenuBook,
            contentDescription = null,
            tint = if (isDonation) DonationBrightGold else Color.White,
            modifier = Modifier.size(if (compact) 21.dp else 25.dp),
          )
        }

        AnimatedContent(
          targetState = currentMessage,
          modifier = Modifier.weight(1f),
          transitionSpec = {
            (fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 2 }) togetherWith
              (fadeOut(tween(260)) + slideOutVertically(tween(260)) { -it / 2 })
          },
          label = "banner_caption_cycle",
        ) { msg ->
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = msg.caption,
                style =
                  MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = if (compact) 15.sp else 17.sp,
                    lineHeight = if (compact) 18.sp else 20.sp,
                    letterSpacing = 0.3.sp,
                    color = if (msg.isDonation) DonationBrightGold else Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = titleShadow,
                  ),
                maxLines = 2,
                overflow = TextOverflow.Clip,
              )
              if (msg.isDonation) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = DonationBrightGold,
                ) {
                  Text(
                    text = "PAYPAL",
                    style =
                      MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF003087),
                      ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Text(
              text = msg.subtitle,
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = PlusJakartaSansFontFamily,
                  fontSize = if (compact) 10.5.sp else 11.5.sp,
                  lineHeight = if (compact) 13.sp else 14.sp,
                  letterSpacing = 0.1.sp,
                  color = Color.White.copy(alpha = 0.96f),
                  shadow = titleShadow,
                ),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(2.dp))
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(
                if (isDonation) DonationBrightGold.copy(alpha = 0.28f)
                else Color.Black.copy(alpha = 0.24f)
              )
              .then(
                if (isDonation) Modifier.border(1.dp, DonationBrightGold.copy(alpha = 0.85f), CircleShape)
                else Modifier
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = if (isDonation) DonationBrightGold else Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
