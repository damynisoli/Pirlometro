package com.example

import com.example.pirlometro.AppLinks
import com.example.pirlometro.PirlometroVerdicts
import com.example.pirlometro.PirlometroViewModel
import com.example.pirlometro.ScanPhase
import com.example.pirlometro.SeverityLevel
import com.example.pirlometro.UpdateScheduler
import com.example.pirlometro.valueToDialAngle
import java.util.Calendar
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PirlometroUnitTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun dialAngle_maps_1_to_200_and_100_to_340() {
    assertEquals(200f, valueToDialAngle(1f), 0.01f)
    assertEquals(270f, valueToDialAngle(50.5f), 0.01f)
    assertEquals(340f, valueToDialAngle(100f), 0.01f)
  }

  @Test
  fun verdicts_have_10_unique_phrases_per_tier_and_100_total() {
    val byTier = PirlometroVerdicts.phrasesByTier()
    assertEquals(10, byTier.size)
    assertEquals(100, PirlometroVerdicts.totalPhrasesCount)

    val allPhrases = mutableSetOf<String>()
    byTier.forEach { (_, phrases) ->
      assertEquals(10, phrases.size)
      phrases.forEach { phrase ->
        assertTrue(phrase.isNotBlank())
        assertTrue("Duplicate phrase found: $phrase", allPhrases.add(phrase))
      }
    }
    assertEquals(100, allPhrases.size)
  }

  @Test
  fun verdicts_cover_every_score_1_to_100() {
    for (score in 1..100) {
      val verdict = PirlometroVerdicts.forScore(score, Random(42))
      assertTrue(verdict.title.isNotBlank())
      assertTrue(verdict.phrase.isNotBlank())
      when (score) {
        in 1..30 -> assertEquals(SeverityLevel.LOW, verdict.severity)
        in 31..60 -> assertEquals(SeverityLevel.MEDIUM, verdict.severity)
        else -> assertEquals(SeverityLevel.HIGH, verdict.severity)
      }
    }
  }

  @Test
  fun startScan_oscillates_then_settles_on_result() = runTest {
    val viewModel = PirlometroViewModel()
    viewModel.updateSubjectName("Marco")
    viewModel.startScan(Random(12345))

    advanceUntilIdle()

    val finalState = viewModel.uiState.value
    assertTrue(finalState.phase is ScanPhase.Result)
    val result = finalState.phase as ScanPhase.Result
    assertTrue(result.score in 1..100)
    assertEquals("Marco", result.measuredSubject)
    assertEquals(result.score.toFloat(), finalState.needleValue, 0.01f)
  }

  @Test
  fun computeNextTriggerMillis_handles_future_same_day_and_past_same_day() {
    val now =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 20, 10, 0, 0) // Sunday 10:00
        set(Calendar.MILLISECOND, 0)
      }

    // Same day, later hour (Sunday 15:30)
    val sameDayLater =
      Calendar.getInstance().apply {
        timeInMillis =
          UpdateScheduler.computeNextTriggerMillis(
            dayOfWeek = Calendar.SUNDAY,
            hour = 15,
            minute = 30,
            nowMillis = now.timeInMillis,
          )
      }
    assertEquals(20, sameDayLater.get(Calendar.DAY_OF_MONTH))
    assertEquals(15, sameDayLater.get(Calendar.HOUR_OF_DAY))
    assertEquals(30, sameDayLater.get(Calendar.MINUTE))

    // Same day, earlier hour (Sunday 09:00) -> next week Sunday Dec 27
    val nextWeek =
      Calendar.getInstance().apply {
        timeInMillis =
          UpdateScheduler.computeNextTriggerMillis(
            dayOfWeek = Calendar.SUNDAY,
            hour = 9,
            minute = 0,
            nowMillis = now.timeInMillis,
          )
      }
    assertEquals(27, nextWeek.get(Calendar.DAY_OF_MONTH))
    assertEquals(9, nextWeek.get(Calendar.HOUR_OF_DAY))
    assertEquals(0, nextWeek.get(Calendar.MINUTE))
  }

  @Test
  fun viewModel_updates_schedule_and_opt_out_flag() {
    val viewModel = PirlometroViewModel()
    assertFalse(viewModel.uiState.value.updateSettings.disableUpdates)

    viewModel.updateDisableUpdates(true)
    assertTrue(viewModel.uiState.value.updateSettings.disableUpdates)

    viewModel.updateScheduleDay(Calendar.WEDNESDAY)
    viewModel.updateScheduleTime(18, 45)
    val settings = viewModel.uiState.value.updateSettings
    assertEquals(Calendar.WEDNESDAY, settings.dayOfWeek)
    assertEquals(18, settings.hour)
    assertEquals(45, settings.minute)
  }

  @Test
  fun appLinks_match_exact_requested_urls() {
    assertEquals(
      "https://sites.google.com/view/ilsalottodeilibri/home-page?authuser=1",
      AppLinks.SALOTTO_DEI_LIBRI_URL,
    )
    assertEquals(
      "https://www.paypal.com/paypalme/damynisoli",
      AppLinks.DONATIONS_PAYPAL_URL,
    )
    assertEquals(
      "https://drive.google.com/drive/folders/18Y1GD5MsDlWz9N_p70YRppNXtYsZ0cXh?usp=drive_link",
      AppLinks.UPDATES_DRIVE_URL,
    )
  }

  @Test
  fun verdicts_rotate_all_10_phrases_without_immediate_repeats() {
    PirlometroVerdicts.resetRotation()
    val rng = Random(99)

    // First full cycle for tier 51..60 must contain all 10 unique phrases numbered 1..10
    val firstCycleVerdicts = (1..10).map { PirlometroVerdicts.forScore(55, rng) }
    val firstCycle = firstCycleVerdicts.map { it.phrase }
    val firstCycleNumbers = firstCycleVerdicts.map { it.phraseNumber }.toSet()
    assertEquals(10, firstCycle.toSet().size)
    assertEquals((1..10).toSet(), firstCycleNumbers)

    // Across 30 draws (3 full cycles), no two consecutive phrases may match
    var previous = firstCycle.last()
    repeat(20) {
      val current = PirlometroVerdicts.forScore(55, rng).phrase
      assertTrue("Repeated phrase back-to-back: $current", current != previous)
      previous = current
    }
  }

  @Test
  fun verdicts_rotation_state_round_trips_through_serialization() {
    PirlometroVerdicts.resetRotation()
    val rng = Random(7)

    val seenBefore = (1..6).map { PirlometroVerdicts.forScore(25, rng).phrase }.toMutableSet()
    assertEquals(6, seenBefore.size)

    val saved = PirlometroVerdicts.exportRotationState()
    PirlometroVerdicts.resetRotation()
    PirlometroVerdicts.importRotationState(saved)

    val remaining = (1..4).map { PirlometroVerdicts.forScore(25, rng).phrase }
    remaining.forEach { phrase ->
      assertTrue("Phrase should not repeat after restoring state: $phrase", seenBefore.add(phrase))
    }
    assertEquals(10, seenBefore.size)
  }

  @Test
  fun viewModel_defaults_assistant_name_to_lyn_and_allows_renaming() {
    val viewModel = PirlometroViewModel()
    assertEquals("Lyn", viewModel.uiState.value.assistantName)

    val persisted = viewModel.updateAssistantName("Friday")
    assertEquals("Friday", persisted)
    assertEquals("Friday", viewModel.uiState.value.assistantName)

    val fallback = viewModel.updateAssistantName("   ")
    assertEquals("Lyn", fallback)
  }

  @Test
  fun viewModel_disclosure_defaults_false_and_accepts_once_confirmed() {
    val viewModel = PirlometroViewModel()
    assertFalse(viewModel.uiState.value.disclosureAccepted)

    viewModel.acceptDisclosure()
    assertTrue(viewModel.uiState.value.disclosureAccepted)
  }
}
