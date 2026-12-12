package com.example.pirlometro

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.LocalInstrumentColors

@Composable
fun PirlometroRoute(
  viewModel: PirlometroViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current

  val toneGenerator = remember {
    runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 35) }.getOrNull()
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching { toneGenerator?.release() }
    }
  }

  LaunchedEffect(uiState.scanTickId) {
    if (uiState.scanTickId == 0) return@LaunchedEffect
    when (val phase = uiState.phase) {
      is ScanPhase.Scanning -> {
        if (uiState.scanTickId % 2 == 0) {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        if (uiState.soundEnabled) {
          runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 28) }
        }
      }
      is ScanPhase.Result -> {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        if (uiState.soundEnabled) {
          val tone =
            when (phase.verdict.severity) {
              SeverityLevel.LOW -> ToneGenerator.TONE_PROP_ACK
              SeverityLevel.MEDIUM -> ToneGenerator.TONE_PROP_BEEP2
              SeverityLevel.HIGH -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            }
          runCatching { toneGenerator?.startTone(tone, 240) }
        }
      }
      is ScanPhase.Idle -> Unit
    }
  }

  PirlometroScreen(
    uiState = uiState,
    onStartScan = {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      viewModel.startScan()
    },
    onToggleSound = viewModel::toggleSound,
    onSubjectNameChange = viewModel::updateSubjectName,
    onShareResult = { result ->
      val subjectPrefix =
        if (result.measuredSubject.isNotEmpty()) "${result.measuredSubject} ha totalizzato"
        else "Risultato Pirlometro:"
      val shareText =
        "$subjectPrefix ${result.score}/100! (${result.verdict.title})\n\"${result.verdict.phrase}\""
      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          putExtra(Intent.EXTRA_TEXT, shareText)
          type = "text/plain"
        }
      val chooser = Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
      context.startActivity(chooser)
    },
  )
}

