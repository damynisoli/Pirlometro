package com.example.pirlometro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ScanPhase {
  data object Idle : ScanPhase

  data class Scanning(
    val liveScore: Int,
    val progress: Float,
    val statusCaption: String,
  ) : ScanPhase

  data class Result(
    val score: Int,
    val verdict: PirlometroVerdict,
    val measuredSubject: String,
  ) : ScanPhase
}

data class PirlometroUiState(
  val phase: ScanPhase = ScanPhase.Idle,
  val needleValue: Float = 1f,
  val subjectName: String = "",
  val assistantName: String = AppPreferences.DEFAULT_ASSISTANT_NAME,
  val soundEnabled: Boolean = true,
  val scanTickId: Int = 0,
  val updateSettings: UpdateSettings = UpdateSettings(),
  val disclosureAccepted: Boolean = false,
)

class PirlometroViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(PirlometroUiState())
  val uiState: StateFlow<PirlometroUiState> = _uiState.asStateFlow()

  private var scanJob: Job? = null

  private val scanCaptions =
    listOf(
      "Taratura sensore anti-figuracce…",
      "Rilevamento micro-pirlate latenti…",
      "Analisi riflessi da lunedì mattina…",
      "Scansione aura di sbadataggine…",
      "Calibrazione bobina citrulla…",
      "Stabilizzazione ago olografico…",
    )

  fun loadPersistedPreferences(
    soundEnabled: Boolean,
    updateSettings: UpdateSettings,
    assistantName: String = AppPreferences.DEFAULT_ASSISTANT_NAME,
    disclosureAccepted: Boolean = false,
  ) {
    val cleanName =
      assistantName
        .trim()
        .take(AppPreferences.MAX_ASSISTANT_NAME_LENGTH)
        .ifEmpty { AppPreferences.DEFAULT_ASSISTANT_NAME }
    _uiState.update {
      it.copy(
        soundEnabled = soundEnabled,
        updateSettings = updateSettings,
        assistantName = cleanName,
        disclosureAccepted = disclosureAccepted,
      )
    }
  }

  fun acceptDisclosure() {
    _uiState.update { it.copy(disclosureAccepted = true) }
  }

  fun updateAssistantName(name: String): String {
    val sanitized = name.take(AppPreferences.MAX_ASSISTANT_NAME_LENGTH)
    _uiState.update { it.copy(assistantName = sanitized) }
    return sanitized.trim().ifEmpty { AppPreferences.DEFAULT_ASSISTANT_NAME }
  }

  fun updateSubjectName(name: String) {
    _uiState.update { it.copy(subjectName = name.take(28)) }
  }

  fun toggleSound(): Boolean {
    val next = !_uiState.value.soundEnabled
    _uiState.update { it.copy(soundEnabled = next) }
    return next
  }

  fun updateDisableUpdates(disabled: Boolean): UpdateSettings {
    val updated = _uiState.value.updateSettings.copy(disableUpdates = disabled)
    _uiState.update { it.copy(updateSettings = updated) }
    return updated
  }

  fun updateScheduleDay(calendarDay: Int): UpdateSettings {
    val updated = _uiState.value.updateSettings.copy(dayOfWeek = calendarDay)
    _uiState.update { it.copy(updateSettings = updated) }
    return updated
  }

  fun updateScheduleTime(hour: Int, minute: Int): UpdateSettings {
    val updated =
      _uiState.value.updateSettings.copy(
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
      )
    _uiState.update { it.copy(updateSettings = updated) }
    return updated
  }

  fun recordManualCheck(epochMs: Long = System.currentTimeMillis()): UpdateSettings {
    val updated = _uiState.value.updateSettings.copy(lastCheckEpochMs = epochMs)
    _uiState.update { it.copy(updateSettings = updated) }
    return updated
  }

  fun startScan(random: Random = Random.Default) {
    if (_uiState.value.phase is ScanPhase.Scanning) return

    scanJob?.cancel()
    scanJob =
      viewModelScope.launch {
        val totalDurationMs = 6000L
        var elapsedMs = 0L
        var stepIndex = 0
        var lastTarget = _uiState.value.needleValue

        while (elapsedMs < totalDurationMs) {
          val stepDelay = random.nextLong(95L, 145L).coerceAtMost(totalDurationMs - elapsedMs)
          val progress = (elapsedMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
          val randomSample =
            if (stepIndex % 3 == 0) {
              if (lastTarget > 50f) random.nextInt(3, 45).toFloat()
              else random.nextInt(55, 99).toFloat()
            } else {
              random.nextInt(1, 101).toFloat()
            }
          lastTarget = randomSample

          val captionIndex =
            ((progress * scanCaptions.size).toInt()).coerceIn(0, scanCaptions.lastIndex)

          _uiState.update { state ->
            state.copy(
              phase =
                ScanPhase.Scanning(
                  liveScore = randomSample.toInt().coerceIn(1, 100),
                  progress = progress,
                  statusCaption = scanCaptions[captionIndex],
                ),
              needleValue = randomSample,
              scanTickId = state.scanTickId + 1,
            )
          }

          delay(stepDelay)
          elapsedMs += stepDelay
          stepIndex++
        }

        val finalScore = random.nextInt(1, 101)
        val verdict = PirlometroVerdicts.forScore(finalScore, random)
        val subject = _uiState.value.subjectName.trim()

        _uiState.update { state ->
          state.copy(
            phase =
              ScanPhase.Result(
                score = finalScore,
                verdict = verdict,
                measuredSubject = subject,
              ),
            needleValue = finalScore.toFloat(),
            scanTickId = state.scanTickId + 1,
          )
        }
      }
  }

  override fun onCleared() {
    super.onCleared()
    scanJob?.cancel()
  }
}