@Composable
fun PirlometroScreen(
  uiState: PirlometroUiState,
  onStartScan: () -> Unit,
  onToggleSound: () -> Unit,
  onSubjectNameChange: (String) -> Unit,
  onShareResult: (ScanPhase.Result) -> Unit,
) {
  val instrument = LocalInstrumentColors.current
  var isEditingSubject by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = instrument.chassisOuter,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors =
                listOf(
                  instrument.bezel.copy(alpha = 0.28f),
                  instrument.chassisOuter,
                )
            )
          )
          .padding(innerPadding)
          .imePadding()
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        val isTwoPane = maxWidth >= 600.dp && maxHeight >= 320.dp
        val isCompactHeight = maxHeight < 500.dp
        val isTightPortrait = !isTwoPane && maxHeight < 680.dp
        val isCompactWidth = maxWidth < 360.dp

        val horizontalPadding =
          when {
            isCompactWidth -> 12.dp
            isTwoPane -> 20.dp
            else -> 16.dp
          }
        val verticalPadding =
          when {
            isCompactHeight -> 8.dp
            isTightPortrait -> 10.dp
            else -> 14.dp
          }
        val itemSpacing =
          when {
            isCompactHeight || isTightPortrait -> 10.dp
            else -> 16.dp
          }
        val compactComponents = isCompactHeight || isTightPortrait || isCompactWidth

        if (isTwoPane) {
          Column(
            modifier =
              Modifier.widthIn(max = 1040.dp)
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
          ) {
            InstrumentHeader(
              soundEnabled = uiState.soundEnabled,
              onToggleSound = onToggleSound,
              compact = isCompactHeight,
            )

            Row(
              modifier = Modifier.fillMaxWidth().weight(1f),
              horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 16.dp else 24.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier =
                  Modifier.weight(1.05f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                  Arrangement.spacedBy(itemSpacing, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                MultimeterGauge(
                  needleValue = uiState.needleValue,
                  phase = uiState.phase,
                  dialAspectRatio = if (isCompactHeight) 1.72f else 1.44f,
                  compact = isCompactHeight,
                  modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                )
                ScanActionButton(
                  phase = uiState.phase,
                  onClick = onStartScan,
                  compact = isCompactHeight,
                  modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                )
              }

              Column(
                modifier =
                  Modifier.weight(0.95f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement =
                  Arrangement.spacedBy(itemSpacing, Alignment.CenterVertically),
              ) {
                SubjectSelectorCard(
                  subjectName = uiState.subjectName,
                  isEditing = isEditingSubject,
                  enabled = uiState.phase !is ScanPhase.Scanning,
                  compact = isCompactHeight,
                  onToggleEdit = { isEditingSubject = !isEditingSubject },
                  onNameChange = onSubjectNameChange,
                )
                VerdictPanel(
                  phase = uiState.phase,
                  compact = isCompactHeight,
                  onShareResult = onShareResult,
                )
              }
            }
          }
        } else {
          Column(
            modifier =
              Modifier.widthIn(max = 540.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            InstrumentHeader(
              soundEnabled = uiState.soundEnabled,
              onToggleSound = onToggleSound,
              compact = compactComponents,
            )

            SubjectSelectorCard(
              subjectName = uiState.subjectName,
              isEditing = isEditingSubject,
              enabled = uiState.phase !is ScanPhase.Scanning,
              compact = compactComponents,
              onToggleEdit = { isEditingSubject = !isEditingSubject },
              onNameChange = onSubjectNameChange,
            )

            MultimeterGauge(
              needleValue = uiState.needleValue,
              phase = uiState.phase,
              dialAspectRatio = if (isTightPortrait) 1.62f else 1.42f,
              compact = compactComponents,
              modifier = Modifier.fillMaxWidth(),
            )

            ScanActionButton(
              phase = uiState.phase,
              onClick = onStartScan,
              compact = compactComponents,
              modifier = Modifier.fillMaxWidth(),
            )

            VerdictPanel(
              phase = uiState.phase,
              compact = compactComponents,
              onShareResult = onShareResult,
            )

            Spacer(modifier = Modifier.height(4.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun InstrumentHeader(
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  compact: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = stringResource(R.string.app_name).uppercase(),
        style =
          MaterialTheme.typography.displayMedium.copy(
            fontSize = if (compact) 24.sp else 32.sp,
            lineHeight = if (compact) 28.sp else 38.sp,
            letterSpacing = 1.4.sp,
          ),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = stringResource(R.string.model_badge),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      IconButton(
        onClick = onToggleSound,
        modifier = Modifier.size(48.dp).testTag("sound_toggle_button"),
      ) {
        Icon(
          imageVector =
            if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
            else Icons.AutoMirrored.Filled.VolumeOff,
          contentDescription =
            stringResource(
              if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
            ),
          tint =
            if (soundEnabled) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun SubjectSelectorCard(
  subjectName: String,
  isEditing: Boolean,
  enabled: Boolean,
  compact: Boolean,
  onToggleEdit: () -> Unit,
  onNameChange: (String) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val displaySubject =
    subjectName.trim().ifEmpty { stringResource(R.string.subject_anonymous) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = if (compact) 6.dp else 10.dp)
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled) { onToggleEdit() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = stringResource(R.string.subject_label).uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = displaySubject,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        IconButton(
          onClick = onToggleEdit,
          enabled = enabled,
          modifier = Modifier.size(48.dp).testTag("edit_subject_button"),
        ) {
          Icon(
            imageVector = if (isEditing) Icons.Filled.Close else Icons.Filled.Edit,
            contentDescription = stringResource(R.string.cd_edit_subject),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedVisibility(visible = isEditing && enabled) {
        OutlinedTextField(
          value = subjectName,
          onValueChange = onNameChange,
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("subject_name_input"),
          placeholder = { Text(stringResource(R.string.subject_placeholder)) },
          singleLine = true,
          trailingIcon = {
            if (subjectName.isNotEmpty()) {
              IconButton(
                onClick = { onNameChange("") },
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_clear_subject),
                )
              }
            }
          },
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions =
            KeyboardActions(
              onDone = {
                focusManager.clearFocus()
                onToggleEdit()
              }
            ),
        )
      }
    }
  }
}

@Composable
private fun ScanActionButton(
  phase: ScanPhase,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val isScanning = phase is ScanPhase.Scanning
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && !isScanning) 0.97f else 1f,
    animationSpec = tween(100),
    label = "scan_btn_scale",
  )

  Button(
    onClick = onClick,
    enabled = !isScanning,
    interactionSource = interactionSource,
    modifier =
      modifier.height(if (compact) 52.dp else 60.dp).scale(scale).testTag("scan_button"),
    shape = RoundedCornerShape(18.dp),
    contentPadding =
      PaddingValues(
        horizontal = 20.dp,
        vertical = if (compact) 10.dp else 14.dp,
      ),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.secondary,
      ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 2.dp),
  ) {
    if (isScanning) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        strokeWidth = 2.5.dp,
        color = MaterialTheme.colorScheme.secondary,
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = stringResource(R.string.btn_scanning),
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    } else {
      val icon = if (phase is ScanPhase.Result) Icons.Filled.Refresh else Icons.Filled.Bolt
      val label =
        if (phase is ScanPhase.Result) stringResource(R.string.btn_scan_again)
        else stringResource(R.string.btn_start_scan)
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun VerdictPanel(
  phase: ScanPhase,
  compact: Boolean,
  onShareResult: (ScanPhase.Result) -> Unit,
) {
  val instrument = LocalInstrumentColors.current
  val cardPadding = if (compact) 14.dp else 18.dp

  AnimatedContent(
    targetState = phase,
    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
    contentKey = { state ->
      when (state) {
        is ScanPhase.Idle -> "idle"
        is ScanPhase.Scanning -> "scanning"
        is ScanPhase.Result -> "result_${state.score}_${state.verdict.phrase}"
      }
    },
    label = "verdict_panel",
  ) { currentPhase ->
    when (currentPhase) {
      is ScanPhase.Idle -> {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("verdict_idle_card"),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text =
                "Punta il telefono verso la vittima e premi AVVIA SCANSIONE: in 5 secondi il Pirlometro emetterà il suo verdetto.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      is ScanPhase.Scanning -> {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("verdict_scanning_card"),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, instrument.ledScanning.copy(alpha = 0.6f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "CAMPIONAMENTO TELEMETRICO",
              style = MaterialTheme.typography.labelMedium,
              color = instrument.ledScanning,
            )
            Text(
              text = currentPhase.statusCaption,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      is ScanPhase.Result -> {
        val accentColor =
          when (currentPhase.verdict.severity) {
            SeverityLevel.LOW -> instrument.zoneLow
            SeverityLevel.MEDIUM -> instrument.zoneMid
            SeverityLevel.HIGH -> instrument.zoneHigh
          }

        Surface(
          modifier = Modifier.fillMaxWidth().testTag("verdict_result_card"),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.8f)),
          tonalElevation = 4.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                modifier = Modifier.weight(1f, fill = false),
                shape = RoundedCornerShape(999.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
              ) {
                Text(
                  text =
                    if (currentPhase.measuredSubject.isNotEmpty())
                      currentPhase.measuredSubject.uppercase()
                    else currentPhase.verdict.tierLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = accentColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }

              Spacer(modifier = Modifier.width(10.dp))

              Text(
                text = "${currentPhase.score}/100",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accentColor,
                maxLines = 1,
                modifier = Modifier.testTag("result_score_text"),
              )
            }

            Text(
              text = currentPhase.verdict.title,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("result_title_text"),
            )

            Text(
              text = "«${currentPhase.verdict.phrase}»",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.testTag("result_phrase_text"),
            )

            OutlinedButton(
              onClick = { onShareResult(currentPhase) },
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = stringResource(R.string.cd_share_result),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Condividi risultato",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.4.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
